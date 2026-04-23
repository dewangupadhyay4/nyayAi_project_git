package com.nyayAi.nyay.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.HearingSchedule;
import com.nyayAi.nyay.entity.User;

public interface HearingScheduleRepository extends JpaRepository<HearingSchedule, Long>{
    List<HearingSchedule> findByCourtCaseOrderByHearingDateAsc(Case courtCase);
    List<HearingSchedule> findByHearingDateAndStatus(LocalDate date, HearingSchedule.HearingStatus status);
 
    @Query("SELECT h FROM HearingSchedule h WHERE h.courtCase.assignedJudge = :judge AND h.hearingDate = :date AND h.status = 'SCHEDULED'")
    List<HearingSchedule> findJudgeHearingsForDate(@Param("judge") User judge, @Param("date") LocalDate date);
 
    List<HearingSchedule> findByHearingDateBetweenAndReminderSentFalse(LocalDate from, LocalDate to);

}
