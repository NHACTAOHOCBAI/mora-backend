package com.mora.backend.controller;

import com.mora.backend.model.entity.DocumentStatus;
import com.mora.backend.repository.DocumentPageRepository;
import com.mora.backend.repository.DocumentRepository;
import com.mora.backend.repository.UserRepository;
import com.mora.backend.repository.SpaceRepository;
import com.mora.backend.repository.SpaceMemberRepository;
import com.mora.backend.model.entity.Role;
import com.mora.backend.service.BillingService;
import com.mora.backend.service.ChatPageAccessToken;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/** Internal-only source endpoint. It re-checks scope and READY state on every fetch. */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/internal/chat-pages")
public class InternalChatPageController {
    private final ChatPageAccessToken tokens;
    private final DocumentRepository documents;
    private final DocumentPageRepository pages;
    private final UserRepository users;
    private final SpaceRepository spaces;
    private final SpaceMemberRepository members;
    private final BillingService billing;
    @Value("${ai-settings.internal-key}") private String internalKey;

    @PostMapping
    @Transactional
    public ResponseEntity<?> getPages(@RequestHeader(value = "X-AI-Service-Key", required = false) String supplied,
                                      @RequestBody PageRequest request) {
        if (!validKey(supplied)) return ResponseEntity.status(401).build();
        try {
            Claims claims = tokens.verify(request.token());
            if (request.requestId() == null || !request.requestId().equals(claims.get("requestId", String.class)))
                return ResponseEntity.status(403).build();
            Object scoped = claims.get("documentIds");
            Set<Long> allowed = new HashSet<>();
            if (scoped instanceof Collection<?> c) for (Object id : c) allowed.add(Long.valueOf(String.valueOf(id)));
            if (request.documentIds() == null || request.documentIds().isEmpty() || !allowed.containsAll(request.documentIds()))
                return ResponseEntity.status(403).build();
            Long spaceId = claims.get("spaceId", Long.class);
            var user = users.findById(Long.valueOf(claims.getSubject())).orElse(null);
            var space = spaces.findById(spaceId).orElse(null);
            if (user == null || !user.isActive() || space == null ||
                    (user.getRole() != Role.ROLE_ADMIN &&
                     (space.getUser() == null || !user.getId().equals(space.getUser().getId())) &&
                     members.findBySpaceIdAndUserId(spaceId, user.getId()).isEmpty()))
                return ResponseEntity.status(403).build();
            billing.requireCanUseAi(space, user);
            if (request.firstPage() == null ? request.lastPage() != null :
                    request.firstPage() < 1 || (request.lastPage() != null && request.lastPage() < request.firstPage()))
                return ResponseEntity.badRequest().build();
            List<Page> result = new ArrayList<>();
            for (Long id : request.documentIds()) {
                var document = documents.findById(id).orElse(null);
                if (document == null || document.getStatus() != DocumentStatus.READY ||
                        !document.getSpace().getId().equals(spaceId)) return ResponseEntity.status(403).build();
                pages.findByDocumentIdOrderByPageNumberAsc(id).stream()
                        .filter(page -> request.firstPage() == null || (page.getPageNumber() >= request.firstPage()
                                && page.getPageNumber() <= (request.lastPage() == null ? request.firstPage() : request.lastPage())))
                        .forEach(page -> result.add(new Page(id, document.getName(), page.getPageNumber(), page.getText())));
            }
            return ResponseEntity.ok(Map.of("pages", result));
        } catch (Exception ignored) { return ResponseEntity.status(401).build(); }
    }
    private boolean validKey(String supplied) { return internalKey != null && !internalKey.isBlank() && supplied != null &&
            MessageDigest.isEqual(internalKey.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8)); }
    public record PageRequest(String token, List<Long> documentIds, String requestId, Integer firstPage, Integer lastPage) {}
    public record Page(Long documentId, String documentName, Integer pageNumber, String text) {}
}
