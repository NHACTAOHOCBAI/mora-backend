package com.mora.backend.service;

import com.mora.backend.exception.AppException;
import com.mora.backend.exception.ErrorCode;
import com.mora.backend.model.dto.request.SpaceChatRequest;
import com.mora.backend.model.dto.response.SpaceChatResponse;
import com.mora.backend.model.entity.Role;
import com.mora.backend.model.entity.Space;
import com.mora.backend.model.entity.User;
import com.mora.backend.repository.SpaceMemberRepository;
import com.mora.backend.repository.SpaceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatTurnServiceTest {
    private final ChatService chat = mock(ChatService.class);
    private final SpaceChatResponse response = SpaceChatResponse.builder().answer("Stored").build();
    private final UUID id = UUID.randomUUID();
    private final SpaceChatRequest request = SpaceChatRequest.builder().requestId(id)
            .spaceId(2L).question("Question").build();
    private JdbcTemplate jdbc;
    private ChatTurnService turns;

    @BeforeEach
    void setup() {
        var source = new DriverManagerDataSource("jdbc:h2:mem:" + id + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        jdbc = new JdbcTemplate(source);
        jdbc.execute("""
                CREATE TABLE ai_chat_turns (
                    user_id BIGINT, space_id BIGINT, request_id VARCHAR(36), content_hash VARCHAR(64),
                    status VARCHAR(20), response_json TEXT, attempt_id VARCHAR(36),
                    lease_expires_at TIMESTAMP WITH TIME ZONE, PRIMARY KEY (user_id, space_id, request_id)
                )
                """);
        var users = mock(UserService.class);
        var spaces = mock(SpaceRepository.class);
        var user = User.builder().id(1L).role(Role.ROLE_USER).build();
        when(users.getCurrentUser()).thenReturn(user);
        when(spaces.findById(2L)).thenReturn(Optional.of(Space.builder().id(2L).user(user).build()));
        turns = new ChatTurnService(jdbc, new DataSourceTransactionManager(source), users, chat,
                spaces, mock(SpaceMemberRepository.class));
    }

    @Test
    void duplicatesReturnProcessingThenStoredResultAndConflictsAreRejected() throws Exception {
        var started = new CountDownLatch(1);
        var finish = new CountDownLatch(1);
        when(chat.chatWithSpace(eq(request), any(UUID.class))).thenAnswer(call -> {
            started.countDown();
            assertTrue(finish.await(5, TimeUnit.SECONDS));
            jdbc.update("""
                    UPDATE ai_chat_turns SET status='COMPLETED', response_json=? WHERE attempt_id=?
                    """, "{\"answer\":\"Stored\"}", call.getArgument(1).toString());
            return response;
        });
        try (var executor = Executors.newSingleThreadExecutor()) {
            var first = executor.submit(() -> turns.execute(request));
            try {
                assertTrue(started.await(5, TimeUnit.SECONDS));
                assertEquals(ErrorCode.CHAT_REQUEST_PROCESSING,
                        assertThrows(AppException.class, () -> turns.execute(request)).getErrorCode());
                var conflict = SpaceChatRequest.builder().requestId(id).spaceId(2L).question("Different").build();
                assertEquals(ErrorCode.CHAT_REQUEST_CONFLICT,
                        assertThrows(AppException.class, () -> turns.execute(conflict)).getErrorCode());
            } finally {
                finish.countDown();
            }
            assertSame(response, first.get(5, TimeUnit.SECONDS));
        }
        assertEquals("Stored", turns.execute(request).getAnswer());
        verify(chat).chatWithSpace(eq(request), any(UUID.class));
    }

    @Test
    void expiredAttemptCanBeReclaimedAndItsFailureCannotOverwriteTheNewOwner() {
        when(chat.chatWithSpace(eq(request), any(UUID.class))).thenAnswer(first -> {
            jdbc.update("UPDATE ai_chat_turns SET lease_expires_at=NULL WHERE request_id=?", id.toString());
            assertSame(response, turns.execute(request));
            throw new IllegalStateException("old attempt failed");
        }).thenReturn(response);
        assertThrows(IllegalStateException.class, () -> turns.execute(request));
        assertEquals("PROCESSING", jdbc.queryForObject("SELECT status FROM ai_chat_turns", String.class));
        var attempts = org.mockito.ArgumentCaptor.forClass(UUID.class);
        verify(chat, times(2)).chatWithSpace(eq(request), attempts.capture());
        assertNotEquals(attempts.getAllValues().get(0), attempts.getAllValues().get(1));
    }
}
