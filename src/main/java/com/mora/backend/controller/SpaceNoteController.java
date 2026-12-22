package com.mora.backend.controller;

import com.mora.backend.model.dto.notes.SpaceNoteDtos.*;
import com.mora.backend.model.dto.response.ApiResponse;
import com.mora.backend.service.SpaceNoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/spaces/{spaceId}/notes")
@RequiredArgsConstructor
public class SpaceNoteController {
    private final SpaceNoteService service;

    @GetMapping
    public ApiResponse<Workspace> list(@PathVariable Long spaceId) {
        return ApiResponse.<Workspace>builder().result(service.list(spaceId)).build();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Note> create(@PathVariable Long spaceId) {
        return ApiResponse.<Note>builder().result(service.create(spaceId)).build();
    }

    @GetMapping("/{noteId}")
    public ApiResponse<Snapshot> read(@PathVariable Long spaceId, @PathVariable Long noteId,
                                      @RequestParam(defaultValue = "0") long after) {
        return ApiResponse.<Snapshot>builder().result(service.read(spaceId, noteId, after)).build();
    }

    @PatchMapping("/{noteId}")
    public ApiResponse<Note> rename(@PathVariable Long spaceId, @PathVariable Long noteId,
                                     @Valid @RequestBody TitleRequest body) {
        return ApiResponse.<Note>builder().result(service.rename(spaceId, noteId, body)).build();
    }

    @DeleteMapping("/{noteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long spaceId, @PathVariable Long noteId) {
        service.delete(spaceId, noteId);
    }

    @PostMapping("/{noteId}/updates")
    public ApiResponse<Acknowledgment> append(@PathVariable Long spaceId, @PathVariable Long noteId,
                                              @Valid @RequestBody UpdateRequest body) {
        return ApiResponse.<Acknowledgment>builder().result(service.append(spaceId, noteId, body)).build();
    }
}
