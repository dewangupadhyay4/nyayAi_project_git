package com.nyayAi.nyay.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.nyayAi.nyay.dto.ApiResponse;
import com.nyayAi.nyay.dto.OdrDto;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.service.OdrService;

@RestController
@RequestMapping("/odr")
@Tag(name = "Online Dispute Resolution", description = "ODR sessions and settlement management")
public class OdrController {

    @Autowired private OdrService odrService;

    @PostMapping("/initiate")
    @Operation(summary = "Initiate ODR for an eligible case")
    public ResponseEntity<ApiResponse<OdrDto.OdrSessionResponse>> initiateOdr(
            @Valid @RequestBody OdrDto.InitiateOdrRequest request) {
        return ResponseEntity.ok(ApiResponse.success("ODR session initiated", odrService.initiateOdr(request)));
    }

    @PutMapping("/session/{sessionId}")
    @Operation(summary = "Update ODR session status/notes")
    @PreAuthorize("hasAnyRole('MEDIATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<OdrDto.OdrSessionResponse>> updateSession(
            @PathVariable Long sessionId,
            @RequestBody OdrDto.UpdateSessionRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Session updated", odrService.updateSession(sessionId, request)));
    }

    @PostMapping("/agree")
    @Operation(summary = "Record party's agreement to settlement")
    public ResponseEntity<ApiResponse<OdrDto.OdrSessionResponse>> recordAgreement(
            @RequestBody OdrDto.AgreementRequest request,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success("Agreement recorded",
                odrService.recordAgreement(request, currentUser.getId())));
    }

    @GetMapping("/case/{caseId}")
    @Operation(summary = "Get ODR session for a case")
    public ResponseEntity<ApiResponse<OdrDto.OdrSessionResponse>> getSessionByCase(@PathVariable Long caseId) {
        return ResponseEntity.ok(ApiResponse.success(odrService.getSessionByCase(caseId)));
    }

    @GetMapping("/mediator/sessions")
    @Operation(summary = "Get mediator's sessions")
    @PreAuthorize("hasRole('MEDIATOR')")
    public ResponseEntity<ApiResponse<Page<OdrDto.OdrSessionResponse>>> getMediatorSessions(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                odrService.getMediatorSessions(currentUser.getId(), PageRequest.of(page, size))));
    }
}
