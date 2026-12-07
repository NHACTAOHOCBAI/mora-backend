package com.mora.backend.service;

import com.fasterxml.jackson.annotation.JsonInclude;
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
    private final ConcurrentHashMap<Turn, ActiveChat> active = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Turn> callbacks = new ConcurrentHashMap<>();

    public void start(UUID attempt, UUID requestId, Long spaceId, String question, User user) {
        var turn = new Turn(user.getId(), spaceId, requestId);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                callbacks.remove(attempt, turn);
                active.computeIfPresent(turn, (key, current) -> {
                    if (!current.attempt.equals(attempt)) return current;
                    publish(turn, current, status == STATUS_COMMITTED ? "completed" : "failed", null, null);
                    return null;
                });
            }
        });
        callbacks.put(attempt, turn);
        active.compute(turn, (key, previous) -> {
            var chat = new ActiveChat(attempt, previous == null ? 0 : previous.sequence);
            publish(turn, chat, "analyzing", question, user.getFullName());
            return chat;
        });
    }

    public boolean report(UUID attempt, String stage) {
        if (stage == null || !MODEL_STAGES.contains(stage)) return false;
        update(attempt, stage);
        return true;
    }

    public void saving(UUID attempt) {
        update(attempt, "saving");
    }

    private void update(UUID attempt, String stage) {
        var turn = callbacks.get(attempt);
        if (turn == null) return;
        active.computeIfPresent(turn, (key, chat) -> {
            if (chat.attempt.equals(attempt)) publish(turn, chat, stage, null, null);
            return chat;
        });
    }

    private void publish(Turn turn, ActiveChat chat, String stage, String question, String fullName) {
        var event = new ProgressEvent(turn.requestId(), ++chat.sequence, stage, question, fullName);
        try {
            messaging.convertAndSend("/topic/spaces/" + turn.spaceId() + "/ai-progress", event);
        } catch (RuntimeException error) {
            log.warn("Could not deliver AI progress for request {}", turn.requestId(), error);
        }
    }

    private record Turn(Long userId, Long spaceId, UUID requestId) {}

    private static final class ActiveChat {
        private final UUID attempt;
        private int sequence;

        private ActiveChat(UUID attempt, int sequence) {
            this.attempt = attempt;
            this.sequence = sequence;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ProgressEvent(UUID requestId, int sequence, String stage, String question, String fullName) {}
}
