package com.nyayAi.nyay.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "hearing_schedules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HearingSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", nullable = false)
    private Case courtCase;

    @Column(name = "hearing_date", nullable = false)
    private LocalDate hearingDate;

    @Column(name = "hearing_time")
    private LocalTime hearingTime;

    @Column(name = "court_room")
    private String courtRoom;

    @Enumerated(EnumType.STRING)
    @Column(name = "hearing_type")
    private HearingType hearingType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private HearingStatus status = HearingStatus.SCHEDULED;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "outcome", columnDefinition = "TEXT")
    private String outcome;

    @Column(name = "reminder_sent")
    @Builder.Default
    private Boolean reminderSent = false;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum HearingType {
        FIRST_HEARING, EVIDENCE, ARGUMENTS, JUDGMENT, MEDIATION, SETTLEMENT
    }

    public enum HearingStatus {
        SCHEDULED, COMPLETED, ADJOURNED, CANCELLED
    }
}
