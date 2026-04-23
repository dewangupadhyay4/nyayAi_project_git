package com.nyayAi.nyay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nyayAi.nyay.dto.AdjournmentDto;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.entity.Adjournment;	
import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.repository.AdjournmentRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AdjournmentService {

    @Autowired private AdjournmentRepository adjournmentRepository;
    @Autowired private CaseService caseService;
    @Autowired private UserService userService;
    @Autowired private NotificationService notificationService;

    public AdjournmentDto.AdjournmentResponse requestAdjournment(
            AdjournmentDto.AdjournmentRequest request, UserDetailsImpl currentUser) {

        Case courtCase = caseService.findById(request.getCaseId());
        User requestedBy = userService.findById(currentUser.getId());

        // Check adjournment limit
        boolean isAbuse = courtCase.getAdjournmentCount() >= courtCase.getMaxAdjournments();
        String abuseReason = null;
        if (isAbuse) {
            abuseReason = "Case has exceeded maximum allowed adjournments (" +
                    courtCase.getMaxAdjournments() + "). Flagged for judge review.";
        }

        Adjournment adjournment = Adjournment.builder()
                .courtCase(courtCase)
                .requestedBy(requestedBy)
                .reason(request.getReason())
                .originalDate(request.getOriginalDate())
                .newDate(request.getNewDate())
                .status(isAbuse ? Adjournment.AdjournmentStatus.AUTO_FLAGGED : Adjournment.AdjournmentStatus.PENDING)
                .isAbuseFlagged(isAbuse)
                .abuseReason(abuseReason)
                .build();

        Adjournment saved = adjournmentRepository.save(adjournment);

        // Increment adjournment count on case
        courtCase.setAdjournmentCount(courtCase.getAdjournmentCount() + 1);
        courtCase.setCaseStatus(Case.CaseStatus.ADJOURNED);

        // Alert judge if abuse
        if (isAbuse) {
            notificationService.sendAdjournmentAbuseAlert(courtCase, saved);
        }

        return toResponse(saved);
    }

    public AdjournmentDto.AdjournmentResponse judgeDecision(
            Long adjournmentId, AdjournmentDto.JudgeDecision decision) {

        Adjournment adjournment = adjournmentRepository.findById(adjournmentId)
                .orElseThrow(() -> new RuntimeException("Adjournment not found: " + adjournmentId));

        adjournment.setStatus(decision.getStatus());
        adjournment.setJudgeRemarks(decision.getJudgeRemarks());

        if (decision.getStatus() == Adjournment.AdjournmentStatus.APPROVED) {
            adjournment.getCourtCase().setNextHearingDate(adjournment.getNewDate());
        }

        return toResponse(adjournmentRepository.save(adjournment));
    }

    public List<AdjournmentDto.AdjournmentResponse> getCaseAdjournments(Long caseId) {
        Case courtCase = caseService.findById(caseId);
        return adjournmentRepository.findByCourtCaseOrderByCreatedAtDesc(courtCase)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<AdjournmentDto.AdjournmentResponse> getFlaggedAdjournments() {
        return adjournmentRepository.findByIsAbuseFlaggedTrue()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public AdjournmentDto.AdjournmentResponse toResponse(Adjournment a) {
        AdjournmentDto.AdjournmentResponse res = new AdjournmentDto.AdjournmentResponse();
        res.setId(a.getId());
        res.setCaseId(a.getCourtCase().getId());
        res.setCaseNumber(String.valueOf(a.getCourtCase().getCaseNumber()));
        res.setReason(a.getReason());
        res.setOriginalDate(a.getOriginalDate());
        res.setNewDate(a.getNewDate());
        res.setStatus(a.getStatus());
        res.setJudgeRemarks(a.getJudgeRemarks());
        res.setIsAbuseFlagged(a.getIsAbuseFlagged());
        res.setAbuseReason(a.getAbuseReason());
        res.setCreatedAt(a.getCreatedAt());
        return res;
    }
}
