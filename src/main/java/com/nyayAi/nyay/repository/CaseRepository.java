package com.nyayAi.nyay.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.User;

public interface CaseRepository extends JpaRepository<Case, Long>{
	 Optional<Case> findByCaseNumber(String caseNumber);
	 
	    Page<Case> findByPetitioner(User petitioner, Pageable pageable);
	 
	    Page<Case> findByAssignedJudge(User judge, Pageable pageable);
	 
	    Page<Case> findByCaseStatus(Case.CaseStatus status, Pageable pageable);
	 
	    Page<Case> findByCaseType(Case.CaseType caseType, Pageable pageable);
	 
	    List<Case> findByAssignedJudgeAndNextHearingDate(User judge, LocalDate date);
	 
	    List<Case> findByNextHearingDateAndCaseStatusNot(LocalDate date, Case.CaseStatus status);
	 
	    @Query("SELECT c FROM Case c WHERE c.assignedJudge = :judge AND c.caseStatus NOT IN ('DISPOSED', 'CLOSED') ORDER BY c.priorityScore DESC")
	    List<Case> findActiveCasesByJudgeOrderByPriority(@Param("judge") User judge);
	 
	    @Query("SELECT c FROM Case c WHERE c.adjournmentCount >= c.maxAdjournments AND c.caseStatus NOT IN ('DISPOSED', 'CLOSED')")
	    List<Case> findCasesWithAdjournmentAbuse();
	 
	    @Query("SELECT COUNT(c) FROM Case c WHERE c.caseStatus NOT IN ('DISPOSED', 'CLOSED', 'ODR_SETTLED')")
	    Long countActiveCases();
	 
	    @Query("SELECT COUNT(c) FROM Case c WHERE c.caseStatus IN ('DISPOSED', 'ODR_SETTLED', 'CLOSED') AND c.updatedAt >= :since")
	    Long countDisposedSince(@Param("since") java.time.LocalDateTime since);
	 
	    @Query("SELECT c.caseType, COUNT(c) FROM Case c GROUP BY c.caseType")
	    List<Object[]> countByCaseType();
	 
	    @Query("SELECT c.caseStatus, COUNT(c) FROM Case c GROUP BY c.caseStatus")
	    List<Object[]> countByCaseStatus();
	 
	    @Query("SELECT AVG(DATEDIFF(CURDATE(), c.filingDate)) FROM Case c WHERE c.caseStatus NOT IN ('DISPOSED', 'CLOSED')")
	    Double averagePendingDays();
	 
	    List<Case> findByOdrEligibleTrueAndCaseStatus(Case.CaseStatus status);
	 
	    @Query("SELECT c FROM Case c WHERE c.isUrgent = true AND c.caseStatus NOT IN ('DISPOSED', 'CLOSED')")
	    List<Case> findUrgentActiveCases();
	 
	    Page<Case> findByMediatorAndCaseStatus(User mediator, Case.CaseStatus status, Pageable pageable);
}
