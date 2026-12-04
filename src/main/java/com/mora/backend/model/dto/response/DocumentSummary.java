package com.mora.backend.model.dto.response;

import java.util.List;

public record DocumentSummary(Status status, String overview, List<KeyPoint> keyPoints) {
    public enum Status { PENDING, READY, UNAVAILABLE, FAILED }

    public record KeyPoint(String text, List<Integer> pageNumbers) {}

    public record Content(String overview, List<KeyPoint> keyPoints) {}
}
