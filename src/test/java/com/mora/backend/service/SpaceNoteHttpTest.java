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
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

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
    @Autowired DocumentRepository documents;
    @Autowired DocumentPageRepository pages;
    @Autowired SpaceNoteRepository notes;
    @Autowired ChatMessageRepository messages;
    @Autowired SpaceRepository spaces;
    @Autowired SpaceMemberRepository members;
    @Autowired AccountSessions sessions;
    @Autowired CustomUserDetailsService details;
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
            var message = messages.save(ChatMessage.builder().space(space).sender("assistant").text("Answer").build());
            String source = "{\"messageId\":" + message.getId() + "}";
            assertEquals(403, request(http, viewer, "POST", path, source).statusCode());
            var created = request(http, editor, "POST", path, source);
            assertEquals(200, created.statusCode(), created.body());
            long noteId = json.readTree(created.body()).path("result").path("id").asLong();
            var reopened = request(http, viewer, "POST", path, source);
            assertEquals(noteId, json.readTree(reopened.body()).path("result").path("id").asLong());
            var memberMessage = messages.save(ChatMessage.builder().space(space).user(editor)
                    .sender("user").text("My answer").build());
            String memberSource = "{\"messageId\":" + memberMessage.getId() + "}";
            var memberNote = request(http, owner, "POST", path, memberSource);
            assertEquals(200, memberNote.statusCode(), memberNote.body());
            assertEquals(editor.getFullName() + " · My answer",
                    json.readTree(memberNote.body()).path("result").path("source").path("label").asText());
            assertEquals(400, request(http, outsider, "POST", "/api/spaces/" + other.getId() + "/notes", memberSource).statusCode());
            messages.deleteById(message.getId());
            var notePath = path + "/" + noteId;
            var firstId = UUID.randomUUID();
            var update = update(firstId, "AQID");
            assertRevision(request(http, editor, "POST", notePath + "/updates", update), 1);
            assertRevision(request(http, editor, "POST", notePath + "/updates", update), 1);
            assertEquals(409, request(http, editor, "POST", notePath + "/updates", update(firstId, "CQ==")).statusCode());
            var stale = update(UUID.randomUUID(), "BA==");
            assertEquals(409, request(http, owner, "POST", notePath + "/updates", stale).statusCode());
            var fresh = stale.replace("\"revision\":0", "\"revision\":1,\"title\":\"Updated\"");
            assertRevision(request(http, owner, "POST", notePath + "/updates", fresh), 2);
            var snapshot = request(http, viewer, "GET", notePath + "?after=1", null);
            assertEquals(200, snapshot.statusCode(), snapshot.body());
            var result = json.readTree(snapshot.body()).path("result");
            assertFalse(result.path("note").path("source").path("available").asBoolean(true));
            assertEquals("Updated", result.path("note").path("title").asText());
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
        }
    }

    @Test
    void pdfNotesAreUniquePerPageAndSpace() throws Exception {
        var owner = user("pdf-note-owner");
        var space = spaces.save(Space.builder().user(owner).name("PDF notes").build());
        var other = spaces.save(Space.builder().user(owner).name("Other PDF space").build());
        var document = documents.save(Document.builder().space(space).name("Biology.pdf")
                .storageUrl("biology.pdf").contentType("application/pdf").status(DocumentStatus.READY).build());
        for (int page : new int[]{12, 13}) {
            pages.save(DocumentPage.builder().document(document).pageNumber(page).text("").build());
        }
        String path = "/api/spaces/" + space.getId() + "/notes";
        String page12 = "{\"documentId\":" + document.getId() + ",\"pageNumber\":12}";
        try (var http = HttpClient.newHttpClient();
             var executor = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var ready = new java.util.concurrent.CyclicBarrier(2);
            java.util.concurrent.Callable<Long> open = () -> {
                var response = request(http, owner, "POST", path, page12);
                assertEquals(200, response.statusCode(), response.body());
                var note = json.readTree(response.body()).path("result");
                assertEquals("Biology.pdf", note.path("source").path("label").asText());
                return note.path("id").asLong();
            };
            var calls = executor.invokeAll(java.util.List.of(open, open));
            long id = calls.get(0).get();
            assertEquals(id, calls.get(1).get().longValue());
            String page13 = "{\"documentId\":" + document.getId() + ",\"pageNumber\":13}";
            String invalid = page13.substring(0, page13.length() - 1) + ",\"initialUpdate\":" + update(UUID.randomUUID(), "!") + "}";
            assertEquals(400, request(http, owner, "POST", path, invalid).statusCode());
            assertTrue(notes.findBySpaceIdAndDocumentIdAndPageNumber(space.getId(), document.getId(), 13).isEmpty());
            String seeded = page13.substring(0, page13.length() - 1) + ",\"initialUpdate\":" + update(UUID.randomUUID(), "AQID") + "}";
            var next = request(http, owner, "POST", path, seeded);
            assertEquals(200, next.statusCode(), next.body());
            long nextId = json.readTree(next.body()).path("result").path("id").asLong();
            assertNotEquals(id, nextId);
            assertEquals(200, request(http, owner, "POST", path, seeded).statusCode());
            var seededNote = request(http, owner, "GET", path + "/" + nextId, null);
            assertEquals(1, json.readTree(seededNote.body()).path("result").path("updates").size());
            assertEquals(400, request(http, owner, "POST", "/api/spaces/" + other.getId() + "/notes", page12).statusCode());
            assertEquals(400, request(http, owner, "POST", path, "{\"documentId\":" + document.getId() + ",\"pageNumber\":14}").statusCode());
            var legacy = notes.save(SpaceNote.builder().title("Old note").space(space).updatedAt(java.time.Instant.now()).build());
            var snapshot = request(http, owner, "GET", path + "/" + legacy.getId(), null);
            assertEquals(200, snapshot.statusCode());
            assertFalse(json.readTree(snapshot.body()).path("result").path("note").path("source").isObject());
        }
    }

    private static String update(UUID id, String data) {
        return "{\"revision\":0,\"updateId\":\"" + id + "\",\"data\":\"" + data + "\"}";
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
