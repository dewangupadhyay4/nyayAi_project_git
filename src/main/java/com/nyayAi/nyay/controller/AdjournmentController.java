package com.nyayAi.nyay.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.nyayAi.nyay.dto.AdjournmentDto;
import com.nyayAi.nyay.dto.ApiResponse;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.service.AdjournmentService;

import java.util.List;

@RestController
@RequestMapping("/adjournments")
@Tag(name = "Adjournment Control", description = "Request and manage case adjournments")
public class AdjournmentController {

    @Autowired private AdjournmentService adjournmentService;

    @PostMapping("/request")
    @Operation(summary = "Request a case adjournment")
    public ResponseEntity<ApiResponse<AdjournmentDto.AdjournmentResponse>> requestAdjournment(
            @Valid @RequestBody AdjournmentDto.AdjournmentRequest request,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Adjournment request submitted",
                adjournmentService.requestAdjournment(request, currentUser)));
    }

    @PutMapping("/{id}/decision")
    @Operation(summary = "Judge approves or rejects adjournment")
    @PreAuthorize("hasRole('JUDGE')")
    public ResponseEntity<ApiResponse<AdjournmentDto.AdjournmentResponse>> judgeDecision(
            @PathVariable Long id,
            @RequestBody AdjournmentDto.JudgeDecision decision) {
        return ResponseEntity.ok(ApiResponse.success("Decision recorded",
                adjournmentService.judgeDecision(id, decision)));
    }

    @GetMapping("/case/{caseId}")
    @Operation(summary = "Get all adjournments for a case")
    public ResponseEntity<ApiResponse<List<AdjournmentDto.AdjournmentResponse>>> getCaseAdjournments(
            @PathVariable Long caseId) {
        return ResponseEntity.ok(ApiResponse.success(adjournmentService.getCaseAdjournments(caseId)));
    }

    @GetMapping("/flagged")
    @Operation(summary = "Get all abuse-flagged adjournments")
    @PreAuthorize("hasAnyRole('JUDGE', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<AdjournmentDto.AdjournmentResponse>>> getFlagged() {
        return ResponseEntity.ok(ApiResponse.success(adjournmentService.getFlaggedAdjournments()));
    }
}
