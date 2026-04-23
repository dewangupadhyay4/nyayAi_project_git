package com.nyayAi.nyay.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.nyayAi.nyay.dto.ApiResponse;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.dto.UserDto;
import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.service.UserService;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
@Tag(name = "Users", description = "User profile and management")
public class UserController {

    @Autowired private UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get my profile")
    public ResponseEntity<ApiResponse<UserDto.UserProfile>> getMyProfile(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        User user = userService.findById(currentUser.getId());
        return ResponseEntity.ok(ApiResponse.success(userService.toProfile(user)));
    }

    @PutMapping("/me")
    @Operation(summary = "Update my profile")
    public ResponseEntity<ApiResponse<UserDto.UserProfile>> updateProfile(
            @RequestBody UserDto.UpdateProfileRequest request,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        User updated = userService.updateProfile(currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated", userService.toProfile(updated)));
    }

    @GetMapping("/mediators")
    @Operation(summary = "Get all available mediators")
    public ResponseEntity<ApiResponse<List<UserDto.UserSummary>>> getMediators() {
        List<UserDto.UserSummary> mediators = userService.getAllMediators().stream()
                .map(u -> {
                    UserDto.UserSummary s = new UserDto.UserSummary();
                    s.setId(u.getId()); s.setFullName(u.getFullName());
                    s.setEmail(u.getEmail()); s.setRole(u.getRole());
                    return s;
                }).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(mediators));
    }

    @GetMapping("/judges")
    @PreAuthorize("hasAnyRole('ADMIN', 'COURT_STAFF')")
    @Operation(summary = "Get all judges (admin)")
    public ResponseEntity<ApiResponse<List<UserDto.UserSummary>>> getJudges() {
        List<UserDto.UserSummary> judges = userService.getAllJudges().stream()
                .map(u -> {
                    UserDto.UserSummary s = new UserDto.UserSummary();
                    s.setId(u.getId()); s.setFullName(u.getFullName());
                    s.setEmail(u.getEmail()); s.setRole(u.getRole());
                    return s;
                }).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(judges));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get user by ID (admin)")
    public ResponseEntity<ApiResponse<UserDto.UserProfile>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.toProfile(userService.findById(id))));
    }
}
