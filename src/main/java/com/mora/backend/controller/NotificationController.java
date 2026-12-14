package com.mora.backend.controller;

import com.mora.backend.model.dto.response.ApiResponse;
import com.mora.backend.service.NotificationInbox;
import com.mora.backend.service.NotificationInbox.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController @RequiredArgsConstructor
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationInbox inbox;

    private static <T> ApiResponse<T> ok(T value) {
        return ApiResponse.<T>builder().result(value).build();
    }

    @GetMapping
    public ApiResponse<Page> list(@RequestParam(defaultValue = "ALL") Category category,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) String cursor) {
        return ok(inbox.list(category, unreadOnly, size, cursor));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> count() { return ok(inbox.unread()); }

    @PatchMapping("/{id}/read")
    public ApiResponse<Item> read(@PathVariable Long id) { return ok(inbox.update(id, Action.READ)); }

    @PatchMapping("/{id}/unread")
    public ApiResponse<Item> unread(@PathVariable Long id) { return ok(inbox.update(id, Action.UNREAD)); }

    @PatchMapping("/read-all")
    public ApiResponse<Void> readAll() { inbox.readAll(); return ok(null); }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) { inbox.update(id, Action.DELETED); return ok(null); }
}
