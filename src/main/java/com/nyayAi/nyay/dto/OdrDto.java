package com.nyayAi.nyay.dto;

import java.time.LocalDateTime;

import com.nyayAi.nyay.entity.OdrSession;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

public class OdrDto {
	
	 @Data
	    public static class InitiateOdrRequest {
	        @NotNull
	        private Long caseId;
	        private OdrSession.SessionType sessionType;
	        private Long mediatorId;
	    }
	 
	    @Data
	    public static class OdrSessionResponse {
	        private Long id;
	        private Long caseId;
	        private String caseNumber;
	        private UserDto.UserSummary mediator;
	        private OdrSession.SessionType sessionType;
	        private OdrSession.SessionStatus status;
	        private String sessionLink;
	        private String settlementTerms;
	        private Boolean partyOneAgreed;
	        private Boolean partyTwoAgreed;
	        private LocalDateTime startedAt;
	        private LocalDateTime endedAt;
	        private LocalDateTime nextSessionAt;
	    }
	 
	    @Data
	    public static class UpdateSessionRequest {
	        private OdrSession.SessionStatus status;
	        private String sessionNotes;
	        private String settlementTerms;
	        private LocalDateTime nextSessionAt;
	    }
	 
	    @Data
	    public static class AgreementRequest {
	        @NotNull
	        private Long sessionId;
	        private Boolean agreed;
	    }

}
