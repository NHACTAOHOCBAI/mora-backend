package com.mora.backend.controller;

import com.mora.backend.exception.*;
import com.mora.backend.model.dto.response.*;
import com.mora.backend.security.AccountSessions;
import com.mora.backend.service.*;
import com.mora.backend.service.PreferenceService.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class AccountSettingsController {
    private final UserService users;
    private final AccountSessions sessions;
    private final PasswordEncoder passwords;
    private final PreferenceService preferences;
    private final EmailVerification verification;

    private Long uid() { return users.getCurrentUser().getId(); }
    private static <T> ApiResponse<T> ok(T data) { return ApiResponse.<T>builder().result(data).build(); }

    @DeleteMapping("/users/profile/avatar")
    public ApiResponse<UserResponse> removeAvatar() { return ok(users.updateAvatar(null)); }

    @GetMapping("/users/preferences")
    public ApiResponse<Preferences> preferences() { return ok(preferences.get(uid())); }

    @PatchMapping("/users/preferences")
    public ApiResponse<Preferences> save(@RequestBody Preferences patch) { return ok(preferences.save(uid(), patch)); }

    @PostMapping("/users/preferences/reset-notifications")
    public ApiResponse<Preferences> reset() {
        return ok(preferences.save(uid(), new Preferences(null, new Groups(true,true,true,true,true,true))));
    }

    @GetMapping("/users/sessions")
    public ApiResponse<List<AccountSessions.Device>> devices() { return ok(sessions.list(uid())); }

    @DeleteMapping("/users/sessions/{id}")
    public ApiResponse<Void> revoke(@PathVariable UUID id) {
        sessions.revoke(uid(), id);
        return ok(null);
    }

    public record Confirmation(String password) {}
    @PostMapping("/users/sessions/revoke-all") @Transactional
    public ApiResponse<Void> revokeAll(@RequestBody Confirmation body) {
        AccountSessions.requireOwner();
        var user = users.getCurrentUser();
        if (user.getGoogleSubject() != null) throw new AppException(ErrorCode.GOOGLE_ACCOUNT_REQUIRED);
        if (body.password() == null || !passwords.matches(body.password(), user.getPassword()))
            throw new AppException(ErrorCode.OLD_PASSWORD_INCORRECT);
        sessions.revokeAll(user.getId());
        return ok(null);
    }

    @PostMapping("/auth/logout")
    public ApiResponse<Void> logout() {
        sessions.revoke(uid(), null);
        return ok(null);
    }

    @PostMapping("/users/email-verification/send")
    public ApiResponse<Void> send() {
        AccountSessions.requireOwner();
        verification.send(uid());
        return ok(null);
    }

    public record Link(String token) {}
    @PostMapping("/auth/verify-email")
    public ApiResponse<Void> verify(@RequestBody Link link) {
        verification.verify(link.token());
        return ok(null);
    }
}
