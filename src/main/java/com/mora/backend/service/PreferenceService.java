package com.mora.backend.service;

import com.mora.backend.model.entity.*;
import com.mora.backend.model.entity.UserPreferences.Theme;
import com.mora.backend.security.AccountSessions;
import jakarta.persistence.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class PreferenceService {
    private final EntityManager em;

    public record Groups(Boolean spaceInvitation, Boolean spaceMembers, Boolean documentReady,
                         Boolean documentFailed, Boolean studySets, Boolean aiQuota) {}
    public record Preferences(Theme theme, Groups notifications) {}

    private Preferences view(UserPreferences p) {
        return new Preferences(p.getTheme(), new Groups(p.isSpaceInvitation(), p.isSpaceMembers(),
            p.isDocumentReady(), p.isDocumentFailed(), p.isStudySets(), p.isAiQuota()));
    }

    public Preferences get(Long uid) {
        var p = em.find(UserPreferences.class, uid);
        return view(p == null ? new UserPreferences() : p);
    }

    @Transactional
    public Preferences save(Long uid, Preferences patch) {
        AccountSessions.requireOwner();
        var user = em.find(User.class, uid, LockModeType.PESSIMISTIC_WRITE);
        var p = em.find(UserPreferences.class, uid);
        if (p == null) {
            p = new UserPreferences();
            p.setUser(user);
            em.persist(p);
        }
        if (patch.theme() != null) p.setTheme(patch.theme());
        var n = patch.notifications();
        if (n != null) {
            if (n.spaceInvitation() != null) p.setSpaceInvitation(n.spaceInvitation());
            if (n.spaceMembers() != null) p.setSpaceMembers(n.spaceMembers());
            if (n.documentReady() != null) p.setDocumentReady(n.documentReady());
            if (n.documentFailed() != null) p.setDocumentFailed(n.documentFailed());
            if (n.studySets() != null) p.setStudySets(n.studySets());
            if (n.aiQuota() != null) p.setAiQuota(n.aiQuota());
        }
        return view(p);
    }
}
