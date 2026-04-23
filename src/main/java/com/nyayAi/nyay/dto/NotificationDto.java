package com.nyayAi.nyay.dto;

import java.time.LocalDateTime;

import com.nyayAi.nyay.entity.Notification;

import lombok.Data;

public class NotificationDto {

	@Data
	public static class NotificationResponse {
		private Long id;
		private String title;
		private String message;
		private Notification.NotificationType notificationType;
		private Boolean isRead;
		private Long caseId;
		private String caseNumber;
		private LocalDateTime createdAt;
	}

}
