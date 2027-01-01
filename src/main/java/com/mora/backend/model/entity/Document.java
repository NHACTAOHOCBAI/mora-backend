package com.mora.backend.model.entity;

import jakarta.persistence.*;
import com.mora.backend.model.dto.response.DocumentOutline;
import com.mora.backend.model.dto.response.DocumentSummary;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@org.hibernate.annotations.SQLRestriction("trashed_at is null and space_id in (select visible.id from spaces visible where visible.trashed_at is null)")
@Entity
@Table(name = "documents")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Document {

    @Column(name = "trashed_at", insertable = false, updatable = false)
    private LocalDateTime trashedAt;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "storage_url", nullable = false, length = 2048)
    private String storageUrl;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "content_type")
    private String contentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private DocumentStatus status = DocumentStatus.UPLOADING;

    @Column(name = "failure_code", length = 80)
    private String failureCode;

    @Column(name = "failure_message", length = 500)
    private String failureMessage;

    @Column(name = "failed_at")
    private LocalDateTime failedAt;

    @Enumerated(EnumType.STRING)
    @Column(updatable = false)
    private DocumentOutline.Status outlineStatus;

    @Column(columnDefinition = "text", updatable = false)
    private String outlineJson;

    @Column(updatable = false)
    private LocalDateTime outlineRequestedAt;

    @Enumerated(EnumType.STRING)
    @Column(updatable = false)
    private DocumentSummary.Status summaryStatus;

    @Column(columnDefinition = "text", updatable = false)
    private String summaryJson;

    @Column(updatable = false)
    private LocalDateTime summaryRequestedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "space_id", nullable = false)
    private Space space;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by_id")
    private User uploadedBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
