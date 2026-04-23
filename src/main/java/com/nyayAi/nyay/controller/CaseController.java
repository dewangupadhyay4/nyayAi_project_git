package com.nyayAi.nyay.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nyayAi.nyay.dto.ApiResponse;
import com.nyayAi.nyay.dto.CaseDto;
import com.nyayAi.nyay.dto.CaseRequestDto;
import com.nyayAi.nyay.dto.CaseResponseDto;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.Case.CaseType;
import com.nyayAi.nyay.service.CaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/cases")
@Tag(name = "Cases", description = "Case filing, management, and tracking")
public class CaseController {

    @Autowired private CaseService caseService;

    @PostMapping
    @Operation(summary = "File a new case")
    public ResponseEntity<ApiResponse<CaseDto.CaseResponse>> createCase(
            @Valid @RequestBody CaseDto.CreateRequest request,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        Case newCase = caseService.createCase(request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Case filed successfully", caseService.toResponse(newCase)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get case by ID")
    public ResponseEntity<ApiResponse<CaseDto.CaseResponse>> getCase(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(caseService.toResponse(caseService.findById(id))));
    }

    @GetMapping("/number/{caseNumber}")
    @Operation(summary = "Get case by case number")
    public ResponseEntity<ApiResponse<CaseDto.CaseResponse>> getCaseByNumber(@PathVariable String caseNumber) {
        return ResponseEntity.ok(ApiResponse.success(caseService.toResponse(caseService.findByCaseNumber(caseNumber))));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update case details")
    @PreAuthorize("hasAnyRole('JUDGE', 'ADMIN', 'COURT_STAFF')")
    public ResponseEntity<ApiResponse<CaseDto.CaseResponse>> updateCase(
            @PathVariable Long id,
            @RequestBody CaseDto.UpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Case updated", caseService.toResponse(caseService.updateCase(id, request))));
    }

    @GetMapping("/my")
    @Operation(summary = "Get my cases (petitioner view)")
    public ResponseEntity<ApiResponse<Page<CaseDto.CaseResponse>>> getMyCases(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<CaseDto.CaseResponse> cases = caseService.getMyCases(currentUser,
                PageRequest.of(page, size, Sort.by("createdAt").descending()))
                .map(caseService::toResponse);
        return ResponseEntity.ok(ApiResponse.success(cases));
    }

    @GetMapping("/judge")
    @Operation(summary = "Get cases assigned to me (judge view)")
    @PreAuthorize("hasRole('JUDGE')")
    public ResponseEntity<ApiResponse<Page<CaseDto.CaseResponse>>> getJudgeCases(
            @AuthenticationPrincipal UserDetailsImpl currentUser,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<CaseDto.CaseResponse> cases = caseService.getJudgeCases(currentUser,
                PageRequest.of(page, size, Sort.by("priorityScore").descending()))
                .map(caseService::toResponse);
        return ResponseEntity.ok(ApiResponse.success(cases));
    }

    @GetMapping
    @Operation(summary = "Get all cases (admin)")
    @PreAuthorize("hasAnyRole('ADMIN', 'COURT_STAFF')")
    public ResponseEntity<ApiResponse<Page<CaseDto.CaseResponse>>> getAllCases(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Case.CaseStatus status) {
        Page<CaseDto.CaseResponse> cases;
        if (status != null) {
            cases = caseService.getCasesByStatus(status, PageRequest.of(page, size)).map(caseService::toResponse);
        } else {
            cases = caseService.getAllCases(PageRequest.of(page, size)).map(caseService::toResponse);
        }
        return ResponseEntity.ok(ApiResponse.success(cases));
    }

    @GetMapping("/cause-list")
    @Operation(summary = "Get today's cause list ordered by AI priority score")
    @PreAuthorize("hasRole('JUDGE')")
    public ResponseEntity<ApiResponse<List<CaseDto.CaseSummary>>> getCauseList(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        List<CaseDto.CaseSummary> list = caseService.getTodaysCauseList(currentUser)
                .stream().map(c -> {
                    CaseDto.CaseSummary s = new CaseDto.CaseSummary();
                    s.setId(c.getId()); s.setCaseNumber(String.valueOf(c.getCaseNumber()));
                    s.setTitle(c.getTitle()); s.setCaseType(c.getCaseType());
                    s.setCaseStatus(c.getCaseStatus()); s.setPriorityLevel(c.getPriorityLevel());
                    s.setNextHearingDate(c.getNextHearingDate()); s.setIsUrgent(c.getIsUrgent());
                    s.setAdjournmentCount(c.getAdjournmentCount());
                    return s;
                }).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @GetMapping("/urgent")
    @Operation(summary = "Get all urgent cases")
    @PreAuthorize("hasAnyRole('JUDGE', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<CaseDto.CaseResponse>>> getUrgentCases() {
        List<CaseDto.CaseResponse> urgent = caseService.getUrgentCases()
                .stream().map(caseService::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(urgent));
    }

    @GetMapping("/stats/type")
    @Operation(summary = "Case count by type")
    @PreAuthorize("hasAnyRole('ADMIN', 'JUDGE')")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getStatsByType() {
        return ResponseEntity.ok(ApiResponse.success(caseService.getCaseTypeStats()));
    }

    @GetMapping("/stats/status")
    @Operation(summary = "Case count by status")
    @PreAuthorize("hasAnyRole('ADMIN', 'JUDGE')")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getStatsByStatus() {
        return ResponseEntity.ok(ApiResponse.success(caseService.getCaseStatusStats()));
    }
}
