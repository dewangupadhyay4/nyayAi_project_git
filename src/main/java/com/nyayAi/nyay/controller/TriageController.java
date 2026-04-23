package com.nyayAi.nyay.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.nyayAi.nyay.dto.ApiResponse;
import com.nyayAi.nyay.dto.TriageDto;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.service.TriageService;

@RestController
@RequestMapping("/triage")
@Tag(name = "Smart Triage", description = "AI-powered case classification and recommendation")
public class TriageController {

    @Autowired private TriageService triageService;

    @PostMapping("/analyze")
    @Operation(summary = "Analyze legal issue and get AI recommendation (no login required)")
    public ResponseEntity<ApiResponse<TriageDto.TriageResult>> analyze(
            @Valid @RequestBody TriageDto.TriageRequestInput request,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        Long userId = currentUser != null ? currentUser.getId() : null;
        TriageDto.TriageResult result = triageService.analyzeTriage(request, userId);
        return ResponseEntity.ok(ApiResponse.success("Analysis complete", result));
    }
}