package com.nyayAi.nyay.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "triage_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TriageRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "issue_description", nullable = false, columnDefinition = "TEXT")
    private String issueDescription;

    @Column(name = "issue_category")
    private String issueCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "classified_case_type")
    private Case.CaseType classifiedCaseType;

    @Enumerated(EnumType.STRING)
    @Column(name = "recommendation")
    private TriageRecommendation recommendation;

    @Column(name = "recommendation_reason", columnDefinition = "TEXT")
    private String recommendationReason;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    @Column(name = "estimated_resolution_days")
    private Integer estimatedResolutionDays;

    @Column(name = "documents_needed", columnDefinition = "TEXT")
    private String documentsNeeded;

    @Column(name = "next_steps", columnDefinition = "TEXT")
    private String nextSteps;

    @Column(name = "converted_to_case")
    @Builder.Default
    private Boolean convertedToCase = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resulting_case_id")
    private Case resultingCase;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum TriageRecommendation {
        SELF_RESOLUTION, MEDIATION, LEGAL_NOTICE, ODR, COURT_FILING, EMERGENCY_COURT
    }
}
