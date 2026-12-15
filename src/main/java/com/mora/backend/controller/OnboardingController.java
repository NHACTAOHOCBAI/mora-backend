package com.mora.backend.controller;

import com.mora.backend.model.entity.*;
import com.mora.backend.model.dto.response.ApiResponse;
import com.mora.backend.service.*;
import com.mora.backend.exception.*;
import jakarta.persistence.*;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@RestController @RequestMapping("/api") @RequiredArgsConstructor @Transactional
public class OnboardingController {
    private final EntityManager em;
    private final UserService users;
    private final DocumentService documents;
    private final JdbcTemplate db;
    public record Progress(String status, boolean collapsed, int steps) {}
    public record Update(String action) {}
    public record Event(Long documentId, Long messageId, Integer page) {}
    private <T> ApiResponse<T> ok(T value) { return ApiResponse.<T>builder().result(value).build(); }

    private boolean exists(String sql, Object... args) {
        return Boolean.TRUE.equals(db.queryForObject("select exists (" + sql + ")", Boolean.class, args));
    }

    private User progress() {
        var u = users.getCurrentUser();
        em.refresh(u, LockModeType.PESSIMISTIC_WRITE);
        Long id = u.getId();
        boolean member = exists("select 1 from space_members where user_id=?",id);
        if (u.getOnboardingStatus()==null) u.setOnboardingStatus(member ? "HIDDEN" : "ACTIVE");
        int steps = Optional.ofNullable(u.getOnboardingSteps()).orElse(0);
        if (member) steps |= 1;
        if (exists("select 1 from document_user_states where user_id=? and last_opened_at is not null",id)) steps |= 2;
        if (exists("select 1 from chat_messages q join chat_messages a on a.space_id=q.space_id and a.request_id=q.request_id where q.user_id=? and q.message_type='AI_QUERY' and a.message_type='AI_RESPONSE'",id)) steps |= 4;
        u.setOnboardingSteps(steps);
        return u;
    }
    private Progress view(User u) {
        return new Progress(u.getOnboardingStatus(), Boolean.TRUE.equals(u.getOnboardingCollapsed()),u.getOnboardingSteps());
    }
    @GetMapping("/users/onboarding")
    public ApiResponse<Progress> get() { return ok(view(progress())); }

    @PatchMapping("/users/onboarding")
    public ApiResponse<Progress> update(@RequestBody Update update) {
        var u=progress();
        if(update.action()==null) throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        switch(update.action()) {
            case "skip" -> u.setOnboardingStatus("SKIPPED");
            case "hide" -> u.setOnboardingStatus("HIDDEN");
            case "open" -> { u.setOnboardingStatus("ACTIVE"); u.setOnboardingCollapsed(false); }
            case "collapse" -> u.setOnboardingCollapsed(true);
            case "expand" -> u.setOnboardingCollapsed(false);
            default -> throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        }
        return ok(view(u));
    }
    @PostMapping("/users/onboarding/events")
    public ApiResponse<Progress> event(@RequestBody Event e) throws java.io.IOException {
        var u=progress();
        if(e.documentId()==null) throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
        var doc=em.find(Document.class,e.documentId());
        if(doc==null || doc.getStatus()!=DocumentStatus.READY || !exists("select 1 from space_members where user_id=? and space_id=?",u.getId(),doc.getSpace().getId()))
            throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        int steps=u.getOnboardingSteps() | 3;
        if(e.messageId()!=null) {
            var msg=em.find(ChatMessage.class,e.messageId());
            if(msg==null || msg.getMessageType()!=MessageType.AI_RESPONSE || !msg.getSpace().getId().equals(doc.getSpace().getId()) || e.page()==null || e.page()<1)
                throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
            boolean found=false;
            for(var citation:new com.fasterxml.jackson.databind.ObjectMapper().readTree(msg.getCitations()))
                if(citation.path("documentId").asLong()==doc.getId() && citation.path("pageNumber").asInt()==e.page()) found=true;
            if(!found) throw new AppException(ErrorCode.INVALID_REQUEST_PARAMETER);
            steps |= 8;
        }
        u.setOnboardingSteps(steps);
        return ok(view(u));
    }

    @PostMapping("/spaces/{spaceId}/documents/sample")
    public ApiResponse<Long> sample(@PathVariable Long spaceId) throws java.io.IOException {
        var u=users.getCurrentUser();
        var space=em.find(Space.class,spaceId,LockModeType.PESSIMISTIC_WRITE);
        if(space==null || (u.getRole()!=Role.ROLE_ADMIN && !exists("select 1 from space_members where space_id=? and user_id=? and role in ('OWNER','EDITOR')",spaceId,u.getId())))
            throw new AppException(ErrorCode.SPACE_ACCESS_DENIED);
        var existing=em.createQuery("select d.id from Document d where d.space.id=:id and d.sampleVersion='v1'",Long.class)
            .setParameter("id",spaceId).getResultList();
        if(!existing.isEmpty()) return ok(existing.getFirst());
        try(var stream=new org.springframework.core.io.ClassPathResource("onboarding/study.pdf").getInputStream()) {
            var doc=documents.uploadDocument(spaceId,"Phương pháp học tập hiệu quả cùng Mora.pdf",stream.readAllBytes(),"application/pdf");
            doc.setSampleVersion("v1");
            return ok(doc.getId());
        }
    }
}
