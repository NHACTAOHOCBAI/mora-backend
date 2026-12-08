package com.mora.backend.service;

import com.mora.backend.controller.InternalChatPageController;
import com.mora.backend.controller.InternalChatPageController.PageRequest;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class InternalChatPageControllerTest {
    private final ChatPageAccessToken tokens = new ChatPageAccessToken("page-test-secret", 600);
    private final DocumentRepository documents = mock(DocumentRepository.class);
    private final DocumentPageRepository pages = mock(DocumentPageRepository.class);
    private final SpaceMemberRepository members = mock(SpaceMemberRepository.class);
    private final User actor = User.builder().id(1L).active(true).role(Role.ROLE_USER).build();
    private final Space space = Space.builder().id(2L).user(User.builder().id(3L).build()).build();
    private final UUID id = UUID.randomUUID();
    private InternalChatPageController controller;

    @BeforeEach
    void setup() {
        var users = mock(UserRepository.class);
        var spaces = mock(SpaceRepository.class);
        when(users.findById(1L)).thenReturn(Optional.of(actor));
        when(spaces.findById(2L)).thenReturn(Optional.of(space));
        when(members.findBySpaceIdAndUserId(2L, 1L)).thenReturn(Optional.of(new SpaceMember()));
        controller = new InternalChatPageController(tokens, documents, pages, users, spaces, members,
                mock(BillingService.class));
        ReflectionTestUtils.setField(controller, "internalKey", "service-key");
    }

    @Test
    void servesOnlyTheRequestedCompletePageAndChecksTheServiceKey() {
        String text = "Full page text ".repeat(2000);
        when(documents.findById(4L)).thenReturn(Optional.of(document(space, DocumentStatus.READY)));
        when(pages.findByDocumentIdOrderByPageNumberAsc(4L)).thenReturn(List.of(
                DocumentPage.builder().pageNumber(1).text("First").build(),
                DocumentPage.builder().pageNumber(2).text(text).build()));
        var request = new PageRequest(token(), List.of(4L), id.toString(), 2, null);

        assertEquals(401, controller.getPages("wrong", request).getStatusCode().value());
        var response = controller.getPages("service-key", request);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(Map.of("pages", List.of(new InternalChatPageController.Page(4L, "Source", 2, text))),
                response.getBody());
    }

    @Test
    void rejectsExpiredTokenAndWrongTurnBeforeReadingPages() {
        String expired = new ChatPageAccessToken("page-test-secret", -10).issue(actor, 2L, List.of(4L), id);
        assertEquals(401, status(expired, id));
        assertEquals(403, status(token(), UUID.randomUUID()));
        verifyNoInteractions(pages, documents);
    }

    @Test
    void rechecksSpaceMembershipDocumentSpaceAndReadyStateAtFetchTime() {
        String capability = token();
        when(documents.findById(4L)).thenReturn(
                Optional.of(document(Space.builder().id(99L).build(), DocumentStatus.READY)),
                Optional.of(document(space, DocumentStatus.FAILED)));
        assertEquals(403, status(capability, id));
        assertEquals(403, status(capability, id));
        when(members.findBySpaceIdAndUserId(2L, 1L)).thenReturn(Optional.empty());
        assertEquals(403, status(capability, id));
        verify(documents, times(2)).findById(4L);
        verifyNoInteractions(pages);
    }

    private int status(String capability, UUID request) {
        return controller.getPages("service-key", new PageRequest(capability, List.of(4L),
                request.toString(), null, null)).getStatusCode().value();
    }

    private String token() {
        return tokens.issue(actor, 2L, List.of(4L), id);
    }

    private Document document(Space owner, DocumentStatus status) {
        return Document.builder().id(4L).name("Source").space(owner).status(status).build();
    }
}
