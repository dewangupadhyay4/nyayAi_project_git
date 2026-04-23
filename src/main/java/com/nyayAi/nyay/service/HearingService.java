package com.nyayAi.nyay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.HearingSchedule;
import com.nyayAi.nyay.repository.HearingScheduleRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class HearingService {

    @Autowired private HearingScheduleRepository hearingRepository;
    @Autowired private CaseService caseService;
    @Autowired private NotificationService notificationService;

    public HearingSchedule scheduleHearing(Long caseId, LocalDate date,
                                            java.time.LocalTime time,
                                            String courtRoom,
                                            HearingSchedule.HearingType hearingType) {
        Case courtCase = caseService.findById(caseId);

        HearingSchedule hearing = HearingSchedule.builder()
                .courtCase(courtCase)
                .hearingDate(date)
                .hearingTime(time)
                .courtRoom(courtRoom)
                .hearingType(hearingType)
                .status(HearingSchedule.HearingStatus.SCHEDULED)
                .build();

        courtCase.setNextHearingDate(date);
        courtCase.setCaseStatus(Case.CaseStatus.HEARING_SCHEDULED);

        HearingSchedule saved = hearingRepository.save(hearing);
        notificationService.sendHearingReminder(saved);
        return saved;
    }

    public List<HearingSchedule> getCaseHearings(Long caseId) {
        Case courtCase = caseService.findById(caseId);
        return hearingRepository.findByCourtCaseOrderByHearingDateAsc(courtCase);
    }

    public HearingSchedule updateHearingOutcome(Long hearingId, String outcome,
                                                  HearingSchedule.HearingStatus status) {
        HearingSchedule hearing = hearingRepository.findById(hearingId)
                .orElseThrow(() -> new RuntimeException("Hearing not found: " + hearingId));
        hearing.setOutcome(outcome);
        hearing.setStatus(status);
        return hearingRepository.save(hearing);
    }

    /**
     * Scheduled job: Send hearing reminders 2 days before
     * Runs every day at 8 AM IST
     */
    @Scheduled(cron = "0 0 8 * * *", zone = "Asia/Kolkata")
    public void sendUpcomingHearingReminders() {
        LocalDate twoDaysLater = LocalDate.now().plusDays(2);
        List<HearingSchedule> upcoming = hearingRepository
                .findByHearingDateBetweenAndReminderSentFalse(LocalDate.now(), twoDaysLater);
        upcoming.forEach(notificationService::sendHearingReminder);
    }
}
