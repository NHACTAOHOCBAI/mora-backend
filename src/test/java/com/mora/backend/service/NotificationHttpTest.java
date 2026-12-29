package com.mora.backend.service;

import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import com.mora.backend.security.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import org.springframework.transaction.support.TransactionTemplate;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
    "spring.datasource.url=jdbc:h2:mem:notificationHttp;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=", "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop", "spring.sql.init.mode=never"
})
class NotificationHttpTest {
    @Value("${local.server.port}") int port;
    @Autowired UserRepository users;
    @Autowired SpaceRepository spaces;
    @Autowired SpaceMemberRepository members;
    @Autowired NotificationDelivery delivery;
    @Autowired NotificationRepository notifications;
    @Autowired AccountSessions tokens;
    @Autowired CustomUserDetailsService details;
    @Autowired SimpUserRegistry registry;
    @Autowired TransactionTemplate tx;

    private User account(String name) {
        return users.save(User.builder().email(name + "@example.org").fullName(name)
            .password("unused").role(Role.ROLE_USER).build());
    }

    private String auth(User user) {
        return "Bearer " + tokens.issue(details.loadById(user.getId().toString()), false);
    }

    private HttpResponse<String> request(HttpClient http, User user, String method, String path) throws Exception {
        var req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/notifications" + path))
            .timeout(Duration.ofSeconds(5)).header("Authorization", auth(user))
            .method(method, HttpRequest.BodyPublishers.noBody()).build();
        return http.send(req, HttpResponse.BodyHandlers.ofString());
    }

    @Test void privateSubscriptionAndRestInbox() throws Exception {
        var owner = account("owner");
        var viewer = account("viewer");
        var editor = account("editor");
        var space = spaces.save(Space.builder().user(owner).name("Study").build());
        members.save(SpaceMember.builder().user(owner).space(space).role(SpaceRole.OWNER).build());
        members.save(SpaceMember.builder().user(editor).space(space).role(SpaceRole.EDITOR).build());
        var joined = members.save(SpaceMember.builder().user(viewer).space(space).role(SpaceRole.VIEWER).build());
        var frames = new LinkedBlockingQueue<String>();
        try (var http = HttpClient.newHttpClient()) {
            String ownerToken = auth(owner);
            var ws = http.newWebSocketBuilder().buildAsync(URI.create("ws://localhost:" + port + "/ws"),
                new WebSocket.Listener() {
                    @Override public CompletionStage<?> onText(WebSocket socket, CharSequence data, boolean last) {
                        frames.add(data.toString());
                        socket.request(1);
                        return null;
                    }
                }).join();
            try {
                ws.sendText("CONNECT\naccept-version:1.2\nhost:localhost\nAuthorization:" + ownerToken + "\n\n\0", true).join();
                assertTrue(String.valueOf(frames.poll(5, TimeUnit.SECONDS)).startsWith("CONNECTED"));
                ws.sendText("SUBSCRIBE\nid:inbox\ndestination:/user/queue/notifications\n\n\0", true).join();
                for (int i = 0; i < 100 && registry.findSubscriptions(s -> s.getId().equals("inbox")).isEmpty(); i++)
                    Thread.sleep(30);
                assertFalse(registry.findSubscriptions(s -> s.getId().equals("inbox")).isEmpty());
                tx.executeWithoutResult(status -> delivery.joined(joined));
                assertTrue(String.valueOf(frames.poll(5, TimeUnit.SECONDS)).contains("NOTIFICATION_CREATED"));
                assertTrue(request(http, owner, "GET", "?size=8").body().contains("SPACE_MEMBER_JOINED"));
                assertTrue(request(http, editor, "GET", "/unread-count").body().contains("\"result\":1"));
                assertTrue(request(http, viewer, "GET", "/unread-count").body().contains("\"result\":0"));
                var n = notifications.findByRecipientIdAndEventKey(owner.getId(), "join:" + joined.getId()).orElseThrow();
                String path = "/" + n.getId();
                assertFalse(request(http, viewer, "PATCH", path + "/read").body().contains("SPACE_MEMBER_JOINED"));
                assertTrue(request(http, owner, "PATCH", path + "/read").body().contains("\"read\":true"));
                assertTrue(String.valueOf(frames.poll(5, TimeUnit.SECONDS)).contains("NOTIFICATION_READ"));
                assertEquals(200, request(http, owner, "DELETE", path).statusCode());
                assertFalse(request(http, owner, "GET", "").body().contains("SPACE_MEMBER_JOINED"));
                var logout = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/auth/logout"))
                    .header("Authorization", ownerToken).POST(HttpRequest.BodyPublishers.noBody()).build();
                assertEquals(200, http.send(logout, HttpResponse.BodyHandlers.ofString()).statusCode());
                for (int i=0; i<100 && !ws.isInputClosed(); i++) Thread.sleep(30);
                assertTrue(ws.isInputClosed());
            } finally {
                ws.abort();
            }
        }
    }
}
