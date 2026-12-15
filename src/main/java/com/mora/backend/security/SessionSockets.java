package com.mora.backend.security;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.WebSocketHandlerDecorator;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionSockets {
    public record Revoked(UUID id) {}
    private record Binding(UUID id, Instant expiry) {}
    private final Map<String, WebSocketSession> sockets = new ConcurrentHashMap<>();
    private final Map<String, Binding> bindings = new ConcurrentHashMap<>();

    public WebSocketHandler decorate(WebSocketHandler delegate) {
        return new WebSocketHandlerDecorator(delegate) {
            @Override public void afterConnectionEstablished(WebSocketSession session) throws Exception {
                sockets.put(session.getId(), session);
                super.afterConnectionEstablished(session);
            }
            @Override public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
                sockets.remove(session.getId());
                bindings.remove(session.getId());
                super.afterConnectionClosed(session, status);
            }
        };
    }

    public void bind(String socket, UUID id, Instant expiry) {
        bindings.put(socket, new Binding(id, expiry));
    }

    private void close(String socket) {
        var session = sockets.get(socket);
        if (session != null) {
            try { session.close(CloseStatus.POLICY_VIOLATION); }
            catch (java.io.IOException ignored) { /* already disconnected */ }
        }
    }

    @TransactionalEventListener
    public void disconnect(Revoked event) {
        bindings.forEach((socket, b) -> { if (event.id().equals(b.id())) close(socket); });
    }

    @Scheduled(fixedDelay=30000)
    public void expire() {
        Instant now = Instant.now();
        bindings.forEach((socket, b) -> { if (!b.expiry().isAfter(now)) close(socket); });
    }
}
