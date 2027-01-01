package com.mora.backend.service.impl;

import com.mora.backend.service.NotificationDelivery;
import com.mora.backend.model.entity.Role;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mora.backend.model.entity.AiUsageEvent;
import com.mora.backend.repository.AiUsageEventRepository;
import com.mora.backend.repository.SpaceRepository;
import com.mora.backend.service.AiUsageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service @RequiredArgsConstructor
public class AiUsageServiceImpl implements AiUsageService {
    private final NotificationDelivery notifications;
    private final AiUsageEventRepository events;
    private final SpaceRepository spaces;
    @Override @Transactional
    public void record(List<UsageItem> items, Long spaceId, Long documentId) {
        if (items == null || items.isEmpty()) return;
        var auth = SecurityContextHolder.getContext().getAuthentication();
        boolean admin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> Role.ROLE_ADMIN.name().equals(a.getAuthority()));
        // A null billing account preserves the event for aggregate cost reporting.
        Long ownerId = spaceId == null || admin ? null : spaces.findById(spaceId)
                .map(space -> space.getUser())
                .filter(owner -> owner.getRole() != Role.ROLE_ADMIN)
                .map(owner -> owner.getId()).orElse(null);
        events.saveAll(items.stream().filter(item -> item != null && item.totalTokens() >= 0)
                .map(item -> AiUsageEvent.builder().operation(safe(item.operation(), "unknown")).model(safe(item.model(), "unknown"))
                        .inputTokens(Math.max(0, item.inputTokens())).outputTokens(Math.max(0, item.outputTokens()))
                        .cachedInputTokens(Math.max(0, item.cachedInputTokens())).totalTokens(Math.max(0, item.totalTokens()))
                        .estimatedCostVnd(item.estimatedCostVnd() == null ? java.math.BigDecimal.ZERO : item.estimatedCostVnd())
                        .pricingVersion(item.pricingVersion()).spaceId(spaceId).documentId(documentId)
                        .userId(ownerId).build()).toList());
        long added = items.stream().filter(java.util.Objects::nonNull)
                .mapToLong(item -> Math.max(0, item.totalTokens())).sum();
        if (ownerId != null) notifications.quota(ownerId, added);
    }
    private String safe(String value, String fallback) { return value == null || value.isBlank() ? fallback : value.substring(0, Math.min(value.length(), 128)); }
}
