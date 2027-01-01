package com.mora.backend.service;

import com.mora.backend.exception.AppException;
import com.mora.backend.model.dto.request.PlanChangeRequest;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import com.mora.backend.service.impl.AiUsageServiceImpl;
import com.mora.backend.service.impl.BillingServiceImpl;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
    "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
    "spring.jpa.hibernate.ddl-auto=create-drop", "spring.sql.init.mode=never"
})
@Import({BillingServiceImpl.class, AiUsageServiceImpl.class})
class BillingTest {
    @Autowired BillingService billing;
    @Autowired AiUsageService usage;
    @Autowired AiUsageEventRepository events;
    @Autowired UserRepository users;
    @Autowired SpaceRepository spaces;
    @Autowired PlanChangeHistoryRepository history;
    @MockitoBean NotificationDelivery notifications;
    User owner;

    @BeforeEach void setup() {
        owner = users.saveAndFlush(User.builder().email("owner@example.org").password("unused")
                .fullName("Owner").role(Role.ROLE_USER).build());
    }

    void change(PlanTier tier) {
        billing.changePlan(owner, new PlanChangeRequest(tier), "self_service");
        users.flush();
    }

    void expire() {
        owner.setPlanPeriodEndsAt(LocalDateTime.now().minusHours(1));
        users.flush();
    }

    @Test void upgradeRetryCancelAndRenew() {
        assertEquals(PlanTier.FREE, billing.getEntitlement(owner).getPlan());
        change(PlanTier.PRO);
        var start = owner.getPlanPeriodStartedAt();
        change(PlanTier.PRO);
        assertEquals(1, history.count());
        assertTrue(java.time.Duration.between(start, owner.getPlanPeriodStartedAt()).abs().toNanos() < 1000);
        change(PlanTier.TEAM);
        change(PlanTier.PRO);
        assertNull(billing.cancelScheduledPlan(owner).getScheduledPlan());
        users.flush();
        change(PlanTier.FREE);
        expire();
        assertEquals(PlanTier.FREE, billing.getEntitlement(owner).getPlan());
    }

    @Test void tooManySpacesAtRenewalKeepsCurrentPlan() {
        change(PlanTier.PRO);
        change(PlanTier.FREE);
        for (int i = 0; i < 3; i++) spaces.save(Space.builder().user(owner).name("Study " + i).build());
        expire();
        var result = billing.getEntitlement(owner);
        assertTrue(result.isDowngradeBlocked());
        assertNull(result.getScheduledPlan());
        assertEquals(PlanTier.PRO, result.getPlan());
        assertEquals(3, result.getOwnedSpaces());
    }

    @Test void adminTrafficIsRecordedButOnlyMemberTrafficConsumesQuota() {
        billing.getEntitlement(owner);
        var space = spaces.saveAndFlush(Space.builder().user(owner).name("Study").build());
        var items = List.of(new AiUsageService.UsageItem("chat", "test", 300000, 0, 0, 300000, null, null));
        var admin = User.builder().role(Role.ROLE_ADMIN).build();
        try {
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    "admin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
            usage.record(items, space.getId(), null);
        } finally {
            SecurityContextHolder.clearContext();
        }
        assertEquals(0, billing.getEntitlement(owner).getTokensUsed());
        usage.record(items, space.getId(), null);
        assertEquals(2, events.count());
        assertThrows(AppException.class, () -> billing.requireCanUseAi(space, owner));
        assertEquals(BillingService.AiAllowance.ADMIN_EXEMPT, billing.requireCanUseAi(space, admin));
    }

    @Test void legacyAdminIsExempt() {
        owner.setRole(Role.ROLE_ADMIN);
        users.flush();
        assertTrue(billing.getEntitlement(owner).isUnlimited());
        billing.requireCanCreateSpace(owner);
        assertThrows(AppException.class, () -> change(PlanTier.TEAM));
    }
}
