package com.nyayAi.nyay.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.nyayAi.nyay.dto.ApiResponse;
import com.nyayAi.nyay.entity.HearingSchedule;
import com.nyayAi.nyay.service.HearingService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/hearings")
@Tag(name = "Hearings", description = "Schedule and manage case hearings")
public class HearingController {

    @Autowired private HearingService hearingService;

    @PostMapping("/schedule")
    @Operation(summary = "Schedule a hearing")
    @PreAuthorize("hasAnyRole('JUDGE', 'COURT_STAFF', 'ADMIN')")
    public ResponseEntity<ApiResponse<HearingSchedule>> scheduleHearing(
            @RequestBody Map<String, Object> body) {
        Long caseId = Long.parseLong(body.get("caseId").toString());
        LocalDate date = LocalDate.parse(body.get("date").toString());
        LocalTime time = body.get("time") != null ? LocalTime.parse(body.get("time").toString()) : LocalTime.of(10, 0);
        String courtRoom = body.getOrDefault("courtRoom", "Court Room 1").toString();
        HearingSchedule.HearingType type = HearingSchedule.HearingType.valueOf(
                body.getOrDefault("hearingType", "FIRST_HEARING").toString());

        return ResponseEntity.ok(ApiResponse.success("Hearing scheduled",
                hearingService.scheduleHearing(caseId, date, time, courtRoom, type)));
    }

    @GetMapping("/case/{caseId}")
    @Operation(summary = "Get all hearings for a case")
    public ResponseEntity<ApiResponse<List<HearingSchedule>>> getCaseHearings(@PathVariable Long caseId) {
        return ResponseEntity.ok(ApiResponse.success(hearingService.getCaseHearings(caseId)));
    }

    @PutMapping("/{id}/outcome")
    @Operation(summary = "Record hearing outcome")
    @PreAuthorize("hasAnyRole('JUDGE', 'COURT_STAFF')")
    public ResponseEntity<ApiResponse<HearingSchedule>> recordOutcome(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String outcome = body.get("outcome");
        HearingSchedule.HearingStatus status = HearingSchedule.HearingStatus.valueOf(
                body.getOrDefault("status", "COMPLETED"));
        return ResponseEntity.ok(ApiResponse.success("Outcome recorded",
                hearingService.updateHearingOutcome(id, outcome, status)));
    }
}
