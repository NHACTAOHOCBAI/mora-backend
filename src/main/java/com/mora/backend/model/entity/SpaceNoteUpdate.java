package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.UUID;

@Entity
@Table(name = "space_note_updates", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"note_id", "revision"}),
        @UniqueConstraint(columnNames = {"note_id", "update_id"})
})
@Getter @Builder @NoArgsConstructor @AllArgsConstructor
public class SpaceNoteUpdate {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "note_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private SpaceNote note;

    @Column(nullable = false)
    private long revision;

    @Column(nullable = false)
    private UUID updateId;

    @Column(nullable = false)
    private byte[] payload;
}
