package com.mora.backend.service.impl;

import com.mora.backend.exception.AppException;
import com.mora.backend.model.entity.Space;
import com.mora.backend.model.entity.User;
import com.mora.backend.repository.SpaceMemberRepository;
import com.mora.backend.repository.SpaceRepository;
import com.mora.backend.repository.StudySetRepository;
import com.mora.backend.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudySetAccessTest {
    @Mock SpaceRepository spaces;
    @Mock SpaceMemberRepository members;
    @Mock StudySetRepository studySets;
    @Mock UserService users;
    @InjectMocks StudySetServiceImpl service;

    private void signIn(long userId) {
        User owner = new User();
        owner.setId(5L);
        Space space = new Space();
        space.setUser(owner);
        User actor = new User();
        actor.setId(userId);
        when(users.getCurrentUser()).thenReturn(actor);
        when(spaces.findById(7L)).thenReturn(Optional.of(space));
    }

    @Test
    void ownerCanListWithoutMembershipRow() {
        signIn(5L);
        service.list(7L);
        verify(studySets).findBySpaceIdOrderByCreatedAtDesc(7L);
    }

    @Test
    void unrelatedUserCannotList() {
        signIn(6L);
        assertThrows(AppException.class, () -> service.list(7L));
        verifyNoInteractions(studySets);
    }
}
