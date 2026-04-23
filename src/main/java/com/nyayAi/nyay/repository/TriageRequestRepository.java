package com.nyayAi.nyay.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.nyayAi.nyay.entity.TriageRequest;
import com.nyayAi.nyay.entity.User;

public interface TriageRequestRepository extends JpaRepository<TriageRequest, Long>{
	 Page<TriageRequest> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
	    long countByConvertedToCase(boolean converted);
}
