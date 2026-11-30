package com.mora.backend.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@RequiredArgsConstructor
public class AiChatProgress {
    private static final Set<String> MODEL_STAGES = Set.of("retrieving", "writing", "checking", "rewriting");
    private final SimpMessagingTemplate messaging;
    private final ConcurrentHashMap<UUID, ActiveChat> active = new ConcurrentHashMap<>();

    public void start(UUID id, Long spaceId, String question, User user) {
        var chat = new ActiveChat(spaceId);
        if (active.putIfAbsent(id, chat) != null) {
            throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                active.computeIfPresent(id, (key, current) -> {
                    publish(key, current, status == STATUS_COMMITTED ? "completed" : "failed", null, null);
                    return null;
                });
            }
        });
        active.computeIfPresent(id, (key, current) -> {
            publish(key, current, "analyzing", question, user.getFullName());
            return current;
        });
    }

    public boolean report(UUID id, String stage) {
        if (stage == null || !MODEL_STAGES.contains(stage)) return false;
        update(id, stage);
        return true;
    }

    public void saving(UUID id) {
        update(id, "saving");
    }

    private void update(UUID id, String stage) {
        active.computeIfPresent(id, (key, chat) -> {
            publish(key, chat, stage, null, null);
            return chat;
        });
    }

    private void publish(UUID id, ActiveChat chat, String stage, String question, String fullName) {
        var event = new ProgressEvent(id, ++chat.sequence, stage, question, fullName);
        try {
            messaging.convertAndSend("/topic/spaces/" + chat.spaceId + "/ai-progress", event);
        } catch (RuntimeException error) {
            log.warn("Could not deliver AI progress for request {}", id, error);
        }
    }

    private static final class ActiveChat {
        private final Long spaceId;
        private int sequence;

        private ActiveChat(Long spaceId) {
            this.spaceId = spaceId;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ProgressEvent(UUID requestId, int sequence, String stage, String question, String fullName) {}
}
