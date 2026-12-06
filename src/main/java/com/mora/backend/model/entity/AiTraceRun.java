package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Entity
@Getter @Setter @NoArgsConstructor
@Table(indexes = {
        @Index(columnList = "space_id, started_at"),
        @Index(columnList = "started_at")
})
public class AiTraceRun {
    @Id
    private UUID id;
    @Column(name = "space_id")
    private Long spaceId;
    private Long userId;
    private String status;
    @Column(name = "started_at")
    private Instant startedAt;
    private Instant finishedAt;
    @Column(length = 1000)
    private String question;
    @Column(columnDefinition = "text")
    private String eventsJson = "[]";
}
