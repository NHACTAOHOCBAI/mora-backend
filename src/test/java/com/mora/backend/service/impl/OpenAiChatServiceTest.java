package com.mora.backend.service.impl;

import com.mora.backend.client.AiServiceClient;
import com.mora.backend.controller.ChatController;
import com.mora.backend.service.AiChatProgress;
import com.mora.backend.service.ChatPageAccessToken;
import com.mora.backend.service.ChatTurnService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.mora.backend.exception.AppException;
import com.mora.backend.model.dto.request.SpaceChatRequest;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import com.mora.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class OpenAiChatServiceTest {
    @Mock SpaceRepository spaces;
    @Mock SpaceMemberRepository members;
    @Mock ChatMessageRepository messages;
    @Mock DocumentRepository documents;
    @Mock DocumentPageRepository pages;
    @Mock AiServiceClient ai;
    @Mock ChatSummaryHelper summaries;
    @Mock UserService users;
    @Mock SimpMessagingTemplate socket;
    @Mock JdbcTemplate jdbc;
    @Mock AiChatProgress progress;
    @InjectMocks ChatServiceImpl chat;

    @BeforeEach
    void startSynchronization() {
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach
    void clearSynchronization() {
        TransactionSynchronizationManager.clearSynchronization();
    }

    @Test
    void newUserCanChatWithoutAnyPersonalAiConfiguration() {
        var user = User.builder().id(1L).role(Role.ROLE_USER).build();
        var space = Space.builder().id(2L).user(user).build();
        when(users.getCurrentUser()).thenReturn(user);
        when(spaces.findById(2L)).thenReturn(Optional.of(space));
        when(documents.findBySpaceId(2L)).thenReturn(List.of());
        when(messages.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var response = new AiServiceClient.PythonChatResponse();
        response.answerFound = true;
        response.answer = "Xin chào";
        response.citations = List.of();
        when(ai.callChat(any())).thenReturn(response);
        var result = chat.chatWithSpace(SpaceChatRequest.builder().spaceId(2L).question("Chào").build());
        assertTrue(result.isAnswerFound());
        verifyNoInteractions(socket);
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(socket, times(2)).convertAndSend(eq("/topic/spaces/2/messages"), any(Object.class));
        assertEquals("Xin chào", result.getAnswer());
        verify(ai).callChat(argThat(request -> request.spaceId.equals(2L) && request.question.equals("Chào")));
    }

    @Test
    void publicChatUsesMetadataContractAndCanRollBack() throws Exception {
        var user = User.builder().id(1L).role(Role.ROLE_USER).build();
        var space = Space.builder().id(2L).user(user).build();
        when(users.getCurrentUser()).thenReturn(user);
        when(spaces.findById(2L)).thenReturn(Optional.of(space));
        when(messages.save(any())).thenAnswer(call -> call.getArgument(0));
        when(documents.findBySpaceId(2L)).thenReturn(List.of(
                Document.builder().id(7L).name("Ready.pdf").space(space).status(DocumentStatus.READY).build()));
        var pythonResponse = new AiServiceClient.PythonChatResponse();
        pythonResponse.answerFound = true;
        pythonResponse.answer = "Answer";
        pythonResponse.citations = List.of();
        when(ai.callChat(any())).thenAnswer(invocation -> {
            var payload = invocation.<AiServiceClient.PythonChatRequest>getArgument(0);
            assertEquals(payload.requestId.toString(), org.slf4j.MDC.get("chat_request_id"));
            return pythonResponse;
        });
        var tokens = new ChatPageAccessToken("test-secret", 600);
        ReflectionTestUtils.setField(chat, "chatPageAccessToken", tokens);
        ReflectionTestUtils.setField(chat, "metadataChatContract", true);
        var turns = mock(ChatTurnService.class);
        when(turns.execute(any())).thenAnswer(call -> chat.chatWithSpace(call.getArgument(0)));
        var http = MockMvcBuilders.standaloneSetup(new ChatController(chat, turns)).build();
        var targeted = post("/api/chat/space").contentType("application/json")
                .content("""
                        {"spaceId":2,"question":"Find a detail"}
                        """);
        var pageRange = post("/api/chat/space").contentType("application/json")
                .content("""
                        {"spaceId":2,"question":"Explain page 2"}
                        """);

        http.perform(targeted).andExpect(status().isOk());
        http.perform(pageRange).andExpect(status().isOk());
        verifyNoInteractions(pages);
        verify(ai, times(2)).callChat(argThat(call -> call.useDocumentPageApi && call.context.isEmpty()
                && call.documentIds.equals(List.of(7L))
                && tokens.verify(call.pageAccessToken).get("requestId", String.class)
                         .equals(call.requestId.toString())));

        ReflectionTestUtils.setField(chat, "metadataChatContract", false);
        when(pages.findByDocumentIdOrderByPageNumberAsc(7L)).thenReturn(List.of(
                DocumentPage.builder().pageNumber(2).text("Entire page").build()));
        http.perform(pageRange).andExpect(status().isOk());
        assertNull(org.slf4j.MDC.get("chat_request_id"));
        verify(ai).callChat(argThat(call -> !call.useDocumentPageApi && call.pageAccessToken == null
                && call.context.size() == 1 && call.context.getFirst().text.equals("Entire page")));
    }

    @Test
    void metadataWritesMessagesOnlyAfterAiReturns() {
        var user = User.builder().id(1L).role(Role.ROLE_USER).build();
        when(users.getCurrentUser()).thenReturn(user);
        when(spaces.findById(2L)).thenReturn(Optional.of(Space.builder().id(2L).user(user).build()));
        when(messages.save(any())).thenAnswer(call -> call.getArgument(0));
        ReflectionTestUtils.setField(chat, "metadataChatContract", true);
        ReflectionTestUtils.setField(chat, "chatPageAccessToken", new ChatPageAccessToken("test", 600));
        var response = new AiServiceClient.PythonChatResponse();
        response.answer = "Answer";
        response.citations = List.of();
        when(ai.callChat(any())).thenThrow(new AppException(com.mora.backend.exception.ErrorCode.AI_ENGINE_ERROR))
                .thenReturn(response);
        var request = SpaceChatRequest.builder().spaceId(2L).question("Question").build();

        assertThrows(AppException.class, () -> chat.chatWithSpace(request));
        verifyNoInteractions(messages, socket);
        chat.chatWithSpace(request);
        var order = inOrder(ai, messages);
        order.verify(ai, times(2)).callChat(any());
        order.verify(messages).save(argThat(message -> "user".equals(message.getSender())));
        order.verify(messages).save(argThat(message -> "assistant".equals(message.getSender())));
        verifyNoInteractions(socket);
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(socket, times(2)).convertAndSend(eq("/topic/spaces/2/messages"), any(Object.class));
    }

    @Test
    void staleAttemptCannotCompleteOrPublishMessages() {
        var user = User.builder().id(1L).role(Role.ROLE_USER).build();
        when(users.getCurrentUser()).thenReturn(user);
        when(spaces.findById(2L)).thenReturn(Optional.of(Space.builder().id(2L).user(user).build()));
        when(messages.save(any())).thenAnswer(call -> call.getArgument(0));
        var response = new AiServiceClient.PythonChatResponse();
        response.answer = "Stale";
        response.citations = List.of();
        when(ai.callChat(any())).thenReturn(response);
        var id = java.util.UUID.randomUUID();
        var attempt = java.util.UUID.randomUUID();
        var request = SpaceChatRequest.builder().spaceId(2L).question("Question").requestId(id).build();

        assertEquals(com.mora.backend.exception.ErrorCode.CHAT_REQUEST_PROCESSING,
                assertThrows(AppException.class, () -> chat.chatWithSpace(request, attempt)).getErrorCode());
        verify(jdbc).update(contains("AND attempt_id=?"), anyString(), eq(1L), eq(2L),
                eq(id.toString()), eq(attempt.toString()));
        TransactionSynchronizationManager.getSynchronizations().forEach(
                sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        verifyNoInteractions(socket);
    }

    @Test
    void nonmemberStillCannotCallSharedAi() {
        var user = User.builder().id(1L).role(Role.ROLE_USER).build();
        var owner = User.builder().id(9L).role(Role.ROLE_USER).build();
        when(users.getCurrentUser()).thenReturn(user);
        when(spaces.findById(2L)).thenReturn(Optional.of(Space.builder().id(2L).user(owner).build()));
        when(members.findBySpaceIdAndUserId(2L, 1L)).thenReturn(Optional.empty());
        assertThrows(AppException.class, () -> chat.chatWithSpace(
                SpaceChatRequest.builder().spaceId(2L).question("Chào").build()));
        verifyNoInteractions(ai);
    }

    @Test
    void rejectsDocumentFromAnotherSpaceBeforeReadingOrCallingAi() {
        var user = User.builder().id(1L).role(Role.ROLE_USER).build();
        when(users.getCurrentUser()).thenReturn(user);
        when(spaces.findById(2L)).thenReturn(Optional.of(Space.builder().id(2L).user(user).build()));
        when(documents.findAllById(List.of(7L))).thenReturn(List.of(Document.builder().id(7L)
                .space(Space.builder().id(9L).build()).status(DocumentStatus.READY).build()));
        assertThrows(AppException.class, () -> chat.chatWithSpace(SpaceChatRequest.builder()
                .spaceId(2L).question("Hỏi").documentIds(List.of(7L)).build()));
        verifyNoInteractions(ai, pages, messages);
    }

    @Test
    void onlyExistingReadyDocumentsAreAllowedInRetrievalAndRawContext() {
        var user = User.builder().id(1L).role(Role.ROLE_USER).build();
        var space = Space.builder().id(2L).user(user).build();
        when(users.getCurrentUser()).thenReturn(user);
        when(spaces.findById(2L)).thenReturn(Optional.of(space));
        when(documents.findBySpaceId(2L)).thenReturn(List.of(
                Document.builder().id(7L).name("Ready.pdf").space(space).status(DocumentStatus.READY).build(),
                Document.builder().id(8L).name("Failed.pdf").space(space).status(DocumentStatus.FAILED).build()));
        when(pages.findByDocumentIdOrderByPageNumberAsc(7L)).thenReturn(List.of());
        when(messages.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var response = new AiServiceClient.PythonChatResponse();
        response.answer = "OK";
        response.citations = List.of();
        when(ai.callChat(any())).thenReturn(response);
        var result = chat.chatWithSpace(SpaceChatRequest.builder().spaceId(2L).question("Hỏi").build());
        assertFalse(result.isAnswerFound());
        assertTrue(result.getCitations().isEmpty());
        verify(ai).callChat(argThat(request -> request.documentIds.equals(List.of(7L))
                && request.documentNames.equals(java.util.Map.of(7L, "Ready.pdf"))
                && !request.documentScopeExplicit));
        verify(pages, never()).findByDocumentIdOrderByPageNumberAsc(8L);
    }
}
