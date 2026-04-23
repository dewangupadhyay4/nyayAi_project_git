package com.nyayAi.nyay.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.nyayAi.nyay.entity.Adjournment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class AdjournmentDto {
	@Data
	public static class AdjournmentRequest {
		@NotNull
		private Long caseId;

		@NotBlank
		private String reason;

		@NotNull
		private LocalDate originalDate;

		@NotNull
		private LocalDate newDate;
	}

	@Data
	public static class AdjournmentResponse {
		private Long id;
		private Long caseId;
		private String caseNumber;
		private String reason;
		private LocalDate originalDate;
		private LocalDate newDate;
		private Adjournment.AdjournmentStatus status;
		private String judgeRemarks;
		private Boolean isAbuseFlagged;
		private String abuseReason;
		private LocalDateTime createdAt;
	}

	@Data
	public static class JudgeDecision {
		@NotNull
		private Adjournment.AdjournmentStatus status;
		private String judgeRemarks;
	}
}
