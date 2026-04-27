package com.nyayAi.nyay.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "court_cases")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Case {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "case_number", unique = true)
    private String caseNumber;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "case_type")
    private CaseType caseType;

    @Enumerated(EnumType.STRING)
    @Column(name = "case_status")
    @Builder.Default
    private CaseStatus caseStatus = CaseStatus.TRIAGE;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority_level")
    @Builder.Default
    private PriorityLevel priorityLevel = PriorityLevel.NORMAL;

    @Column(name = "priority_score")
    private Integer priorityScore;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "petitioner_id")
    private User petitioner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "respondent_id")
    private User respondent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "petitioner_lawyer_id")
    private User petitionerLawyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "respondent_lawyer_id")
    private User respondentLawyer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_judge_id")
    private User assignedJudge;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mediator_id")
    private User mediator;

    @Column(name = "court_name")
    private String courtName;

    @Column(name = "court_location")
    private String courtLocation;

    @Column(name = "filing_date")
    private LocalDate filingDate;

    @Column(name = "next_hearing_date")
    private LocalDate nextHearingDate;

    @Column(name = "estimated_resolution_days")
    private Integer estimatedResolutionDays;

    @Column(name = "adjournment_count")
    @Builder.Default
    private Integer adjournmentCount = 0;

    @Column(name = "max_adjournments")
    @Builder.Default
    private Integer maxAdjournments = 3;

    @Column(name = "is_urgent")
    @Builder.Default
    private Boolean isUrgent = false;

    @Column(name = "ai_recommendation")
    private String aiRecommendation;

    @Column(name = "ai_confidence_score")
    private Double aiConfidenceScore;

    @Column(name = "odr_eligible")
    @Builder.Default
    private Boolean odrEligible = false;

    @OneToMany(mappedBy = "courtCase", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Document> documents = new ArrayList<>();

    @OneToMany(mappedBy = "courtCase", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Adjournment> adjournments = new ArrayList<>();

    @OneToMany(mappedBy = "courtCase", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<HearingSchedule> hearingSchedules = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum CaseType {
        LANDLORD_TENANT, SALARY_DISPUTE, PROPERTY_DISPUTE, FAMILY_MATTER,
        CONSUMER_COMPLAINT, MOTOR_ACCIDENT, CRIMINAL, CIVIL_DEBT,
        CONTRACT_DISPUTE, LABOUR_DISPUTE, CHEQUE_BOUNCE, DIVORCE,
        MAINTENANCE, INTELLECTUAL_PROPERTY, OTHER
    }

    public enum CaseStatus {
        TRIAGE, ODR_IN_PROGRESS, ODR_SETTLED, LEGAL_NOTICE_SENT,
        FILED, PENDING_HEARING, HEARING_SCHEDULED, ADJOURNED,
        JUDGMENT_RESERVED, DISPOSED, APPEALED, CLOSED, REJECTED
    }

    public enum PriorityLevel {
        CRITICAL, HIGH, NORMAL, LOW
    }
}
