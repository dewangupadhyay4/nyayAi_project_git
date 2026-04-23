package com.nyayAi.nyay.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.nyayAi.nyay.entity.Adjournment;
import com.nyayAi.nyay.entity.Case;

public interface AdjournmentRepository extends JpaRepository<Adjournment, Long>{
	 List<Adjournment> findByCourtCaseOrderByCreatedAtDesc(Case courtCase);
	    long countByCourtCase(Case courtCase);
	    List<Adjournment> findByIsAbuseFlaggedTrue();
	 
	    @Query("SELECT a FROM Adjournment a WHERE a.courtCase = :c AND a.status = 'PENDING'")
	    List<Adjournment> findPendingByCase(Case c);
}
