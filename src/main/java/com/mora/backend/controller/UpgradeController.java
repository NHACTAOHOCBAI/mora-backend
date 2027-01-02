package com.mora.backend.controller;

import com.mora.backend.model.dto.request.PlanChangeRequest;
import com.mora.backend.model.dto.response.*;
import com.mora.backend.model.entity.*;
import com.mora.backend.service.UpgradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.Map;

@RestController @RequiredArgsConstructor @RequestMapping("/api")
public class UpgradeController {
    private final UpgradeService service;
    private static final String OWN = "/billing/upgrade-requests";
    private static final String ADMIN = "/admin/plan-requests";
    private <T> ApiResponse<T> ok(T data) { return ApiResponse.<T>builder().result(data).build(); }

    @PostMapping(OWN)
    public ApiResponse<UpgradeView> submit(@Valid @RequestBody PlanChangeRequest body) {
        return ok(service.submit(body.plan()));
    }
    @GetMapping(OWN)
    public ApiResponse<UpgradeService.Results> mine(@RequestParam(defaultValue="0") int page) {
        return ok(service.list(false, null, null, "", page, 10));
    }
    @DeleteMapping(OWN+"/{id}")
    public ApiResponse<UpgradeView> cancel(@PathVariable Long id) { return ok(service.cancel(id)); }

    @GetMapping(ADMIN)
    public ApiResponse<UpgradeService.Results> list(@RequestParam(required=false) PlanUpgrade.Status status,
            @RequestParam(required=false) PlanTier plan, @RequestParam(defaultValue="") String q,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int limit) {
        return ok(service.list(true, status, plan, q, page, limit));
    }
    @GetMapping(ADMIN+"/stats")
    public ApiResponse<Map<PlanUpgrade.Status, Long>> stats() { return ok(service.stats()); }
    @GetMapping(ADMIN+"/{id}")
    public ApiResponse<UpgradeView> detail(@PathVariable Long id) { return ok(service.detail(id)); }
    @PostMapping(ADMIN+"/{id}/approve")
    public ApiResponse<UpgradeView> approve(@PathVariable Long id) { return ok(service.review(id, true, null)); }
    public record Rejection(String reason) {}
    @PostMapping(ADMIN+"/{id}/reject")
    public ApiResponse<UpgradeView> reject(@PathVariable Long id, @RequestBody Rejection body) {
        return ok(service.review(id, false, body.reason()));
    }
}
