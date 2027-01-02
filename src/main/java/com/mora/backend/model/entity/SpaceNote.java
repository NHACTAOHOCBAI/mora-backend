package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@org.hibernate.annotations.SQLRestriction("space_id in (select visible.id from spaces visible where visible.trashed_at is null)")
@Entity
@Table(name = "space_notes", indexes = {
        @Index(columnList = "space_id, updated_at"),
        @Index(name = "uq_note_message", columnList = "space_id, message_id", unique = true),
        @Index(name = "uq_note_page", columnList = "space_id, document_id, page_number", unique = true)
})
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

    @Column(name = "message_id")
    private Long messageId;
    @Column(name = "document_id")
    private Long documentId;
    @Column(name = "page_number")
    private Integer pageNumber;

    @Column(nullable = false)
    private Instant updatedAt;
}
