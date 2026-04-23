package com.nyayAi.nyay.dto;

import java.time.LocalDateTime;

import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.TriageRequest;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

public class TriageDto {

	
	 @Data
	    public static class TriageRequestInput {
	        @NotBlank
	        private String issueDescription;
	        private String issueCategory;
	    }
	 
	    @Data
	    public static class TriageResult {
	        private Long triageId;
	        private Case.CaseType classifiedCaseType;
	        private TriageRequest.TriageRecommendation recommendation;
	        private String recommendationReason;
	        private Double confidenceScore;
	        private Integer estimatedResolutionDays;
	        private String documentsNeeded;
	        private String nextSteps;
	        private LocalDateTime createdAt;
	    }
}
