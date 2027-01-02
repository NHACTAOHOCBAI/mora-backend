package com.mora.backend.service;

import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import com.mora.backend.security.*;
import com.mora.backend.exception.AppException;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.mail.*;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.mockito.ArgumentCaptor;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.time.Instant;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT, properties={
    "spring.datasource.url=jdbc:h2:mem:settings;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password=", "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop", "spring.sql.init.mode=never",
    "r2.public-url=https://cdn.example.org", "password-recovery.enabled=true", "management.health.mail.enabled=false",
    "password-recovery.from=test@example.org", "password-recovery.frontend-url=http://localhost:5173"
})
class AccountSettingsTest {
    @Value("${local.server.port}") int port;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired AccountSessions sessions;
    @Autowired JwtTokenProvider jwt;
    @Autowired EntityManager em;
    @Autowired TransactionTemplate tx;
    @Autowired AvatarService avatars;
    @Autowired NotificationDelivery delivery;
    @Autowired NotificationRepository inbox;
    @MockitoBean StorageService storage;
    @MockitoBean JavaMailSender mail;
    private final HttpClient http = HttpClient.newHttpClient();
    private User user;
    private String token;

    private void mockMail() {
        when(mail.createMimeMessage()).thenAnswer(call -> new MimeMessage(
                jakarta.mail.Session.getInstance(new java.util.Properties())));
    }

    private String verificationToken(MimeMessage message) throws Exception {
        var part = (jakarta.mail.Multipart) message.getContent();
        while (part.getBodyPart(0).getContent() instanceof jakarta.mail.Multipart nested) part = nested;
        return part.getBodyPart(0).getContent().toString().split("#token=")[1].substring(0, 43);
    }

    @Test void registrationRequiresVerification() throws Exception {
        mockMail();
        String email = java.util.UUID.randomUUID() + "@example.org";
        String credentials = """
            {"email":"%s","password":"example123"}
            """.formatted(email);
        call(201, null, "POST", "auth/register", """
            {"email":"%s","password":"example123","fullName":"Mai Nguyen","acceptsTerms":true,"acceptsPrivacy":true}
            """.formatted(email));
        var message = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mail, timeout(5000)).send(message.capture());
        assertTrue(call(403, null, "POST", "auth/login", credentials).contains("1087"));
        call(200, null, "POST", "auth/verify-email", """
            {"token":"%s"}
            """.formatted(verificationToken(message.getValue())));
        assertTrue(call(200, null, "POST", "auth/login", credentials).contains("token"));
    }

    @Test void publicResendAcceptsUnknownAndUnverifiedEmails() throws Exception {
        mockMail();
        call(202, null, "POST", "auth/resend-verification", """
            {"email":"missing@example.org"}
            """);
        call(202, null, "POST", "auth/resend-verification", """
            {"email":"%s"}
            """.formatted(user.getEmail()));
        var message = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mail, timeout(5000)).send(message.capture());
        assertEquals(user.getEmail(), message.getValue().getAllRecipients()[0].toString());
        call(200, null, "POST", "auth/verify-email", """
            {"token":"%s"}
            """.formatted(verificationToken(message.getValue())));
    }

    @BeforeEach void setup() {
        user = users.save(User.builder().fullName("Mai").email(java.util.UUID.randomUUID()+"@example.org")
            .password(encoder.encode("before")).role(Role.ROLE_USER).build());
        token = sessions.issue(new AccountPrincipal(user), false);
    }
    @AfterEach void close() { http.close(); }

    private String call(int status, String auth, String method, String path, String json) throws Exception {
        var req = HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/"+path))
            .header("Content-Type","application/json")
            .method(method, HttpRequest.BodyPublishers.ofString(json));
        if (auth != null) req.header("Authorization","Bearer "+auth);
        var response = http.send(req.build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(status,response.statusCode(),response.body());
        return response.body();
    }

    @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;

    @Test void lockingRevokesSessionsAndUnlockingAllowsFreshLogin() throws Exception {
        user.setEmailVerifiedAt(java.time.LocalDateTime.now());
        users.save(user);
        User admin = users.save(User.builder().fullName("Admin").email(java.util.UUID.randomUUID()+"@example.org")
            .password("unused").role(Role.ROLE_ADMIN).active(true).build());
        String auth = sessions.issue(new AccountPrincipal(admin), false);
        String path = "admin/users/" + user.getId();
        String login = "{\"email\":\""+user.getEmail()+"\",\"password\":\"before\"}";
        String lock = "{\"active\":false}";
        call(400, auth, "PATCH", "admin/users/" + admin.getId() + "/status", lock);
        call(403, token, "PATCH", path + "/status", lock);
        call(200, auth, "PATCH", path + "/status", lock);
        call(401, token, "GET", "users/me", "");
        call(403, auth, "POST", path + "/impersonate", "");
        assertTrue(call(403, null, "POST", "auth/login", login).contains("bị khóa"));
        call(200, auth, "PATCH", path + "/status", "{\"active\":true}");
        call(401, token, "GET", "users/me", "");
        call(200, null, "POST", "auth/login", login);
        assertTrue(users.findById(user.getId()).orElseThrow().isActive());
    }

    @Test void usageFollowsRecordedOwnerAndSpace() throws Exception {
        User admin = users.save(User.builder().fullName("Admin").email(java.util.UUID.randomUUID()+"@example.org")
            .password("unused").role(Role.ROLE_ADMIN).active(true).build());
        String auth = sessions.issue(new AccountPrincipal(admin), false);
        Long sid = tx.execute(status -> {
            var space = Space.builder().name("Shared").user(admin).build();
            em.persist(space);
            for (int days : new int[]{0, 8, 40}) {
                var event = AiUsageEvent.builder().model("test").operation("chat").spaceId(space.getId())
                    .userId(days == 0 ? null : user.getId()).totalTokens(10)
                    .estimatedCostVnd(new java.math.BigDecimal("12.25")).build();
                em.persist(event);
                jdbc.update("update ai_usage_events set created_at=? where id=?",
                    java.time.LocalDate.now().minusDays(days).atStartOfDay(), event.getId());
            }
            return space.getId();
        });
        String spacePath = "admin/spaces/" + sid + "/ai-usage";
        String userPath = "admin/users/" + user.getId() + "/ai-usage";
        call(403, token, "GET", spacePath, "");
        call(400, auth, "GET", userPath + "?range=5", "");
        assertTrue(call(200, auth, "GET", spacePath + "?range=7", "").contains("\"totalTokens\":10"));
        assertTrue(call(200, auth, "GET", spacePath, "").contains("\"totalTokens\":20"));
        assertTrue(call(200, auth, "GET", spacePath + "?range=all", "").contains("\"totalCostVnd\":36.75"));
        assertTrue(call(200, auth, "GET", userPath + "?range=7", "").contains("\"totalTokens\":0"));
        assertTrue(call(200, auth, "GET", userPath, "").contains("\"totalTokens\":10"));
        assertTrue(call(200, auth, "GET", userPath + "?range=all", "").contains("\"totalTokens\":20"));
        assertTrue(call(200, auth, "GET", "admin/users/" + admin.getId() + "/ai-usage", "").contains("\"applicable\":false"));
    }

    @Test void guestsCanComparePlansButCannotAccessAccountBilling() throws Exception {
        assertTrue(call(200, null, "GET", "billing/plans", "").contains("\"tokenLimit\""));
        call(401, null, "GET", "billing/entitlement", "");
        call(401, null, "POST", "billing/plan-change", "{\"plan\":\"PRO\"}");
    }

    @Autowired com.mora.backend.repository.PlanUpgradeRepository upgrades;

    private String reviewerToken() {
        var admin = users.save(User.builder().fullName("Reviewer").email(java.util.UUID.randomUUID()+"@example.org")
                .password("unused").role(Role.ROLE_ADMIN).active(true).build());
        return sessions.issue(new AccountPrincipal(admin), false);
    }

    private String pendingId() {
        return upgrades.findByUserIdAndStatus(user.getId(), PlanUpgrade.Status.PENDING).orElseThrow().getId().toString();
    }

    @Test void upgradeRequiresReview() throws Exception {
        var admin = reviewerToken();
        String path = "billing/upgrade-requests", pro = "{\"plan\":\"PRO\"}";
        call(403, token, "POST", "billing/plan-change", pro);
        call(200, token, "POST", path, pro);
        var id = pendingId();
        assertEquals(PlanTier.FREE, users.findById(user.getId()).orElseThrow().getPlanTier());
        call(409, token, "POST", path, pro);
        assertTrue(call(200, token, "GET", "billing/entitlement", "").contains("pendingUpgrade"));
        String review = "admin/plan-requests/" + id + "/approve";
        call(403, token, "POST", review, "{}");
        assertTrue(call(200, admin, "GET", "admin/plan-requests?status=PENDING&q=Mai", "").contains(user.getEmail()));
        call(200, admin, "POST", review, "{}");
        call(409, admin, "POST", review, "{}");
        assertEquals(PlanTier.PRO, users.findById(user.getId()).orElseThrow().getPlanTier());
        assertTrue(call(200, token, "GET", path, "").contains("APPROVED"));
        call(200, token, "POST", "billing/plan-change", "{\"plan\":\"FREE\"}");
        call(409, token, "POST", path, "{\"plan\":\"TEAM\"}");
    }

    @Test void onlyOneAdminCanApprove() throws Exception {
        String a = reviewerToken(), b = reviewerToken();
        call(200, token, "POST", "billing/upgrade-requests", "{\"plan\":\"TEAM\"}");
        String id = pendingId();
        var start = new java.util.concurrent.CyclicBarrier(2);
        try (var pool = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var attempts = java.util.List.of(a, b).stream().map(auth -> pool.submit(() -> {
                var req = HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/api/admin/plan-requests/"+id+"/approve"))
                    .header("Authorization", "Bearer "+auth).POST(HttpRequest.BodyPublishers.noBody()).build();
                start.await(5, java.util.concurrent.TimeUnit.SECONDS);
                return http.send(req, HttpResponse.BodyHandlers.ofString()).statusCode();
            })).toList();
            int first = attempts.getFirst().get(), second = attempts.getLast().get();
            assertEquals(200, Math.min(first, second));
            assertEquals(409, Math.max(first, second));
        }
        assertEquals(1, jdbc.queryForObject("select count(*) from plan_change_history where user_id=? and source='approval'", Integer.class, user.getId()));
        assertEquals(1, jdbc.queryForObject("select count(*) from notifications where recipient_id=? and type='PLAN_APPROVED'", Integer.class, user.getId()));
        assertEquals(PlanTier.TEAM, users.findById(user.getId()).orElseThrow().getPlanTier());
    }

    @Test void rejectionAndCancellation() throws Exception {
        String path = "billing/upgrade-requests", team = "{\"plan\":\"TEAM\"}";
        String admin = reviewerToken();
        call(200, token, "POST", path, team);
        String reject = "admin/plan-requests/" + pendingId() + "/reject";
        call(400, admin, "POST", reject, "{\"reason\":\" \"}");
        call(200, admin, "POST", reject, "{\"reason\":\"Check details\"}");
        assertTrue(call(200, token, "GET", path, "").contains("Check details"));
        call(200, token, "POST", path, team);
        String cancel = path + "/" + pendingId();
        call(409, admin, "DELETE", cancel, "");
        call(200, token, "DELETE", cancel, "");
        assertEquals(PlanTier.FREE, users.findById(user.getId()).orElseThrow().getPlanTier());
    }

    @Test void adminCanSeeMemberPlan() throws Exception {
        user.setPlanTier(PlanTier.PRO);
        users.save(user);
        User admin = users.save(User.builder().fullName("Admin").email(java.util.UUID.randomUUID()+"@example.org")
            .password("unused").role(Role.ROLE_ADMIN).active(true).build());
        String detail = call(200, sessions.issue(new AccountPrincipal(admin), false), "GET", "admin/users/" + user.getId(), "");
        assertTrue(detail.contains("\"planTier\":\"PRO\""));
    }

    @Test void deviceOwnershipAndRevocation() throws Exception {
        String other = sessions.issue(new AccountPrincipal(user),false);
        String impersonation = sessions.issue(new AccountPrincipal(user),true);
        assertTrue(call(200,token,"GET","users/sessions","").contains("\"current\":true"));
        call(403,impersonation,"PUT","users/profile","{\"fullName\":\"Other\"}");
        call(403,impersonation,"GET","users/sessions","");
        call(400,token,"DELETE","users/sessions/"+jwt.parse(token).sessionId(),"");
        User second = users.save(User.builder().email("second@example.org").fullName("Other")
            .password("unused").role(Role.ROLE_USER).build());
        call(403,sessions.issue(new AccountPrincipal(second),false),"DELETE","users/sessions/"+jwt.parse(other).sessionId(),"");
        call(200,token,"DELETE","users/sessions/"+jwt.parse(other).sessionId(),"");
        call(401,other,"GET","users/me","");
        call(400,token,"POST","users/sessions/revoke-all","{\"password\":\"incorrect\"}");
        call(200,token,"POST","users/sessions/revoke-all","{\"password\":\"before\"}");
        call(401,token,"GET","users/me","");
        call(401,impersonation,"GET","users/me","");
    }

    @Test void passwordChangeInvalidatesEverySession() throws Exception {
        user.setEmailVerifiedAt(java.time.LocalDateTime.now());
        users.save(user);
        String second = sessions.issue(new AccountPrincipal(user),false);
        String path = "users/profile/password";
        call(400,token,"PUT",path,"{\"oldPassword\":\"wrong\",\"newPassword\":\"after123\"}");
        call(400,token,"PUT",path,"{\"oldPassword\":\"before\",\"newPassword\":\"before\"}");
        call(200,token,"PUT",path,"{\"oldPassword\":\"before\",\"newPassword\":\"after123\"}");
        call(401,token,"GET","users/me","");
        call(401,second,"GET","users/me","");
        assertTrue(call(200,null,"POST","auth/login","{\"email\":\""+user.getEmail()+"\",\"password\":\"after123\"}").contains("\"token\""));
    }

    @Test void mutedInvitationPreservesHistoryAndResetPreservesTheme() throws Exception {
        var invite = SpaceMemberInvitation.builder().id(71L).invitee(user).space(Space.builder().id(3L).build())
            .status(InvitationStatus.PENDING).build();
        tx.executeWithoutResult(s -> delivery.invitation(invite));
        assertTrue(call(200,token,"GET","users/preferences","").contains("\"spaceInvitation\":true"));
        call(200,token,"PATCH","users/preferences","{\"theme\":\"DARK\",\"notifications\":{\"spaceInvitation\":false}}");
        invite.setId(72L);
        tx.executeWithoutResult(s -> delivery.invitation(invite));
        assertTrue(inbox.findByRecipientIdAndEventKey(user.getId(),"invite:71").isPresent());
        assertTrue(inbox.findByRecipientIdAndEventKey(user.getId(),"invite:72").isEmpty());
        String result = call(200,token,"POST","users/preferences/reset-notifications","");
        assertTrue(result.contains("DARK") && result.contains("\"spaceInvitation\":true"));
        invite.setId(73L);
        tx.executeWithoutResult(s -> delivery.invitation(invite));
        assertTrue(inbox.findByRecipientIdAndEventKey(user.getId(),"invite:73").isPresent());
        assertTrue(inbox.findByRecipientIdAndEventKey(user.getId(),"invite:72").isEmpty());
    }

    @Test void verificationRequiresConfirmationAndCanOnlySucceedOnce() throws Exception {
        mockMail();
        String path = "users/email-verification/send";
        call(200,token,"POST",path,"");
        var message = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mail).send(message.capture());
        String raw = verificationToken(message.getValue());
        call(429,token,"POST",path,"");
        call(400,null,"POST","auth/verify-email","{\"token\":\"bad\"}");
        assertNull(users.findById(user.getId()).orElseThrow().getEmailVerifiedAt());
        String json = "{\"token\":\""+raw+"\"}";
        call(200,null,"POST","auth/verify-email",json);
        call(400,null,"POST","auth/verify-email",json);
        assertNotNull(users.findById(user.getId()).orElseThrow().getEmailVerifiedAt());
    }

    @Test void unavailableMailAndResendLimits() throws Exception {
        var disabled = new PasswordRecoveryMail(mail);
        assertThrows(AppException.class, () -> disabled.verifyEmail(user.getEmail(),"test"));
        verifyNoInteractions(mail);
        mockMail();
        String path = "users/email-verification/send";
        var message = ArgumentCaptor.forClass(MimeMessage.class);
        for (int i=0; i<5; i++) {
            call(200,token,"POST",path,"");
            tx.executeWithoutResult(s -> em.createQuery("update EmailVerificationToken t set t.createdAt=:past where t.user.id=:uid")
                .setParameter("past", Instant.now().minusSeconds(65)).setParameter("uid",user.getId()).executeUpdate());
        }
        verify(mail,times(5)).send(message.capture());
        call(429,token,"POST",path,"");
        String raw = verificationToken(message.getAllValues().getFirst());
        call(400,null,"POST","auth/verify-email","{\"token\":\""+raw+"\"}");
    }

    @Test void smtpFailureAndExpiredLink() throws Exception {
        mockMail();
        doThrow(new MailSendException("offline")).when(mail).send(any(MimeMessage.class));
        call(503,token,"POST","users/email-verification/send","");
        tx.executeWithoutResult(s -> {
            var link = new EmailVerificationToken();
            link.setUser(user);
            link.setCreatedAt(Instant.now().minusSeconds(1900));
            link.setExpiresAt(Instant.now().minusSeconds(100));
            link.setTokenHash(com.mora.backend.service.impl.PasswordRecoveryServiceImpl.hash("a".repeat(43)));
            em.persist(link);
        });
        call(400,null,"POST","auth/verify-email","{\"token\":\""+"a".repeat(43)+"\"}");
        call(200,token,"GET","users/me","");
    }

    @Test void avatarCroppedAndOwnedFilesCleanedAfterCommitOrRollback() throws Exception {
        assertThrows(AppException.class, () -> AvatarService.resize(new MockMultipartFile("file","a.png","image/png",new byte[10])));
        var out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(800,600,BufferedImage.TYPE_INT_ARGB),"png",out);
        var image = new MockMultipartFile("file","photo.png","image/png",out.toByteArray());
        when(storage.uploadFile(anyString(),any(),eq("image/png"))).thenAnswer(i -> "https://cdn.example.org/"+i.getArgument(0));
        tx.executeWithoutResult(s -> avatars.replace(em.find(User.class,user.getId()),image));
        var bytes = ArgumentCaptor.forClass(byte[].class);
        verify(storage).uploadFile(anyString(),bytes.capture(),eq("image/png"));
        var square = ImageIO.read(new ByteArrayInputStream(bytes.getValue()));
        assertEquals(512,square.getWidth());
        assertEquals(512,square.getHeight());
        var url = users.findById(user.getId()).orElseThrow().getAvatarUrl();
        tx.executeWithoutResult(s -> {avatars.replace(em.find(User.class,user.getId()),image);s.setRollbackOnly();});
        assertEquals(url,users.findById(user.getId()).orElseThrow().getAvatarUrl());
        verify(storage).deleteFile(anyString());
        call(200,token,"DELETE","users/profile/avatar","");
        verify(storage).deleteFile(url.substring("https://cdn.example.org/".length()));
    }
}
