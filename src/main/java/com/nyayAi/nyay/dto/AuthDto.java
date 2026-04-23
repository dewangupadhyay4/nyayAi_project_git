package com.nyayAi.nyay.dto;

import com.nyayAi.nyay.entity.User;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class AuthDto {
	
	@Data
	public static class RegisterRequest{
		
		@NotBlank
		@Size(min=3, max=50)
		private String username;
		
		@NotBlank
		@Email
		private String email;
		
		@NotBlank
		@Size(min=6, max=100)
		private String password;
		
		@NotBlank
		private String fullName;
		
		private String phoneNumber;
		
		private User.UserRole role;
		
		private String aadhaarNumber;
		
		private String barRegistrationNumber;
	}
	
	@Data
	public static class LoginRequest{
		
		private String username;
		
		private String password;
		
	}
	
	@Data
	public static class JwtResponse{
		
		private String token;
		
		private String refreshToken;
		
		private String type="Bearer";
		
		private Long id;
		
		private String username;
		
		private String email;
		
		private String fullName;
		
		private User.UserRole role;
	
	public JwtResponse(String token, String refreshToken, Long id, String username,
		String email, String fullName, User.UserRole role) {
		
		this.token=token;
		this.refreshToken=refreshToken;
		this.id=id;
		this.username=username;
		this.email=email;
		this.fullName=fullName;
		this.role=role;
	}
		

}

@Data
public static class RefreshTokenRequest{
	
	@NotBlank
	private String refreshToken;
}
}
