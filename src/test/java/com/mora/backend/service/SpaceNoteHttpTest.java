package com.mora.backend.service;

import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import com.mora.backend.security.AccountSessions;
import com.mora.backend.security.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.messaging.simp.user.SimpUserRegistry;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:spaceNoteHttp;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=", "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop", "spring.sql.init.mode=never"
})
class SpaceNoteHttpTest {
    @Value("${local.server.port}") int port;
    @Autowired UserRepository users;
    @Autowired SpaceRepository spaces;
    @Autowired SpaceMemberRepository members;
    @Autowired AccountSessions sessions;
    @Autowired CustomUserDetailsService details;
    @Autowired SimpUserRegistry registry;
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void editsAreOrderedIdempotentAndVisibleOnlyToMembers() throws Exception {
        var owner = user("notes-owner");
        var editor = user("notes-editor");
        var viewer = user("notes-viewer");
        var outsider = user("notes-outsider");
        var space = spaces.save(Space.builder().user(owner).name("Study").build());
        var other = spaces.save(Space.builder().user(outsider).name("Other").build());
        var editorMembership = members.save(SpaceMember.builder().user(editor).space(space).role(SpaceRole.EDITOR).build());
        members.save(SpaceMember.builder().user(viewer).space(space).role(SpaceRole.VIEWER).build());
        String path = "/api/spaces/" + space.getId() + "/notes";
        try (var http = HttpClient.newHttpClient()) {
            var created = request(http, editor, "POST", path, null);
            assertEquals(201, created.statusCode(), created.body());
            long noteId = json.readTree(created.body()).path("result").path("id").asLong();
            var notePath = path + "/" + noteId;
            var renamed = request(http, editor, "PATCH", notePath, "{\"title\":\" Tổng hợp bài học \"}");
            assertEquals("Tổng hợp bài học", json.readTree(renamed.body()).path("result").path("title").asText());

            var frames = new LinkedBlockingQueue<String>();
            var socket = http.newWebSocketBuilder().buildAsync(uri("ws", "/ws"), new WebSocket.Listener() {
                @Override
                public java.util.concurrent.CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                    frames.add(data.toString());
                    ws.request(1);
                    return null;
                }
            }).join();
            try {
                socket.sendText("CONNECT\naccept-version:1.2\nhost:localhost\nAuthorization:" + auth(viewer) + "\n\n\0", true).join();
                assertTrue(String.valueOf(frames.poll(5, TimeUnit.SECONDS)).startsWith("CONNECTED"));
                socket.sendText("SUBSCRIBE\nid:notes\ndestination:/topic/spaces/" + space.getId() + "/notes\n\n\0", true).join();
                for (int i = 0; i < 80 && registry.findSubscriptions(match -> match.getId().equals("notes")).isEmpty(); i++) {
                    Thread.sleep(25);
                }
                assertFalse(registry.findSubscriptions(match -> match.getId().equals("notes")).isEmpty());
                var firstId = UUID.randomUUID();
                var update = update(firstId, "AQID");
                assertRevision(request(http, editor, "POST", notePath + "/updates", update), 1);
                String signal = frames.poll(5, TimeUnit.SECONDS);
                assertNotNull(signal);
                assertTrue(signal.contains("\"kind\":\"content\""), signal);
                assertTrue(signal.contains("\"updateId\":\"" + firstId + "\""), signal);
                assertFalse(signal.contains("AQID"));
                assertRevision(request(http, editor, "POST", notePath + "/updates", update), 1);
                assertEquals(409, request(http, editor, "POST", notePath + "/updates", update(firstId, "CQ==")).statusCode());
                assertRevision(request(http, owner, "POST", notePath + "/updates", update(UUID.randomUUID(), "BA==")), 2);
                var snapshot = request(http, viewer, "GET", notePath + "?after=1", null);
                assertEquals(200, snapshot.statusCode(), snapshot.body());
                var result = json.readTree(snapshot.body()).path("result");
                assertFalse(result.path("canWrite").asBoolean());
                assertEquals(1, result.path("updates").size());
                assertEquals("BA==", result.path("updates").get(0).path("data").asText());
                assertEquals(403, request(http, viewer, "POST", notePath + "/updates", update).statusCode());
                assertEquals(403, request(http, outsider, "GET", notePath, null).statusCode());
                assertEquals(404, request(http, outsider, "GET", "/api/spaces/" + other.getId() + "/notes/" + noteId, null).statusCode());
                assertEquals(403, request(http, viewer, "DELETE", notePath, null).statusCode());
                editorMembership.setRole(SpaceRole.VIEWER);
                members.save(editorMembership);
                assertEquals(403, request(http, editor, "POST", notePath + "/updates", update(UUID.randomUUID(), "BA==")).statusCode());
                assertEquals(204, request(http, owner, "DELETE", notePath, null).statusCode());
                assertEquals(404, request(http, viewer, "GET", notePath, null).statusCode());
            } finally {
                socket.abort();
            }
        }
    }

    private static String update(UUID id, String data) {
        return "{\"updateId\":\"" + id + "\",\"data\":\"" + data + "\"}";
    }

    private void assertRevision(HttpResponse<String> response, long revision) throws Exception {
        assertEquals(200, response.statusCode(), response.body());
        assertEquals(revision, json.readTree(response.body()).path("result").path("revision").asLong());
    }

    private User user(String name) {
        return users.save(User.builder().email(name + "@example.org").fullName(name).password("unused").role(Role.ROLE_USER).build());
    }

    private String auth(User user) {
        return "Bearer " + sessions.issue(details.loadById(user.getId().toString()), false);
    }

    private URI uri(String protocol, String path) {
        return URI.create(protocol + "://localhost:" + port + path);
    }

    private HttpResponse<String> request(HttpClient client, User user, String method, String path, String body) throws Exception {
        var request = HttpRequest.newBuilder(uri("http", path))
                .header("Authorization", auth(user)).header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(8))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
