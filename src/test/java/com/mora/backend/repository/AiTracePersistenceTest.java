package com.mora.backend.repository;

import com.mora.backend.model.entity.AiTraceSetting;
import com.mora.backend.service.AiTraceStore;
import com.mora.backend.service.BillingService.AiAllowance;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Import(AiTraceStore.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class AiTracePersistenceTest {
    @Autowired AiTraceStore store;
    @Autowired AiTraceRunRepository runs;
    @Autowired AiTraceSettingRepository settings;

    @Test
    void savesOrderedEventsWithoutDuplicatesAndKeepsFailedRuns() {
        var id = UUID.randomUUID();
        var other = UUID.randomUUID();
        assertFalse(store.start(id, 901L, 91L, "Disabled"));
        settings.save(new AiTraceSetting(901L));
        assertTrue(store.start(id, 901L, 91L, "First question"));
        assertTrue(store.start(other, 901L, 92L, "Second question"));
        assertFalse(store.start(id, 901L, 92L, "Duplicate request"));
        store.prepareScope(id, AiAllowance.ADMIN_OWNER_EXEMPT);
        store.dispatch(id, List.of(60L), 10);
        var done = new AiTraceStore.Event(12, "embedding", "embedding:1", null, "failed", null,
                2000L, 40L, Map.of("errorType", "APITimeoutError", "apiKey", "private"));
        var start = new AiTraceStore.Event(11, "embedding", "embedding:1", null, "running", null,
                1960L, null, Map.of("query", "CPU"));
        var footer = new AiTraceStore.Event(399, "trace_footer", "trace_footer", null, "done", null, 2001L, null,
                Map.of("expectedLast", 12, "truncated", false));
        store.append(id, List.of(done, start, done, footer));
        store.finish(id, false, "dispatch", false);

        var failed = runs.findById(id).orElseThrow();
        assertEquals("failed", failed.getStatus());
        var events = store.readEvents(failed);
        assertEquals(Map.of("allowance", "ADMIN_OWNER_EXEMPT"), events.get(2).data());
        assertEquals(List.of(0, 1, 2, 3, 4, 5, 11, 12, 399, 400, 408),
                events.stream().map(AiTraceStore.Event::sequence).toList());
        assertEquals("missing", AiTraceStore.completeness(events));
        assertEquals(Map.of("errorType", "APITimeoutError"), events.get(7).data());
        store.append(id, List.of(new AiTraceStore.Event(10, "pipeline", "pipeline:1", null, "running", null,
                1900L, null, Map.of())));
        assertEquals("complete", AiTraceStore.completeness(store.readEvents(runs.findById(id).orElseThrow())));
        assertFalse(store.confirmReceipt(id, 901L, 91L, "history"));
        assertEquals("running", runs.findById(other).orElseThrow().getStatus());
        assertEquals(List.of(id), runs.recent(901L, 91L, AiTraceStore.cutoff(), PageRequest.of(0, 50))
                .stream().map(run -> run.getId()).toList());
    }

    @Test
    void recordsQuotaRejectionOnTheBillingStep() {
        var id = UUID.randomUUID();
        settings.save(new AiTraceSetting(904L));
        assertTrue(store.start(id, 904L, 91L, "Question"));
        store.finish(id, false, "billing", true);

        var failure = store.readEvents(runs.findById(id).orElseThrow()).get(2);
        assertEquals("billing", failure.stepId());
        assertEquals("failed", failure.state());
        assertEquals(Map.of("allowance", "QUOTA_EXCEEDED"), failure.data());
    }

    @Test
    void onlyOwnerCanConfirmCommittedReceiptAndTheFirstReceiptWins() {
        var id = UUID.randomUUID();
        settings.save(new AiTraceSetting(902L));
        assertTrue(store.start(id, 902L, 91L, "Question"));
        store.finish(id, true, "save", false);
        assertFalse(store.confirmReceipt(id, 902L, 92L, "history"));
        assertFalse(store.confirmReceipt(id, 999L, 91L, "history"));
        assertTrue(store.confirmReceipt(id, 902L, 91L, "websocket"));
        assertTrue(store.confirmReceipt(id, 902L, 91L, "history"));
        var events = store.readEvents(runs.findById(id).orElseThrow());
        assertEquals("unknown", AiTraceStore.completeness(events));
        assertEquals(List.of("websocket"), events.stream().filter(event -> event.stepId().equals("receipt"))
                .map(event -> event.data().get("status")).toList());
    }

    @Test
    void preservesReceiptRecordedWithAnOlderSequence() {
        var id = UUID.randomUUID();
        settings.save(new AiTraceSetting(903L));
        assertTrue(store.start(id, 903L, 91L, "Question"));
        store.finish(id, true, "save", false);
        store.milestone(id, 409, "receipt", "done", null, Map.of("status", "history"));
        assertTrue(store.confirmReceipt(id, 903L, 91L, "websocket"));
        var events = store.readEvents(runs.findById(id).orElseThrow());
        assertEquals(List.of(409), events.stream().filter(event -> event.stepId().equals("receipt"))
                .map(AiTraceStore.Event::sequence).toList());
    }
}
