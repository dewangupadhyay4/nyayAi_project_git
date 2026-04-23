package com.nyayAi.nyay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.nyayAi.nyay.dto.AuthDto;
import com.nyayAi.nyay.dto.JwtUtils;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.repository.UserRepository;

@Service
public class AuthService {

	@Autowired
	private AuthenticationManager authenticationManager;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private PasswordEncoder encoder;
	@Autowired
	private JwtUtils jwtUtils;

	public AuthDto.JwtResponse login(AuthDto.LoginRequest request) {
		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
		SecurityContextHolder.getContext().setAuthentication(authentication);
		String jwt = jwtUtils.generateJwtToken(authentication);
		String refresh = jwtUtils.generateRefreshToken(authentication);
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
		return new AuthDto.JwtResponse(jwt, refresh, userDetails.getId(), userDetails.getUsername(),
				userDetails.getEmail(), userDetails.getFullName(), userDetails.getRole());
	}

	public User register(AuthDto.RegisterRequest request) {
		if (userRepository.existsByUsername(request.getUsername()))
			throw new RuntimeException("Username is already taken");
		if (userRepository.existsByEmail(request.getEmail()))
			throw new RuntimeException("Email is already in use");

		User.UserRole role = request.getRole() != null ? request.getRole() : User.UserRole.CITIZEN;

		User user = User.builder().username(request.getUsername()).email(request.getEmail())
				.password(encoder.encode(request.getPassword())).fullName(request.getFullName())
				.phoneNumber(request.getPhoneNumber()).role(role).aadhaarNumber(request.getAadhaarNumber())
				.barRegistrationNumber(request.getBarRegistrationNumber()).build();

		return userRepository.save(user);
	}

	public UserDetailsImpl getCurrentUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return (UserDetailsImpl) auth.getPrincipal();
	}
}