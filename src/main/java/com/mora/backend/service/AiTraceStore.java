package com.mora.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mora.backend.model.entity.AiTraceRun;
import com.mora.backend.repository.AiTraceRunRepository;
import com.mora.backend.repository.AiTraceSettingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiTraceStore {
    public static final int MAX_EVENTS = 400;
    private static final String RUNNING = "running";
    private final AiTraceRunRepository runs;
    private final AiTraceSettingRepository settings;
    private final ObjectMapper mapper = new ObjectMapper();

    public record Event(int sequence, String stepId, String instanceId, String parentId, String state,
                        String target, long at, Long durationMs, Map<String, Object> data,
                        String targetInstanceId, Integer round, Integer taskIndex, Integer attempt) {
        public Event(int sequence, String stepId, String instanceId, String parentId, String state,
                     String target, long at, Long durationMs, Map<String, Object> data) {
            this(sequence, stepId, instanceId, parentId, state, target, at, durationMs, data, target, null, null, null);
        }
    }

    public static String completeness(List<Event> events) {
        var footer = events.stream().filter(event -> event.sequence() == 399 && "trace_footer".equals(event.stepId()))
                .findFirst().orElse(null);
        if (footer == null || !(footer.data().get("expectedLast") instanceof Number last)) return "unknown";
        if (Boolean.TRUE.equals(footer.data().get("truncated"))) return "truncated";
        var sequences = new HashSet<Integer>();
        events.forEach(event -> sequences.add(event.sequence()));
        for (int index = 10; index <= Math.min(last.intValue(), 398); index++) {
            if (!sequences.contains(index)) return "missing";
        }
        return "complete";
    }

    public static Instant cutoff() {
        return Instant.now().minus(7, ChronoUnit.DAYS);
    }

    public static String status(String status, Instant startedAt) {
        if (RUNNING.equals(status) && startedAt.isBefore(Instant.now().minus(15, ChronoUnit.MINUTES))) {
            return "interrupted";
        }
        return status;
    }

    public boolean enabled(Long spaceId) {
        return settings.existsById(spaceId);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean start(UUID id, Long spaceId, Long userId, String question) {
        if (!settings.existsById(spaceId) || runs.existsById(id)) return false;
        Instant now = Instant.now();
        var run = new AiTraceRun();
        run.setId(id);
        run.setSpaceId(spaceId);
        run.setUserId(userId);
        run.setQuestion(safeText(question, 1000));
        run.setStartedAt(now);
        run.setStatus(RUNNING);
        run.setEventsJson(serialize(List.of(
                new Event(0, "receive", "receive", null, "done", "billing", now.toEpochMilli(), null,
                        Map.of("question", run.getQuestion())),
                new Event(1, "billing", "billing", null, "running", null, now.toEpochMilli(), null,
                        Map.of("spaceId", spaceId))
        )));
        runs.save(run);
        return true;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void prepareScope(UUID id, BillingService.AiAllowance allowance) {
        milestone(id, 2, "billing", "done", "scope", allowance == null ? Map.of() : Map.of("allowance", allowance.name()));
        milestone(id, 3, "scope", "running", null, Map.of());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void dispatch(UUID id, List<Long> documentIds, int pageCount) {
        runs.lockById(id).ifPresent(run -> {
            long now = Instant.now().toEpochMilli();
            var events = new ArrayList<>(readEvents(run));
            events.add(new Event(4, "scope", "scope", null, "done", "dispatch", now,
                    elapsed(events, "scope", now),
                    Map.of("documentIds", documentIds.stream().limit(40).toList(), "count", pageCount)));
            events.add(new Event(5, "dispatch", "dispatch", null, "running", null, now, null, Map.of()));
            run.setEventsJson(serialize(events));
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void append(UUID id, List<Event> incoming) {
        if (incoming == null || incoming.isEmpty() || incoming.size() > MAX_EVENTS) return;
        runs.lockById(id).ifPresent(run -> {
            if (run.getStartedAt().isBefore(cutoff())) return;
            Map<Integer, Event> events = new TreeMap<>();
            readEvents(run).forEach(event -> events.put(event.sequence(), event));
            for (Event event : incoming) {
                if (event != null && event.sequence() >= 10 && event.sequence() < MAX_EVENTS
                        && validId(event.stepId()) && validId(event.instanceId())
                        && (event.parentId() == null || validId(event.parentId()))
                        && (event.target() == null || validId(event.target()))
                        && (event.targetInstanceId() == null || validId(event.targetInstanceId()))
                        && event.state() != null
                        && Set.of("running", "done", "skipped", "recovered", "failed", "branch").contains(event.state())) {
                    events.putIfAbsent(event.sequence(), new Event(event.sequence(), event.stepId(),
                            event.instanceId(), event.parentId(), event.state(), event.target(), event.at(),
                            event.durationMs(), sanitize(event.data()), event.targetInstanceId(), event.round(),
                            event.taskIndex(), event.attempt()));
                }
            }
            run.setEventsJson(serialize(events.values()));
        });
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void milestone(UUID id, int sequence, String step, String state, String target, Map<String, Object> data) {
        runs.lockById(id).ifPresent(run -> addMilestone(run, sequence, step, state, target, data));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean confirmReceipt(UUID id, Long spaceId, Long userId, String via) {
        return runs.lockById(id).filter(run -> spaceId.equals(run.getSpaceId()) && userId.equals(run.getUserId())
                && !run.getStartedAt().isBefore(cutoff()) && ("completed".equals(run.getStatus())
                || readEvents(run).stream().anyMatch(event -> event.sequence() == 406
                        && "save".equals(event.stepId()) && "done".equals(event.state()))))
                .map(run -> {
                    if (readEvents(run).stream().anyMatch(event -> "receipt".equals(event.stepId())
                            && "done".equals(event.state()))) return true;
                    addMilestone(run, 409, "result", "branch", "receipt", Map.of());
                    addMilestone(run, 410, "receipt", "done", null, Map.of("status", via));
                    return true;
                }).orElse(false);
    }

    private void addMilestone(AiTraceRun run, int sequence, String step, String state,
                              String target, Map<String, Object> data) {
        var events = new ArrayList<>(readEvents(run));
        if (events.stream().anyMatch(event -> event.sequence() == sequence)) return;
        long now = Instant.now().toEpochMilli();
        events.add(new Event(sequence, step, step, null, state, target, now,
                RUNNING.equals(state) ? null : elapsed(events, step, now), sanitize(data)));
        events.sort(Comparator.comparingInt(Event::sequence));
        run.setEventsJson(serialize(events));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void finish(UUID id, boolean committed, String phase, boolean quotaExceeded) {
        runs.lockById(id).ifPresent(run -> {
            Instant now = Instant.now();
            var events = new ArrayList<>(readEvents(run));
            boolean returned = "save".equals(phase) || committed;
            if (events.stream().noneMatch(event -> event.sequence() == 400)) {
                String step = Set.of("billing", "scope").contains(phase) ? phase : "dispatch";
                events.add(new Event(400, step, step, null, returned ? "done" : "failed",
                        returned ? null : "result", now.toEpochMilli(),
                        elapsed(events, step, now.toEpochMilli()),
                        quotaExceeded ? Map.of("allowance", "QUOTA_EXCEEDED") : Map.of()));
            }
            if (returned) {
                if (events.stream().noneMatch(event -> event.sequence() == 406)) {
                    events.add(new Event(406, "save", "save", null, committed ? "done" : "failed",
                            committed ? "publish" : "result", now.toEpochMilli(),
                            elapsed(events, "save", now.toEpochMilli()), Map.of()));
                }
            }
            events.add(new Event(408, "result", "result", null, committed ? "done" : "failed", null,
                    now.toEpochMilli(), null, Map.of("status", committed ? "committed" : "chat_failed")));
            run.setStatus(committed ? "completed" : "failed");
            run.setFinishedAt(now);
            events.sort(Comparator.comparingInt(Event::sequence));
            run.setEventsJson(serialize(events));
        });
    }

    public List<Event> readEvents(AiTraceRun run) {
        try {
            return mapper.readValue(run.getEventsJson(), new TypeReference<List<Event>>() {});
        } catch (Exception error) {
            throw new IllegalStateException("Invalid stored AI trace", error);
        }
    }

    @Scheduled(fixedDelay = 86_400_000)
    @Transactional
    public void purge() {
        runs.purge(cutoff());
    }

    private String serialize(Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (Exception error) {
            throw new IllegalStateException("Could not serialize AI trace", error);
        }
    }

    private static boolean validId(String value) {
        return value != null && value.matches("[a-zA-Z0-9_:-]{1,80}");
    }

    private static Long elapsed(List<Event> events, String step, long now) {
        return events.stream().filter(event -> step.equals(event.stepId()) && RUNNING.equals(event.state()))
                .findFirst().map(event -> Math.max(0, now - event.at())).orElse(null);
    }

    private static Map<String, Object> sanitize(Map<String, Object> input) {
        if (input == null) return Map.of();
        var result = new LinkedHashMap<String, Object>();
        for (String key : List.of("question", "query", "answer", "reason", "intent", "mode", "model", "errorType",
                "operation", "httpStatus", "count", "round", "group", "score", "faithful", "pageNumber",
                "documentId", "documentName", "status", "firstPage", "lastPage", "attempt", "action", "notice",
                "section", "groupsRemaining", "citationCount", "answerFound", "expectedLast", "truncated", "spaceId",
                "allowance")) {
            var value = input.get(key);
            if (value instanceof String text) result.put(key, safeText(text, 1000));
            else if (value instanceof Number || value instanceof Boolean) result.put(key, value);
        }
        if (input.get("documentIds") instanceof List<?> ids) {
            result.put("documentIds", ids.stream().filter(Number.class::isInstance).limit(40).toList());
        }
        if (input.get("queries") instanceof List<?> queries) {
            result.put("queries", queries.stream().filter(String.class::isInstance).map(String.class::cast)
                    .limit(4).map(query -> safeText(query, 1000)).toList());
        }
        if (input.get("sources") instanceof List<?> items) {
            result.put("sources", items.stream().filter(Map.class::isInstance).limit(5).map(item -> {
                Map<?, ?> source = (Map<?, ?>) item;
                var safe = new LinkedHashMap<String, Object>();
                for (String key : List.of("documentId", "documentName", "pageNumber", "text")) {
                    var value = source.get(key);
                    if (value instanceof String text) safe.put(key, safeText(text, 300));
                    else if (value instanceof Number) safe.put(key, value);
                }
                return safe;
            }).toList());
        }
        return result;
    }

    private static String safeText(String text, int limit) {
        if (text == null) return "";
        String redacted = text.replaceAll("(?i)\\b(?:sk-[\\w-]{12,}|bearer\\s+[\\w.~-]{12,})", "[đã ẩn]");
        return redacted.substring(0, Math.min(redacted.length(), limit));
    }
}
