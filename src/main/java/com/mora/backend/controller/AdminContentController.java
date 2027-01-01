package com.mora.backend.controller;

import com.mora.backend.model.dto.response.ApiResponse;
import com.mora.backend.service.AdminContentService;
import com.mora.backend.service.AdminContentService.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/content/{kind}")
@RequiredArgsConstructor
public class AdminContentController {
    private final AdminContentService content;

    @GetMapping("/trash")
    public ApiResponse<List<TrashItem>> trash(@PathVariable Kind kind) {
        return ApiResponse.<List<TrashItem>>builder().result(content.trash(kind)).build();
    }

    @PostMapping("/{id}/trash")
    public void moveToTrash(@PathVariable Kind kind, @PathVariable long id, @RequestBody Request request) {
        content.moveToTrash(kind, id, request);
    }

    @PostMapping("/{id}/restore")
    public void restore(@PathVariable Kind kind, @PathVariable long id) {
        content.restore(kind, id);
    }
}
