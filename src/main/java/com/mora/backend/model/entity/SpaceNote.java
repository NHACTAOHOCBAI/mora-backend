package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@org.hibernate.annotations.SQLRestriction("space_id in (select visible.id from spaces visible where visible.trashed_at is null)")
@Entity
@Table(name = "space_notes", indexes = @Index(columnList = "space_id, updated_at"))
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SpaceNote {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "space_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Space space;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User createdBy;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false)
    private long revision;

    @Column(nullable = false)
    private Instant updatedAt;
}
