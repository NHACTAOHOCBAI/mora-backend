package com.mora.backend.controller;

import com.mora.backend.exception.AppException;
import com.mora.backend.model.entity.*;
import com.mora.backend.repository.*;
import com.mora.backend.service.AiTraceStore;
import com.mora.backend.service.UserService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AiTraceControllerTest {
    private final AiTraceRunRepository runs = mock(AiTraceRunRepository.class);
    private final AiTraceSettingRepository settings = mock(AiTraceSettingRepository.class);
    private final SpaceRepository spaces = mock(SpaceRepository.class);
    private final SpaceMemberRepository members = mock(SpaceMemberRepository.class);
    private final UserService users = mock(UserService.class);
    private final AiTraceStore store = mock(AiTraceStore.class);
    private final AiTraceController controller = new AiTraceController(runs, settings, spaces, members, users, store);

    @Test
    void checks_membership_space_and_request_owner_before_exposing_events() {
        var owner = User.builder().id(1L).role(Role.ROLE_USER).build();
        var member = User.builder().id(2L).role(Role.ROLE_USER).build();
        var admin = User.builder().id(3L).role(Role.ROLE_ADMIN).build();
        var space = Space.builder().id(10L).user(owner).build();
        var requestId = UUID.randomUUID();
        var run = new AiTraceRun();
        run.setId(requestId);
        run.setSpaceId(10L);
        run.setUserId(1L);
        run.setStatus("completed");
        run.setStartedAt(Instant.now());
        when(spaces.findById(10L)).thenReturn(Optional.of(space));
        when(spaces.findById(12L)).thenReturn(Optional.of(Space.builder().id(12L).user(owner).build()));
        when(runs.findById(requestId)).thenReturn(Optional.of(run));
        when(users.getCurrentUser()).thenReturn(member);
        assertThrows(AppException.class, () -> controller.read(10L, requestId));
        when(members.findBySpaceIdAndUserId(10L, 2L)).thenReturn(Optional.of(mock(SpaceMember.class)));
        assertEquals(404, controller.read(10L, requestId).getStatusCode().value());
        assertThrows(AppException.class, () -> controller.configure(10L, new AiTraceController.Setting(true)));
        verifyNoInteractions(store);

        when(store.readEvents(run)).thenReturn(List.of());
        when(users.getCurrentUser()).thenReturn(owner);
        assertEquals(200, controller.read(10L, requestId).getStatusCode().value());
        assertEquals(404, controller.read(12L, requestId).getStatusCode().value());
        when(users.getCurrentUser()).thenReturn(admin);
        assertEquals(200, controller.read(10L, requestId).getStatusCode().value());
        assertTrue(controller.configure(10L, new AiTraceController.Setting(true)).enabled());
    }
}
