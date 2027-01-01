package com.mora.backend.service;

import com.mora.backend.exception.AppException;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.transaction.TestTransaction;

import static com.mora.backend.model.entity.NotificationType.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DataJpaTest(properties = {
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop", "spring.sql.init.mode=never"
})
@Import({NotificationDelivery.class, NotificationInbox.class, AdminContentService.class})
class NotificationInboxTest {
    @Autowired AdminContentService moderation;
    @Autowired jakarta.persistence.EntityManager em;
    @Autowired NotificationInbox inbox;
    @Autowired NotificationDelivery delivery;
    @Autowired UserRepository users;
    @Autowired SpaceRepository spaces;
    @Autowired DocumentRepository documents;
    @Autowired StudySetRepository studySets;
    @Autowired SpaceMemberRepository members;
    @Autowired SpaceMemberInvitationRepository invites;
    @MockitoBean UserService current;
    @MockitoBean BillingService billing;
    @MockitoBean SimpMessagingTemplate socket;
    User owner, guest;
    Space space;

    @BeforeEach void setup() {
        owner = account("owner");
        guest = account("guest");
        space = spaces.save(Space.builder().user(owner).name("Study").build());
        when(current.getCurrentUser()).thenReturn(guest);
    }

    User account(String name) {
        return users.save(User.builder().email(name + "@example.org").password("unused")
            .fullName(name).role(Role.ROLE_USER).build());
    }

    SpaceMemberInvitation invite() {
        var i = invites.save(SpaceMemberInvitation.builder().space(space).inviter(owner)
            .invitee(guest).role(SpaceRole.EDITOR).build());
        delivery.invitation(i);
        return i;
    }

    @Test void trashAndRestorePreserveMembershipAndIndependentDocumentTrash() {
        var request = new AdminContentService.Request("Nội dung trùng lặp");
        members.save(SpaceMember.builder().user(guest).space(space).role(SpaceRole.EDITOR).build());
        var doc = documents.save(Document.builder().name("PDF").storageUrl("file").space(space)
            .uploadedBy(owner).status(DocumentStatus.READY).build());
        em.flush();
        moderation.moveToTrash(AdminContentService.Kind.documents, doc.getId(), request);
        moderation.moveToTrash(AdminContentService.Kind.spaces, space.getId(), request);
        em.flush();
        em.clear();
        assertTrue(spaces.findById(space.getId()).isEmpty());
        assertTrue(members.findByUserId(guest.getId()).isEmpty());
        assertTrue(moderation.trash(AdminContentService.Kind.documents).isEmpty());
        var notices = inbox.list(NotificationInbox.Category.ALL, true, 10, null).items();
        assertEquals(1, notices.size());
        assertTrue(notices.getFirst().title().contains("đã bị khóa"));
        assertTrue(notices.getFirst().message().contains(request.message()));
        moderation.restore(AdminContentService.Kind.spaces, space.getId());
        assertEquals(1, members.findByUserId(guest.getId()).size());
        assertTrue(documents.findBySpaceId(space.getId()).isEmpty());
        assertEquals(doc.getId(), moderation.trash(AdminContentService.Kind.documents).getFirst().id());
        moderation.restore(AdminContentService.Kind.documents, doc.getId());
        assertEquals(1, documents.findBySpaceId(space.getId()).size());
    }

    @Test void paginationReadDeleteAndDeduplication() {
        var first = invite();
        delivery.invitation(first);
        invite();
        assertEquals(2, inbox.unread());
        var page = inbox.list(NotificationInbox.Category.SPACE, true, 1, null);
        assertNotNull(page.nextCursor());
        var second = inbox.list(NotificationInbox.Category.ALL, true, 1, page.nextCursor());
        var item = second.items().getFirst();
        assertEquals(first.getId(), item.targetId());
        assertNull(second.nextCursor());
        assertTrue(inbox.update(item.id(), NotificationInbox.Action.READ).read());
        assertEquals(1, inbox.unread());
        inbox.update(item.id(), NotificationInbox.Action.UNREAD);
        assertEquals(2, inbox.unread());
        inbox.update(item.id(), NotificationInbox.Action.DELETED);
        delivery.invitation(first);
        assertEquals(1, inbox.unread());
        inbox.readAll();
        assertEquals(0, inbox.unread());
        assertEquals(1, inbox.list(NotificationInbox.Category.ALL, false, 20, null).items().size());
    }

    @Test void onlyRecipientCanMutate() {
        invite();
        var id = inbox.list(NotificationInbox.Category.ALL, false, 8, null).items().getFirst().id();
        when(current.getCurrentUser()).thenReturn(owner);
        assertEquals(0, inbox.unread());
        assertThrows(AppException.class, () -> inbox.update(id, NotificationInbox.Action.DELETED));
    }

    @Test void rolesAndRedaction() {
        var editor = members.save(SpaceMember.builder().user(owner).space(space).role(SpaceRole.EDITOR).build());
        var viewer = members.save(SpaceMember.builder().user(guest).space(space).role(SpaceRole.VIEWER).build());
        delivery.joined(viewer);
        assertEquals(0, inbox.unread());
        when(current.getCurrentUser()).thenReturn(owner);
        assertEquals(1, inbox.unread());
        members.delete(editor);
        var n = inbox.list(NotificationInbox.Category.ALL, false, 8, null).items().getFirst();
        assertFalse(n.available());
        assertNull(n.spaceName());
        assertNull(n.spaceId());
    }

    @Test void rollbackDoesNotSend() {
        invite();
        TestTransaction.flagForRollback();
        TestTransaction.end();
        verifyNoInteractions(socket);
    }

    @Test void pdfAndStudyNotificationsRespectRecipientsAndTargets() {
        members.save(SpaceMember.builder().user(owner).space(space).role(SpaceRole.OWNER).build());
        members.save(SpaceMember.builder().user(guest).space(space).role(SpaceRole.VIEWER).build());
        var pdf = documents.save(Document.builder().space(space).uploadedBy(owner)
            .name("lesson.pdf").storageUrl("unused").status(DocumentStatus.INDEXING).build());
        pdf.setStatus(DocumentStatus.READY);
        delivery.completeDocument(pdf, space.getId(), "a");
        delivery.completeDocument(pdf, space.getId(), "a");
        assertEquals(0, inbox.unread());
        var set = studySets.save(StudySet.builder().space(space).createdBy(owner).title("Quiz").build());
        delivery.study(set);
        assertEquals(1, inbox.unread());
        assertEquals(set.getId(), inbox.list(NotificationInbox.Category.STUDY, false, 8, null).items().getFirst().targetId());
        when(current.getCurrentUser()).thenReturn(owner);
        assertEquals(1, inbox.unread());
        assertEquals(DOCUMENT_READY, inbox.list(NotificationInbox.Category.ALL, false, 8, null).items().getFirst().type());
        pdf.setStatus(DocumentStatus.FAILED);
        delivery.completeDocument(pdf, space.getId(), "b");
        assertEquals(DOCUMENT_FAILED, inbox.list(NotificationInbox.Category.ALL, false, 8, null).items().getFirst().type());
        documents.delete(pdf);
        assertFalse(inbox.list(NotificationInbox.Category.ALL, false, 8, null).items().getFirst().available());
    }

    @Test void warningsAreUniquePerPeriod() {
        var plan = com.mora.backend.model.dto.response.EntitlementResponse.builder()
            .periodStartedAt(java.time.LocalDateTime.now()).tokenLimit(100).tokensUsed(80).build();
        when(billing.getEntitlement(any())).thenReturn(plan);
        delivery.quota(guest.getId(), 100);
        plan.setTokensUsed(90);
        delivery.quota(guest.getId(), 100);
        assertEquals(1, inbox.unread());
        plan.setTokensUsed(120);
        delivery.quota(guest.getId(), 100);
        assertEquals(2, inbox.unread());
        plan.setPeriodStartedAt(plan.getPeriodStartedAt().plusMonths(1));
        delivery.quota(guest.getId(), 100);
        assertEquals(3, inbox.unread());
        plan.setPeriodStartedAt(plan.getPeriodStartedAt().plusMonths(1));
        plan.setTokensUsed(91);
        delivery.quota(guest.getId(), 1);
        assertEquals(3, inbox.unread(), "Do not replay a threshold crossed while muted");
    }

    @Test void acceptedInviteShowsActorAndDestinationOnlyWhileAccessible() {
        owner.setAvatarUrl("/owner.png");
        var invitation = invite();
        var pending = inbox.list(NotificationInbox.Category.ALL, false, 8, null).items().getFirst();
        assertEquals("owner", pending.actorName());
        assertEquals("/owner.png", pending.actorAvatarUrl());
        var member = members.save(SpaceMember.builder().user(guest).space(space).role(SpaceRole.VIEWER).build());
        invitation.setStatus(InvitationStatus.ACCEPTED);
        delivery.invitation(invitation);
        var accepted = inbox.list(NotificationInbox.Category.ALL, false, 8, null).items().getFirst();
        assertEquals(space.getId(), accepted.spaceId());
        assertEquals(space.getName(), accepted.spaceName());
        members.delete(member);
        var afterLeave = inbox.list(NotificationInbox.Category.ALL, false, 8, null).items().getFirst();
        assertNull(afterLeave.spaceId());
        assertNull(afterLeave.actorName());
        assertNull(afterLeave.actorAvatarUrl());
    }

    @Test void thresholds() {
        assertNull(NotificationDelivery.threshold(79, 100));
        assertEquals(AI_QUOTA_WARNING, NotificationDelivery.threshold(80, 100));
        assertEquals(AI_QUOTA_EXHAUSTED, NotificationDelivery.threshold(112, 100));
    }
}
