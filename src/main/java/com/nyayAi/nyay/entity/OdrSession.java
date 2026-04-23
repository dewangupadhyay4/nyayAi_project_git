package com.nyayAi.nyay.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "odr_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OdrSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private Case courtCase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mediator_id")
    private User mediator;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_type")
    private SessionType sessionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private SessionStatus status = SessionStatus.INITIATED;

    @Column(name = "session_link")
    private String sessionLink;

    @Column(name = "session_notes", columnDefinition = "TEXT")
    private String sessionNotes;

    @Column(name = "settlement_terms", columnDefinition = "TEXT")
    private String settlementTerms;

    @Column(name = "settlement_document_path")
    private String settlementDocumentPath;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @Column(name = "next_session_at")
    private LocalDateTime nextSessionAt;

    @Column(name = "party_one_agreed")
    @Builder.Default
    private Boolean partyOneAgreed = false;

    @Column(name = "party_two_agreed")
    @Builder.Default
    private Boolean partyTwoAgreed = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum SessionType {
        CHAT, VIDEO, HYBRID
    }

    public enum SessionStatus {
        INITIATED, IN_PROGRESS, AWAITING_CONFIRMATION, SETTLED, FAILED, ESCALATED_TO_COURT
    }
}
