package com.nyayAi.nyay.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.OdrSession;
import com.nyayAi.nyay.entity.User;

public interface OdrSessionRepository extends JpaRepository<OdrSession, Long>{
	 Optional<OdrSession> findByCourtCase(Case courtCase);
	    Page<OdrSession> findByMediator(User mediator, Pageable pageable);
	    Page<OdrSession> findByStatus(OdrSession.SessionStatus status, Pageable pageable);
	    long countByStatus(OdrSession.SessionStatus status);
}
