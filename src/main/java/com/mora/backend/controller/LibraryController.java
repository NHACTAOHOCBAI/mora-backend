package com.mora.backend.controller;

import com.mora.backend.model.dto.response.*;
import com.mora.backend.service.LibraryService;
import com.mora.backend.service.LibraryService.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/library") @RequiredArgsConstructor
public class LibraryController {
    private final LibraryService library;

    public record Favorite(@NotNull Boolean favorite) {}
    public record Progress(@Positive int page, @Positive int pageCount) {}
    public record Mark(@Positive int pageNumber, @Size(max = 200) String label) {}
    public record Rename(@Size(max = 200) String label) {}

    private static <T> ApiResponse<T> ok(T value) {
        return ApiResponse.<T>builder().result(value).build();
    }

    @GetMapping("/spaces")
    public ApiResponse<List<SpaceOption>> spaces() { return ok(library.spaces()); }

    @GetMapping("/documents")
    public ApiResponse<PageResponse<Item>> documents(@RequestParam(required = false) String q,
            @RequestParam(required = false) Long spaceId, @RequestParam(defaultValue = "ALL") Status status,
            @RequestParam(defaultValue = "ALL") Tab tab, @RequestParam(defaultValue = "NEWEST") Sort sort,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "12") int size) {
        return ok(library.documents(new Filter(q, spaceId, status, page, size), tab, sort, false));
    }

    @GetMapping("/recent")
    public ApiResponse<List<Item>> recent() {
        return ok(library.documents(new Filter(null, null, Status.READY, 0, 3), Tab.ALL, Sort.RECENTLY_OPENED, true).getData());
    }

    @GetMapping("/documents/{id}/state")
    public ApiResponse<State> state(@PathVariable Long id) { return ok(library.state(id)); }

    @PutMapping("/documents/{id}/favorite")
    public ApiResponse<State> favorite(@PathVariable Long id, @Valid @RequestBody Favorite body) {
        return ok(library.favorite(id, body.favorite()));
    }

    @PutMapping("/documents/{id}/progress")
    public ApiResponse<State> progress(@PathVariable Long id, @Valid @RequestBody Progress body) {
        return ok(library.progress(id, body.page(), body.pageCount()));
    }

    @GetMapping("/bookmarks")
    public ApiResponse<PageResponse<Bookmark>> bookmarks(@RequestParam(required = false) String q,
            @RequestParam(required = false) Long spaceId, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ok(library.bookmarks(new Filter(q, spaceId, Status.ALL, page, size)));
    }

    @GetMapping("/documents/{id}/bookmarks")
    public ApiResponse<List<Bookmark>> marks(@PathVariable Long id) { return ok(library.documentBookmarks(id)); }

    @PostMapping("/documents/{id}/bookmarks")
    public ApiResponse<Void> bookmark(@PathVariable Long id, @Valid @RequestBody Mark body) {
        library.bookmark(id, body.pageNumber(), body.label());
        return ok(null);
    }

    @PatchMapping("/bookmarks/{id}")
    public ApiResponse<Void> rename(@PathVariable Long id, @Valid @RequestBody Rename body) {
        library.rename(id, body.label());
        return ok(null);
    }

    @DeleteMapping("/bookmarks/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        library.delete(id);
        return ok(null);
    }
}
