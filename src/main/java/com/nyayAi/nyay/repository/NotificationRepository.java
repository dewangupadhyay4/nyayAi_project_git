package com.nyayAi.nyay.repository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.nyayAi.nyay.entity.Notification;
import com.nyayAi.nyay.entity.User;

public interface NotificationRepository extends JpaRepository<Notification, Long>{
	 Page<Notification> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
	    long countByUserAndIsReadFalse(User user);
}
