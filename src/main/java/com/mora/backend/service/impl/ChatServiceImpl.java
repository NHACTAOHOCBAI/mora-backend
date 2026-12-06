package com.mora.backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mora.backend.client.AiServiceClient;
import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.dto.request.GroupChatMessageRequest;
import com.mora.backend.model.dto.request.SpaceChatRequest;
import com.mora.backend.model.dto.response.ChatMessageResponse;
import com.mora.backend.model.dto.response.SpaceChatResponse;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import com.mora.backend.service.BillingService;
import com.mora.backend.service.ChatService;
import com.mora.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatServiceImpl implements ChatService {

    private final SpaceRepository spaceRepository;
    private final SpaceMemberRepository spaceMemberRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final DocumentRepository documentRepository;
    private final DocumentPageRepository documentPageRepository;
    private final AiServiceClient aiServiceClient;
    private final ChatSummaryHelper chatSummaryHelper;
    private final UserService userService;
    private final BillingService billingService;
    private final SimpMessagingTemplate messagingTemplate;
    private final com.mora.backend.service.ChatStateNotifier chatStateNotifier;
    private final com.mora.backend.service.AiChatProgress progress;
    private final com.mora.backend.service.AiTraceStore traces;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final int SUMMARY_BATCH_INTERVAL = 6;

    @Override
    @Transactional
    public ChatMessageResponse sendGroupMessage(GroupChatMessageRequest request) {
        User currentUser = userService.getCurrentUser();
        Space space = spaceRepository.findById(request.getSpaceId())
                .orElseThrow(() -> new AppException(ErrorCode.SPACE_NOT_FOUND));

        SpaceRole userRole = getUserRole(space, currentUser);
        if (currentUser.getRole() != Role.ROLE_ADMIN && userRole == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        ChatMessage userMessage = ChatMessage.builder()
                .sender("user")
                .messageType(MessageType.USER_MESSAGE)
                .user(currentUser)
                .text(request.getText())
                .space(space)
                .build();
        userMessage = chatMessageRepository.save(userMessage);
        touchActivity(space);

        log.info("Saved group message from user {} in space {}", currentUser.getEmail(), space.getId());
        ChatMessageResponse response = mapToResponse(userMessage);

        try {
            messagingTemplate.convertAndSend("/topic/spaces/" + space.getId() + "/messages", response);
            log.info("[WebSocket] Broadcasted group message #{} to space #{}", userMessage.getId(), space.getId());
        } catch (Exception e) {
            log.warn("[WebSocket] Failed to broadcast group message: {}", e.getMessage());
        }

        return response;
    }

    @Override
    @Transactional
    public SpaceChatResponse chatWithSpace(SpaceChatRequest request) {
        User currentUser = userService.getCurrentUser();

        Space space = spaceRepository.findById(request.getSpaceId())
                .orElseThrow(() -> {
                    log.warn("Space with ID {} not found for chat", request.getSpaceId());
                    return new AppException(ErrorCode.SPACE_NOT_FOUND);
                });

        SpaceRole userRole = getUserRole(space, currentUser);
        if (currentUser.getRole() != Role.ROLE_ADMIN && userRole == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        UUID requestId = request.getRequestId() == null ? UUID.randomUUID() : request.getRequestId();
        var tracePhase = new AtomicReference<>("billing");
        var quotaExceeded = new AtomicBoolean();
        boolean traceEnabled = startTrace(requestId, space.getId(), currentUser.getId(), request.getQuestion(),
                tracePhase, quotaExceeded);
        BillingService.AiAllowance allowance;
        try {
            allowance = billingService == null ? null : billingService.requireCanUseAi(space);
        } catch (AppException error) {
            quotaExceeded.set(error.getErrorCode() == ErrorCode.AI_TOKEN_QUOTA_EXCEEDED);
            throw error;
        }
        tracePhase.set("scope");
        if (traceEnabled) {
            try {
                traces.prepareScope(requestId, allowance);
            } catch (RuntimeException error) {
                log.debug("Could not record trace scope {}", requestId);
            }
        }

        // Lấy danh sách tài liệu
        List<Document> documents;
        boolean documentScopeExplicit = request.getDocumentIds() != null && !request.getDocumentIds().isEmpty();
        if (documentScopeExplicit) {
            documents = documentRepository.findAllById(request.getDocumentIds());
            if (documents.size() != request.getDocumentIds().stream().distinct().count()
                    || documents.stream().anyMatch(doc -> !doc.getSpace().getId().equals(space.getId()))) {
                throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
            }
        } else {
            documents = documentRepository.findBySpaceId(request.getSpaceId());
        }
        documents = documents.stream().filter(doc -> doc.getStatus() == DocumentStatus.READY).toList();

        List<AiServiceClient.PythonChatRequest.ContextItem> contextItems = new ArrayList<>();
        for (Document doc : documents) {
            List<DocumentPage> pages = documentPageRepository.findByDocumentIdOrderByPageNumberAsc(doc.getId());
            for (DocumentPage page : pages) {
                AiServiceClient.PythonChatRequest.ContextItem item = new AiServiceClient.PythonChatRequest.ContextItem();
                item.pageNumber = page.getPageNumber();
                item.text = page.getText();
                item.documentId = doc.getId();
                item.documentName = doc.getName();
                contextItems.add(item);
            }
        }

        // Lịch sử hội thoại
        List<AiServiceClient.PythonChatRequest.HistoryItem> historyItems = new ArrayList<>();
        if (request.getHistory() != null) {
            historyItems = request.getHistory().stream()
                    .map(h -> {
                        AiServiceClient.PythonChatRequest.HistoryItem item = new AiServiceClient.PythonChatRequest.HistoryItem();
                        item.sender = h.getSender();
                        item.text = h.getText();
                        return item;
                    })
                    .toList();
        }

        String docIdsJson = "";
        if (request.getDocumentIds() != null && !request.getDocumentIds().isEmpty()) {
            try {
                docIdsJson = objectMapper.writeValueAsString(request.getDocumentIds());
            } catch (Exception e) {
                log.warn("Failed to serialize documentIds", e);
            }
        }

        // Lưu câu hỏi của User (AI_QUERY)
        if (request.getRequestId() != null) {
            progress.start(requestId, space.getId(), request.getQuestion(), currentUser);
        }
        ChatMessage userMessage = ChatMessage.builder()
                .sender("user")
                .messageType(MessageType.AI_QUERY)
                .requestId(requestId)
                .user(currentUser)
                .text(request.getQuestion())
                .selectedDocumentIds(docIdsJson)
                .space(space)
                .build();
        userMessage = chatMessageRepository.save(userMessage);
        touchActivity(space);

        // Gọi Python AI Service
        AiServiceClient.PythonChatRequest pythonRequest = new AiServiceClient.PythonChatRequest();
        pythonRequest.question = request.getQuestion();
        pythonRequest.requestId = traceEnabled || request.getRequestId() != null ? requestId : null;
        pythonRequest.traceEnabled = traceEnabled;
        pythonRequest.spaceId = space.getId();
        // Always constrain retrieval to existing, ready documents in this space.
        pythonRequest.documentIds = documents.stream().map(Document::getId).toList();
        pythonRequest.documentScopeExplicit = documentScopeExplicit;
        pythonRequest.documentNames = documents.stream().collect(
                java.util.stream.Collectors.toMap(Document::getId, Document::getName));
        pythonRequest.context = contextItems;
        pythonRequest.history = historyItems;
        pythonRequest.chatSummary = space.getChatSummary();

        tracePhase.set("dispatch");
        if (traceEnabled) {
            try {
                traces.dispatch(requestId, pythonRequest.documentIds, contextItems.size());
            } catch (RuntimeException error) {
                log.warn("Could not record AI trace dispatch {}", requestId, error);
            }
        }
        AiServiceClient.PythonChatResponse pythonResponse = aiServiceClient.callChat(pythonRequest);
        if (pythonResponse == null) throw new AppException(ErrorCode.AI_ENGINE_ERROR);
        tracePhase.set("save");
        traceMilestone(traceEnabled, requestId, 403, "save", "running", null, java.util.Map.of());
        if (request.getRequestId() != null) progress.saving(requestId);


        // Lưu phản hồi của Assistant
        String citationsJson = "";
        try {
            citationsJson = objectMapper.writeValueAsString(pythonResponse.citations);
        } catch (Exception e) {
            log.error("Failed to serialize citations", e);
        }

        ChatMessage assistantMessage = ChatMessage.builder()
                .sender("assistant")
                .messageType(MessageType.AI_RESPONSE)
                .requestId(requestId)
                .text(pythonResponse.answer)
                .space(space)
                .citations(citationsJson)
                .selectedDocumentIds(docIdsJson)
                .build();
        assistantMessage = chatMessageRepository.save(assistantMessage);

        var questionMessage = mapToResponse(userMessage);
        var answerMessage = mapToResponse(assistantMessage);
        questionMessage.setRequestId(requestId);
        answerMessage.setRequestId(requestId);
        publishAiMessages(space.getId(), questionMessage, answerMessage, traceEnabled);

        // Kích hoạt tóm tắt ngầm nếu đạt chu kỳ
        try {
            long assistantMsgCount = chatMessageRepository.countBySpaceIdAndSender(space.getId(), "assistant");
            if (assistantMsgCount > 0 && assistantMsgCount % SUMMARY_BATCH_INTERVAL == 0) {
                log.info("Đạt chu kỳ tóm tắt hội thoại (Lượt thứ {}). Kích hoạt tóm tắt ngầm cho Space ID: {}", assistantMsgCount, space.getId());
                List<AiServiceClient.PythonChatRequest.HistoryItem> fullHistoryForSummary = new ArrayList<>(historyItems);
                
                AiServiceClient.PythonChatRequest.HistoryItem newUserMsg = new AiServiceClient.PythonChatRequest.HistoryItem();
                newUserMsg.sender = "user";
                newUserMsg.text = request.getQuestion();
                fullHistoryForSummary.add(newUserMsg);

                AiServiceClient.PythonChatRequest.HistoryItem newAssistantMsg = new AiServiceClient.PythonChatRequest.HistoryItem();
                newAssistantMsg.sender = "assistant";
                newAssistantMsg.text = pythonResponse.answer;
                fullHistoryForSummary.add(newAssistantMsg);

                chatSummaryHelper.updateSpaceChatSummary(
                        space.getId(), 
                        fullHistoryForSummary
                );
                traceMilestone(traceEnabled, requestId, 404, "save", "branch", "background_summary", java.util.Map.of());
                traceMilestone(traceEnabled, requestId, 405, "background_summary", "done", null,
                        java.util.Map.of("status", "scheduled"));
            }
        } catch (Exception e) {
            traceMilestone(traceEnabled, requestId, 404, "save", "branch", "background_summary", java.util.Map.of());
            traceMilestone(traceEnabled, requestId, 405, "background_summary", "recovered", null,
                    java.util.Map.of("reason", "scheduling_failed", "errorType", e.getClass().getSimpleName()));
            log.error("Failed to trigger background chat summarization", e);
        }

        List<SpaceChatResponse.SpaceCitation> responseCitations = new ArrayList<>();
        if (pythonResponse.citations != null) {
            responseCitations = pythonResponse.citations.stream()
                    .map(c -> SpaceChatResponse.SpaceCitation.builder()
                            .quote(c.quote)
                            .documentId(c.documentId)
                            .documentName(c.documentName)
                            .pageNumber(c.pageNumber)
                            .build())
                    .toList();
        }

        return SpaceChatResponse.builder()
                .answerFound(pythonResponse.answerFound)
                .answer(pythonResponse.answer)
                .citations(responseCitations)
                .build();
    }

    private void publishAiMessages(Long spaceId, ChatMessageResponse question, ChatMessageResponse answer,
                                   boolean traceEnabled) {
        var topic = "/topic/spaces/" + spaceId + "/messages";
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                UUID requestId = answer.getRequestId();
                traceMilestone(traceEnabled, requestId, 406, "save", "done", "publish", java.util.Map.of());
                try {
                    messagingTemplate.convertAndSend(topic, question);
                    messagingTemplate.convertAndSend(topic, answer);
                    traceMilestone(traceEnabled, requestId, 407, "publish", "done", "result", java.util.Map.of());
                } catch (org.springframework.messaging.MessagingException error) {
                    traceMilestone(traceEnabled, requestId, 407, "publish", "recovered", "result",
                            java.util.Map.of("errorType", error.getClass().getSimpleName(), "reason", "history_still_available"));
                    log.warn("AI messages committed but realtime delivery failed for space {}", spaceId, error);
                }
            }
        });
    }

    private void traceMilestone(boolean enabled, UUID id, int sequence, String step, String state, String target,
                                java.util.Map<String, Object> data) {
        if (!enabled) return;
        try {
            traces.milestone(id, sequence, step, state, target, data);
        } catch (RuntimeException error) {
            log.debug("Could not record trace {} step {}", id, step);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getSpaceChatHistory(Long spaceId) {
        User currentUser = userService.getCurrentUser();
        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() -> new AppException(ErrorCode.SPACE_NOT_FOUND));

        SpaceRole userRole = getUserRole(space, currentUser);
        if (currentUser.getRole() != Role.ROLE_ADMIN && userRole == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        List<ChatMessage> messages = chatMessageRepository.findBySpaceIdOrderByCreatedAtAsc(spaceId);
        return messages.stream()
                .filter(message -> message.getMessageType() != MessageType.AI_RESPONSE || !message.getText().isBlank())
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public void clearSpaceChatHistory(Long spaceId) {
        User currentUser = userService.getCurrentUser();
        Space space = spaceRepository.findForUpdate(spaceId)
                .orElseThrow(() -> new AppException(ErrorCode.SPACE_NOT_FOUND));

        SpaceRole userRole = getUserRole(space, currentUser);
        if (currentUser.getRole() != Role.ROLE_ADMIN && userRole != SpaceRole.OWNER) {
            throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        }

        chatMessageRepository.deleteBySpaceId(spaceId);
        space.setChatSummary(null);
        spaceRepository.save(space);
        chatStateNotifier.changed(spaceId, true);
    }

    private ChatMessageResponse mapToResponse(ChatMessage msg) {
        var response = com.mora.backend.util.ChatMessageMapper.toResponse(msg, objectMapper);
        response.setRequestId(msg.getRequestId());
        return response;
    }

    private boolean startTrace(UUID id, Long spaceId, Long userId, String question, AtomicReference<String> phase,
                               AtomicBoolean quotaExceeded) {
        try {
            if (!traces.enabled(spaceId) || !traces.start(id, spaceId, userId, question)) return false;
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    try {
                        traces.finish(id, status == STATUS_COMMITTED, phase.get(), quotaExceeded.get());
                    } catch (RuntimeException error) {
                        log.warn("Could not finish AI trace {}", id, error);
                    }
                }
            });
            return true;
        } catch (RuntimeException error) {
            log.warn("Could not start AI trace {}", id, error);
            return false;
        }
    }

    private void touchActivity(Space space) {
        space.setLastActivityAt(LocalDateTime.now());
        spaceRepository.save(space);
    }

    private SpaceRole getUserRole(Space space, User user) {
        if (user == null || space == null) return null;
        if (user.getRole() == Role.ROLE_ADMIN) return SpaceRole.OWNER;
        if (space.getUser() != null && space.getUser().getId().equals(user.getId())) return SpaceRole.OWNER;

        Optional<SpaceMember> memberOpt = spaceMemberRepository.findBySpaceIdAndUserId(space.getId(), user.getId());
        return memberOpt.map(SpaceMember::getRole).orElse(null);
    }
}
