package com.mora.backend.model.dto.response;

import java.util.List;

public record DocumentOutline(Status status, Source source, List<Item> items) {
    public enum Status { PENDING, READY, UNAVAILABLE, FAILED }
    public enum Source { BOOKMARK, HEADING, AI }
    public record Item(String title, int pageNumber, int level) {}
}
