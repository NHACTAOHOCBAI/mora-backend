package com.mora.backend.service;

import com.mora.backend.exception.AppException;
import com.mora.backend.model.entity.PlanUpgrade;
import com.mora.backend.model.entity.Role;
import com.mora.backend.model.entity.User;
import com.mora.backend.repository.PlanUpgradeRepository;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import java.util.stream.LongStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UpgradePaginationTest {
    private final PlanUpgradeRepository requests = mock(PlanUpgradeRepository.class);
    private final UserService users = mock(UserService.class);
    private final UpgradeService service = new UpgradeService(requests, null, null, null, users);

    @ParameterizedTest
    @ValueSource(ints = {10, 20, 50})
    void returnsLastPageOfFiftyThreeRequests(int limit) {
        var admin = User.builder().id(1L).email("admin@example.test").role(Role.ROLE_ADMIN).build();
        when(users.getCurrentUser()).thenReturn(admin);
        when(requests.search(eq(PlanUpgrade.Status.PENDING), isNull(), eq(""), any())).thenAnswer(call -> {
            Pageable page = call.getArgument(3);
            assertEquals(limit, page.getPageSize());
            assertEquals(50 / limit, page.getPageNumber());
            assertTrue(page.getSort().getOrderFor("createdAt").isAscending());
            var rows = LongStream.range(page.getOffset(), 53)
                .mapToObj(id -> PlanUpgrade.builder().id(id).user(admin).build()).toList();
            return new PageImpl<>(rows, page, 53);
        });
        var result = service.list(true, PlanUpgrade.Status.PENDING, null, "", 50 / limit, limit);
        assertEquals(53, result.total());
        assertEquals(53 % limit, result.items().size());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 51})
    void rejectsInvalidLimit(int limit) {
        assertThrows(AppException.class, () -> service.list(true, null, null, "", 0, limit));
    }
}
