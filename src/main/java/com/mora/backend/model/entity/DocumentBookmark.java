package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.Instant;

@Entity
@Table(name = "document_bookmarks",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "document_id", "page_number"}))
@Getter @Setter @NoArgsConstructor
public class DocumentBookmark {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id") @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id") @OnDelete(action = OnDeleteAction.CASCADE)
    private Document document;
    @Column(name = "page_number", nullable = false)
    private int pageNumber;
    @Column(length = 200, nullable = false)
    private String label;
    @CreationTimestamp private Instant createdAt;
    @UpdateTimestamp private Instant updatedAt;
}
