package com.mora.backend.service;

import com.mora.backend.controller.InternalChatProgressController;
import com.mora.backend.model.entity.User;
import com.mora.backend.model.entity.Role;
import com.mora.backend.repository.SpaceMemberRepository;
import com.mora.backend.repository.SpaceRepository;
import com.mora.backend.repository.UserRepository;
import com.mora.backend.security.WebSocketAuthInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AiChatProgressTest {
    @Test
    void rejectsProgressSubscriptionsFromOutsidersAndClientPublications() {
        var users = mock(UserRepository.class);
        when(users.findById(4L)).thenReturn(Optional.of(User.builder().id(4L).role(Role.ROLE_USER).build()));
        var interceptor = new WebSocketAuthInterceptor(null, null, users, mock(SpaceRepository.class),
                mock(SpaceMemberRepository.class), null, null);

        for (var command : new StompCommand[]{StompCommand.SUBSCRIBE, StompCommand.SEND}) {
            var headers = StompHeaderAccessor.create(command);
            headers.setUser(() -> "4");
            headers.setDestination("/topic/spaces/7/ai-progress");
            headers.setLeaveMutable(true);
            var message = MessageBuilder.createMessage(new byte[0], headers.getMessageHeaders());
            assertThrows(SecurityException.class, () -> interceptor.preSend(message, null));
        }
    }

    @Test
    void sameRequestIdInDifferentSpacesUsesIndependentCallbacks() {
        var broker = mock(SimpMessagingTemplate.class);
        var progress = new AiChatProgress(broker);
        var requestId = UUID.randomUUID();
        var first = UUID.randomUUID();
        var second = UUID.randomUUID();
        var user = User.builder().fullName("An").build();
        TransactionSynchronizationManager.initSynchronization();
        try {
            progress.start(first, requestId, 7L, "Question", user);
            progress.start(second, requestId, 8L, "Question", user);
            progress.report(first, "checking");
            progress.report(second, "writing");
            verify(broker).convertAndSend("/topic/spaces/7/ai-progress",
                    new AiChatProgress.ProgressEvent(requestId, 2, "checking", null, null));
            verify(broker).convertAndSend("/topic/spaces/8/ai-progress",
                    new AiChatProgress.ProgressEvent(requestId, 2, "writing", null, null));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void restrictsCallbacksAndClearsProgressAfterRollback() {
        var broker = mock(SimpMessagingTemplate.class);
        var progress = new AiChatProgress(broker);
        var controller = new InternalChatProgressController(progress);
        ReflectionTestUtils.setField(controller, "internalKey", "test-key");
        var requestId = UUID.randomUUID();
        var attemptId = UUID.randomUUID();
        var update = new InternalChatProgressController.Update(attemptId, "checking");
        var topic = "/topic/spaces/7/ai-progress";
        TransactionSynchronizationManager.initSynchronization();
        try {
            progress.start(attemptId, requestId, 7L, "Why?", User.builder().fullName("An").build());
            assertEquals(401, controller.update("wrong", update).getStatusCode().value());
            assertEquals(400, controller.update("test-key", new InternalChatProgressController.Update(
                    attemptId, "completed")).getStatusCode().value());
            assertEquals(204, controller.update("test-key", update).getStatusCode().value());
            TransactionSynchronizationManager.getSynchronizations().forEach(
                    sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
            controller.update("test-key", update);

            var ordered = inOrder(broker);
            ordered.verify(broker).convertAndSend(topic,
                    new AiChatProgress.ProgressEvent(requestId, 1, "analyzing", "Why?", "An"));
            ordered.verify(broker).convertAndSend(topic,
                    new AiChatProgress.ProgressEvent(requestId, 2, "checking", null, null));
            ordered.verify(broker).convertAndSend(topic,
                    new AiChatProgress.ProgressEvent(requestId, 3, "failed", null, null));
            ordered.verifyNoMoreInteractions();
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}
