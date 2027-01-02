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
    public ApiResponse<Note> open(@PathVariable Long spaceId, @Valid @RequestBody SourceRequest source) {
        return ApiResponse.<Note>builder().result(service.open(spaceId, source)).build();
    }

    @GetMapping("/{noteId}")
    public ApiResponse<Snapshot> read(@PathVariable Long spaceId, @PathVariable Long noteId,
                                      @RequestParam(defaultValue = "0") long after) {
        return ApiResponse.<Snapshot>builder().result(service.read(spaceId, noteId, after)).build();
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
