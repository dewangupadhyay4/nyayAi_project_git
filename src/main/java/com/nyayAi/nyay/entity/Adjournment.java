package com.nyayAi.nyay.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "adjournments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Adjournment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private Case courtCase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_id")
    private User requestedBy;

    @Column(name = "reason", nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Column(name = "reason_document_path")
    private String reasonDocumentPath;

    @Column(name = "original_date")
    private LocalDate originalDate;

    @Column(name = "new_date")
    private LocalDate newDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private AdjournmentStatus status = AdjournmentStatus.PENDING;

    @Column(name = "judge_remarks", columnDefinition = "TEXT")
    private String judgeRemarks;

    @Column(name = "is_abuse_flagged")
    @Builder.Default
    private Boolean isAbuseFlagged = false;

    @Column(name = "abuse_reason")
    private String abuseReason;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum AdjournmentStatus {
        PENDING, APPROVED, REJECTED, AUTO_FLAGGED
    }
}