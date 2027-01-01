package com.mora.backend.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@org.hibernate.annotations.SQLRestriction("(space_id is null or space_id in (select visible.id from spaces visible where visible.trashed_at is null)) and (document_id is null or document_id in (select d.id from documents d where d.trashed_at is null))")
@Entity
@Table(name = "chat_messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private UUID requestId;

    @Column(name = "sender", nullable = false)
    private String sender; // "user" hoặc "assistant"

    @Column(name = "text", nullable = false, columnDefinition = "TEXT")
    private String text;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "space_id")
    private Space space;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id")
    private Document document;

    @Column(name = "citations", columnDefinition = "TEXT")
    private String citations; // JSON string chứa danh sách Citation

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", length = 30)
    @Builder.Default
    private MessageType messageType = MessageType.USER_MESSAGE;

    @Column(name = "selected_document_ids", columnDefinition = "TEXT")
    private String selectedDocumentIds; // JSON string [1, 2]

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
