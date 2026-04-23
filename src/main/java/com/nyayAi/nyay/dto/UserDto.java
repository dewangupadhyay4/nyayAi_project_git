package com.nyayAi.nyay.dto;

import java.time.LocalDateTime;

import com.nyayAi.nyay.entity.User;

import lombok.Data;

public class UserDto {

	 @Data
	    public static class UserSummary {
	        private Long id;
	        private String username;
	        private String fullName;
	        private String email;
	        private User.UserRole role;
	    }
	 
	    @Data
	    public static class UserProfile {
	        private Long id;
	        private String username;
	        private String email;
	        private String fullName;
	        private String phoneNumber;
	        private User.UserRole role;
	        private Boolean isActive;
	        private String barRegistrationNumber;
	        private LocalDateTime createdAt;
	    }
	 
	    @Data
	    public static class UpdateProfileRequest {
	        private String fullName;
	        private String phoneNumber;
	        private String email;
	    }
}
