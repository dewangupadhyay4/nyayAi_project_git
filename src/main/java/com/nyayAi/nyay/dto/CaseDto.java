package com.nyayAi.nyay.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.nyayAi.nyay.entity.Case;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public class CaseDto {
	
	@Data
	public static class CreateRequest{
		
		@NotBlank
		private String title;
		
		private String description;
		
		private Case.CaseType caseType;
		
		private Long respondentId;
		
		private Long petitionerLawyerId;
		
		private String courtName;
		
		private String courtLocation;
		
		private Boolean isUrgent=false;
		
	}
	
	@Data
	public static class UpdateRequest{
		private String title;
		
		private String description;
		
		private Case.CaseStatus caseStatus;
		
		private Case.PriorityLevel priorityLevel;
		
		private Long assignedJudgeId;
		
		private Long mediatorId;
		
		private LocalDate nextHearingDate;
		
		private String courtName;
		
		private String courtRoom;
		
		private Boolean isUrgent;
	}
	
	@Data
	public static class CaseResponse{
		private Long id;
		
		private String caseNumber;
		
		private String title;
		
		private String description;
		
		private Case.CaseType caseType;
		
		private Case.CaseStatus caseStatus;
		
		private Case.PriorityLevel priorityLevel;
		
		private Integer priorityScore;
		
		private UserDto.UserSummary petitioner;
		
		private UserDto.UserSummary respondent;
		
		private UserDto.UserSummary assignedJudge;
		
		private UserDto.UserSummary mediator;
		
		private String courtName;
		
		private String courtLocation;
		
		private LocalDate filingDate;
		
		private LocalDate nextHearingDate;
		
		private Integer adjournmentCount;
		
		 private Integer maxAdjournments;
	        private Boolean isUrgent;
	        private String aiRecommendation;
	        private Double aiConfidenceScore;
	        private Boolean odrEligible;
	        private Integer estimatedResolutionDays;
	        private LocalDateTime createdAt;
	        private LocalDateTime updatedAt;
	    }
	 
	    @Data
	    public static class CaseSummary {
	        private Long id;
	        private String caseNumber;
	        private String title;
	        private Case.CaseType caseType;
	        private Case.CaseStatus caseStatus;
	        private Case.PriorityLevel priorityLevel;
	        private LocalDate nextHearingDate;
	        private Boolean isUrgent;
	        private Integer adjournmentCount;
	}

}
