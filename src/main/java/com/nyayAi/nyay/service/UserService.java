package com.nyayAi.nyay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nyayAi.nyay.dto.UserDto;
import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.repository.UserRepository;

import java.util.List;

@Service
@Transactional
public class UserService {

    @Autowired private UserRepository userRepository;

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    public List<User> findByRole(User.UserRole role) {
        return userRepository.findByRole(role);
    }

    public UserDto.UserProfile toProfile(User user) {
        UserDto.UserProfile profile = new UserDto.UserProfile();
        profile.setId(user.getId());
        profile.setUsername(user.getUsername());
        profile.setEmail(user.getEmail());
        profile.setFullName(user.getFullName());
        profile.setPhoneNumber(user.getPhoneNumber());
        profile.setRole(user.getRole());
        profile.setIsActive(user.getIsActive());
        profile.setBarRegistrationNumber(user.getBarRegistrationNumber());
        profile.setCreatedAt(user.getCreatedAt());
        return profile;
    }

    public User updateProfile(Long userId, UserDto.UpdateProfileRequest request) {
        User user = findById(userId);
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getPhoneNumber() != null) user.setPhoneNumber(request.getPhoneNumber());
        if (request.getEmail() != null) {
            if (userRepository.existsByEmail(request.getEmail()) && !user.getEmail().equals(request.getEmail())) {
                throw new RuntimeException("Email already in use");
            }
            user.setEmail(request.getEmail());
        }
        return userRepository.save(user);
    }

    public List<User> getAllMediators() {
        return userRepository.findByRole(User.UserRole.MEDIATOR);
    }

    public List<User> getAllJudges() {
        return userRepository.findByRole(User.UserRole.JUDGE);
    }

    public long getTotalUsers() {
        return userRepository.count();
    }
}