//package com.nyayAi.nyay.service;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.nyayAi.nyay.dto.CaseDto;
//import com.nyayAi.nyay.dto.UserDetailsImpl;
//import com.nyayAi.nyay.dto.UserDto;
//import com.nyayAi.nyay.entity.Case;
//import com.nyayAi.nyay.entity.User;
//import com.nyayAi.nyay.repository.CaseRepository;
//
//import java.time.LocalDate;
//import java.time.format.DateTimeFormatter;
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//@Service
//@Transactional
//public class CaseService {
//
//    @Autowired private CaseRepository caseRepository;
//    @Autowired private UserService userService;
//    @Autowired private NotificationService notificationService;
//
//    private static final DateTimeFormatter CNR_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
//
//    public Case createCase(CaseDto.CreateRequest request, UserDetailsImpl currentUser) {
//        User petitioner = userService.findById(currentUser.getId());
//        User respondent = request.getRespondentId() != null ? userService.findById(request.getRespondentId()) : null;
//        User lawyer = request.getPetitionerLawyerId() != null ? userService.findById(request.getPetitionerLawyerId()) : null;
//
//        Case newCase = Case.builder()
//                .caseNumber(generateCaseNumber(request.getCaseType()))
//                .title(request.getTitle())
//                .description(request.getDescription())
//                .caseType(request.getCaseType())
//                .caseStatus(Case.CaseStatus.TRIAGE)
//                .petitioner(petitioner)
//                .respondent(respondent)
//                .petitionerLawyer(lawyer)
//                .courtName(request.getCourtName())
//                .courtLocation(request.getCourtLocation())
//                .filingDate(LocalDate.now())
//                .isUrgent(request.getIsUrgent())
//                .odrEligible(isOdrEligible(request.getCaseType()))
//                .build();
//
//        // AI Priority Scoring
//        newCase.setPriorityScore(calculatePriorityScore(newCase));
//        newCase.setPriorityLevel(determinePriorityLevel(newCase.getPriorityScore()));
//        newCase.setAiRecommendation(generateAiRecommendation(request.getCaseType()));
//        newCase.setAiConfidenceScore(85.61);
//
//        Case saved = caseRepository.save(newCase);
//
//        // Send notification
//        notificationService.sendCaseCreatedNotification(saved);
//
//        return saved;
//    }
//
//    public Case updateCase(Long caseId, CaseDto.UpdateRequest request) {
//        Case existingCase = findById(caseId);
//
//        if (request.getTitle() != null) existingCase.setTitle(request.getTitle());
//        if (request.getDescription() != null) existingCase.setDescription(request.getDescription());
//        if (request.getCaseStatus() != null) existingCase.setCaseStatus(request.getCaseStatus());
//        if (request.getPriorityLevel() != null) existingCase.setPriorityLevel(request.getPriorityLevel());
//        if (request.getNextHearingDate() != null) existingCase.setNextHearingDate(request.getNextHearingDate());
//        if (request.getCourtName() != null) existingCase.setCourtName(request.getCourtName());
//        if (request.getIsUrgent() != null) existingCase.setIsUrgent(request.getIsUrgent());
//
//        if (request.getAssignedJudgeId() != null) {
//            existingCase.setAssignedJudge(userService.findById(request.getAssignedJudgeId()));
//        }
//        if (request.getMediatorId() != null) {
//            existingCase.setMediator(userService.findById(request.getMediatorId()));
//        }
//
//        // Recalculate priority
//        existingCase.setPriorityScore(calculatePriorityScore(existingCase));
//        existingCase.setPriorityLevel(determinePriorityLevel(existingCase.getPriorityScore()));
//
//        Case updated = caseRepository.save(existingCase);
//        notificationService.sendCaseUpdatedNotification(updated);
//        return updated;
//    }
//
//    public Case findById(Long id) {
//        return caseRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Case not found with id: " + id));
//    }
//
//    public Case findByCaseNumber(String caseNumber) {
//        return caseRepository.findByCaseNumber(caseNumber)
//                .orElseThrow(() -> new RuntimeException("Case not found: " + caseNumber));
//    }
//
//    @Transactional(readOnly = true)
//    public Page<CaseDto.CaseResponse> getMyCases(UserDetailsImpl currentUser, Pageable pageable) {
//        User user = userService.findById(currentUser.getId());
//
//        return caseRepository.findByPetitioner(user, pageable)
//                .map(this::toResponse);
//    }
//
//    public Page<Case> getJudgeCases(UserDetailsImpl currentUser, Pageable pageable) {
//        User judge = userService.findById(currentUser.getId());
//        return caseRepository.findByAssignedJudge(judge, pageable);
//    }
//
//    @Transactional(readOnly = true)
//    public Page<CaseDto.CaseResponse> getAllCases(Pageable pageable) {
//        return caseRepository.findAll(pageable)
//                .map(this::toResponse);
//    }
//
//    @Transactional(readOnly = true)
//    public Page<CaseDto.CaseResponse> getCasesByStatus(Case.CaseStatus status, Pageable pageable) {
//        return caseRepository.findByCaseStatus(status, pageable)
//                .map(this::toResponse);
//    }
//
//    public List<Case> getTodaysCauseList(UserDetailsImpl currentUser) {
//        User judge = userService.findById(currentUser.getId());
//        return caseRepository.findActiveCasesByJudgeOrderByPriority(judge);
//    }
//
//    public List<Case> getUrgentCases() {
//        return caseRepository.findUrgentActiveCases();
//    }
//
//    public Map<String, Long> getCaseTypeStats() {
//        return caseRepository.countByCaseType().stream()
//                .collect(Collectors.toMap(
//                        row -> row[0].toString(),
//                        row -> (Long) row[1]
//                ));
//    }
//
//    public Map<String, Long> getCaseStatusStats() {
//        return caseRepository.countByCaseStatus().stream()
//                .collect(Collectors.toMap(
//                        row -> row[0].toString(),
//                        row -> (Long) row[1]
//                ));
//    }
//
//    public CaseDto.CaseResponse toResponse(Case c) {
//        CaseDto.CaseResponse res = new CaseDto.CaseResponse();
//        res.setId(c.getId());
//        res.setCaseNumber(String.valueOf(c.getCaseNumber()));
//        res.setTitle(c.getTitle());
//        res.setDescription(c.getDescription());
//        res.setCaseType(c.getCaseType());
//        res.setCaseStatus(c.getCaseStatus());
//        res.setPriorityLevel(c.getPriorityLevel());
//        res.setPriorityScore(c.getPriorityScore());
//        res.setCourtName(c.getCourtName());
//        res.setCourtLocation(c.getCourtLocation());
//        res.setFilingDate(c.getFilingDate());
//        res.setNextHearingDate(c.getNextHearingDate());
//        res.setAdjournmentCount(c.getAdjournmentCount());
//        res.setMaxAdjournments(c.getMaxAdjournments());
//        res.setIsUrgent(c.getIsUrgent());
//        res.setAiRecommendation(c.getAiRecommendation());
//        res.setAiConfidenceScore(
//        	    c.getAiConfidenceScore() != null ? c.getAiConfidenceScore() : 0.0
//        	);
//        res.setOdrEligible(c.getOdrEligible());
//        res.setEstimatedResolutionDays(c.getEstimatedResolutionDays());
//        res.setCreatedAt(c.getCreatedAt());
//        res.setUpdatedAt(c.getUpdatedAt());
//        if (c.getPetitioner() != null) res.setPetitioner(toUserSummary(c.getPetitioner()));
//        if (c.getRespondent() != null) res.setRespondent(toUserSummary(c.getRespondent()));
//        if (c.getAssignedJudge() != null) res.setAssignedJudge(toUserSummary(c.getAssignedJudge()));
//        if (c.getMediator() != null) res.setMediator(toUserSummary(c.getMediator()));
//        return res;
//    }
//
//    private UserDto.UserSummary toUserSummary(User u) {
//        UserDto.UserSummary s = new UserDto.UserSummary();
//        s.setId(u.getId()); s.setUsername(u.getUsername());
//        s.setFullName(u.getFullName()); s.setEmail(u.getEmail()); s.setRole(u.getRole());
//        return s;
//    }
//
//    // ============================================================
//    // AI Priority Score Calculation
//    // ============================================================
//    public int calculatePriorityScore(Case c) {
//        int score = 50; // base
//
//        // Urgency
//        if (Boolean.TRUE.equals(c.getIsUrgent())) score += 30;
//
//        // Case age
//        if (c.getFilingDate() != null) {
//            long days = java.time.temporal.ChronoUnit.DAYS.between(c.getFilingDate(), LocalDate.now());
//            if (days > 1825) score += 25; // > 5 years
//            else if (days > 730) score += 15; // > 2 years
//            else if (days > 365) score += 8;
//        }
//
//        // Criminal cases higher priority
//        Case.CaseType type=c.getCaseType();
//        if (type == Case.CaseType.CRIMINAL) score += 15;
//        if (type == Case.CaseType.MOTOR_ACCIDENT) score += 10;
//        if (type == Case.CaseType.MAINTENANCE) score += 10;
//
//        // Adjournment abuse penalty (counter-intuitively raises priority for judge attention)
//        if (c.getAdjournmentCount() != null && c.getAdjournmentCount() >= 5) score += 10;
//
//        return Math.min(score, 100);
//    }
//
//    public Case.PriorityLevel determinePriorityLevel(int score) {
//        if (score >= 85) return Case.PriorityLevel.CRITICAL;
//        if (score >= 65) return Case.PriorityLevel.HIGH;
//        if (score >= 40) return Case.PriorityLevel.NORMAL;
//        return Case.PriorityLevel.LOW;
//    }
//
//    private boolean isOdrEligible(Case.CaseType type) {
//        return List.of(Case.CaseType.LANDLORD_TENANT, Case.CaseType.SALARY_DISPUTE,
//                Case.CaseType.CONSUMER_COMPLAINT, Case.CaseType.CONTRACT_DISPUTE,
//                Case.CaseType.CIVIL_DEBT, Case.CaseType.LABOUR_DISPUTE).contains(type);
//    }
//
//    private String generateAiRecommendation(Case.CaseType type) {
//        return switch (type) {
//            case CHEQUE_BOUNCE -> "Send legal notice under NI Act Section 138 first. If unresolved in 30 days, file in Magistrate Court.";
//            case LANDLORD_TENANT -> "Attempt mediation. Most disputes resolve within 3 sessions.";
//            case SALARY_DISPUTE -> "File complaint with Labour Commissioner. Faster than civil court.";
//            case CONSUMER_COMPLAINT -> "File on INGRAM portal or NCDRC. ODR preferred.";
//            case CRIMINAL -> "File FIR immediately. Apply for bail if arrested.";
//            default -> "Consult a lawyer for tailored advice.";
//        };
//    }
//
//    private String generateCaseNumber(Case.CaseType type) {
//        String prefix = type.name().substring(0, Math.min(3, type.name().length()));
//        String year = String.valueOf(LocalDate.now().getYear());
//        String seq = String.format("%06d", (long)(Math.random() * 999999));
//        return "NYA/" + prefix + "/" + year + "/" + seq;
//    }
//}

package com.nyayAi.nyay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nyayAi.nyay.dto.CaseDto;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.dto.UserDto;
import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.repository.CaseRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class CaseService {

    @Autowired private CaseRepository caseRepository;
    @Autowired private UserService userService;
    @Autowired private NotificationService notificationService;

    private static final DateTimeFormatter CNR_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    // =========================================================
    // CREATE CASE
    // =========================================================
    public Case createCase(CaseDto.CreateRequest request,
                           UserDetailsImpl currentUser) {

        User petitioner = userService.findById(currentUser.getId());

        User respondent = request.getRespondentId() != null
                ? userService.findById(request.getRespondentId())
                : null;

        User lawyer = request.getPetitionerLawyerId() != null
                ? userService.findById(request.getPetitionerLawyerId())
                : null;

        Case newCase = Case.builder()
                .caseNumber(generateCaseNumber(request.getCaseType()))
                .title(request.getTitle())
                .description(request.getDescription())
                .caseType(request.getCaseType())
                .caseStatus(Case.CaseStatus.TRIAGE)
                .petitioner(petitioner)
                .respondent(respondent)
                .petitionerLawyer(lawyer)
                .courtName(request.getCourtName())
                .courtLocation(request.getCourtLocation())
                .filingDate(LocalDate.now())
                .isUrgent(request.getIsUrgent())
                .odrEligible(isOdrEligible(request.getCaseType()))
                .build();

        newCase.setPriorityScore(calculatePriorityScore(newCase));
        newCase.setPriorityLevel(
                determinePriorityLevel(newCase.getPriorityScore())
        );
        newCase.setAiRecommendation(
                generateAiRecommendation(request.getCaseType())
        );
        newCase.setAiConfidenceScore(85.61);

        Case saved = caseRepository.save(newCase);

        notificationService.sendCaseCreatedNotification(saved);

        return saved;
    }

    // =========================================================
    // UPDATE CASE
    // =========================================================
    public Case updateCase(Long caseId,
                           CaseDto.UpdateRequest request) {

        Case existingCase = findById(caseId);

        if (request.getTitle() != null)
            existingCase.setTitle(request.getTitle());

        if (request.getDescription() != null)
            existingCase.setDescription(request.getDescription());

        if (request.getCaseStatus() != null)
            existingCase.setCaseStatus(request.getCaseStatus());

        if (request.getPriorityLevel() != null)
            existingCase.setPriorityLevel(request.getPriorityLevel());

        if (request.getNextHearingDate() != null)
            existingCase.setNextHearingDate(request.getNextHearingDate());

        if (request.getCourtName() != null)
            existingCase.setCourtName(request.getCourtName());

        if (request.getIsUrgent() != null)
            existingCase.setIsUrgent(request.getIsUrgent());

        if (request.getAssignedJudgeId() != null) {
            existingCase.setAssignedJudge(
                    userService.findById(request.getAssignedJudgeId())
            );
        }

        if (request.getMediatorId() != null) {
            existingCase.setMediator(
                    userService.findById(request.getMediatorId())
            );
        }

        existingCase.setPriorityScore(
                calculatePriorityScore(existingCase)
        );

        existingCase.setPriorityLevel(
                determinePriorityLevel(existingCase.getPriorityScore())
        );

        Case updated = caseRepository.save(existingCase);

        notificationService.sendCaseUpdatedNotification(updated);

        return updated;
    }

    // =========================================================
    // RAW ENTITY METHODS
    // =========================================================
    public Case findById(Long id) {
        return caseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Case not found with id: " + id));
    }

    public Case findByCaseNumber(String caseNumber) {
        return caseRepository.findByCaseNumber(caseNumber)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Case not found: " + caseNumber));
    }

    // =========================================================
    // DTO METHODS (IMPORTANT FIX)
    // =========================================================

    @Transactional(readOnly = true)
    public CaseDto.CaseResponse getCaseById(Long id) {
        Case c = findById(id);
        return toResponse(c);
    }

    @Transactional(readOnly = true)
    public CaseDto.CaseResponse getCaseByNumberDto(String caseNumber) {
        Case c = findByCaseNumber(caseNumber);
        return toResponse(c);
    }

    @Transactional(readOnly = true)
    public Page<CaseDto.CaseResponse> getMyCases(
            UserDetailsImpl currentUser,
            Pageable pageable) {

        User user = userService.findById(currentUser.getId());

        return caseRepository.findByPetitioner(user, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CaseDto.CaseResponse> getJudgeCases(
            UserDetailsImpl currentUser,
            Pageable pageable) {

        User judge = userService.findById(currentUser.getId());

        return caseRepository.findByAssignedJudge(judge, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CaseDto.CaseResponse> getAllCases(Pageable pageable) {
        return caseRepository.findAll(pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CaseDto.CaseResponse> getCasesByStatus(
            Case.CaseStatus status,
            Pageable pageable) {

        return caseRepository.findByCaseStatus(status, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<CaseDto.CaseResponse> getUrgentCasesDto() {
        return caseRepository.findUrgentActiveCases()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // =========================================================
    // STATS
    // =========================================================
    public Map<String, Long> getCaseTypeStats() {
        return caseRepository.countByCaseType()
                .stream()
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> (Long) row[1]
                ));
    }

    public Map<String, Long> getCaseStatusStats() {
        return caseRepository.countByCaseStatus()
                .stream()
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> (Long) row[1]
                ));
    }

    // =========================================================
    // DTO CONVERSION
    // =========================================================
    public CaseDto.CaseResponse toResponse(Case c) {

        CaseDto.CaseResponse res =
                new CaseDto.CaseResponse();

        res.setId(c.getId());
        res.setCaseNumber(String.valueOf(c.getCaseNumber()));
        res.setTitle(c.getTitle());
        res.setDescription(c.getDescription());
        res.setCaseType(c.getCaseType());
        res.setCaseStatus(c.getCaseStatus());
        res.setPriorityLevel(c.getPriorityLevel());
        res.setPriorityScore(c.getPriorityScore());
        res.setCourtName(c.getCourtName());
        res.setCourtLocation(c.getCourtLocation());
        res.setFilingDate(c.getFilingDate());
        res.setNextHearingDate(c.getNextHearingDate());
        res.setAdjournmentCount(c.getAdjournmentCount());
        res.setMaxAdjournments(c.getMaxAdjournments());
        res.setIsUrgent(c.getIsUrgent());
        res.setAiRecommendation(c.getAiRecommendation());

        res.setAiConfidenceScore(
                c.getAiConfidenceScore() != null
                        ? c.getAiConfidenceScore()
                        : 0.0
        );

        res.setOdrEligible(c.getOdrEligible());
        res.setEstimatedResolutionDays(
                c.getEstimatedResolutionDays()
        );
        res.setCreatedAt(c.getCreatedAt());
        res.setUpdatedAt(c.getUpdatedAt());

        if (c.getPetitioner() != null)
            res.setPetitioner(
                    toUserSummary(c.getPetitioner()));

        if (c.getRespondent() != null)
            res.setRespondent(
                    toUserSummary(c.getRespondent()));

        if (c.getAssignedJudge() != null)
            res.setAssignedJudge(
                    toUserSummary(c.getAssignedJudge()));

        if (c.getMediator() != null)
            res.setMediator(
                    toUserSummary(c.getMediator()));

        return res;
    }

    private UserDto.UserSummary toUserSummary(User u) {

        UserDto.UserSummary s =
                new UserDto.UserSummary();

        s.setId(u.getId());
        s.setUsername(u.getUsername());
        s.setFullName(u.getFullName());
        s.setEmail(u.getEmail());
        s.setRole(u.getRole());

        return s;
    }

    // =========================================================
    // AI LOGIC
    // =========================================================
    public int calculatePriorityScore(Case c) {

        int score = 50;

        if (Boolean.TRUE.equals(c.getIsUrgent()))
            score += 30;

        if (c.getFilingDate() != null) {

            long days =
                    java.time.temporal.ChronoUnit.DAYS
                            .between(
                                    c.getFilingDate(),
                                    LocalDate.now());

            if (days > 1825) score += 25;
            else if (days > 730) score += 15;
            else if (days > 365) score += 8;
        }

        Case.CaseType type = c.getCaseType();

        if (type == Case.CaseType.CRIMINAL)
            score += 15;

        if (type == Case.CaseType.MOTOR_ACCIDENT)
            score += 10;

        if (type == Case.CaseType.MAINTENANCE)
            score += 10;

        if (c.getAdjournmentCount() != null
                && c.getAdjournmentCount() >= 5)
            score += 10;

        return Math.min(score, 100);
    }

    public Case.PriorityLevel determinePriorityLevel(int score) {

        if (score >= 85)
            return Case.PriorityLevel.CRITICAL;

        if (score >= 65)
            return Case.PriorityLevel.HIGH;

        if (score >= 40)
            return Case.PriorityLevel.NORMAL;

        return Case.PriorityLevel.LOW;
    }

    private boolean isOdrEligible(Case.CaseType type) {
        return List.of(
                Case.CaseType.LANDLORD_TENANT,
                Case.CaseType.SALARY_DISPUTE,
                Case.CaseType.CONSUMER_COMPLAINT,
                Case.CaseType.CONTRACT_DISPUTE,
                Case.CaseType.CIVIL_DEBT,
                Case.CaseType.LABOUR_DISPUTE
        ).contains(type);
    }

    private String generateAiRecommendation(
            Case.CaseType type) {

        return switch (type) {

            case CHEQUE_BOUNCE ->
                    "Send legal notice under NI Act Section 138 first.";

            case LANDLORD_TENANT ->
                    "Attempt mediation first.";

            case SALARY_DISPUTE ->
                    "File complaint with Labour Commissioner.";

            case CONSUMER_COMPLAINT ->
                    "Use INGRAM / ODR preferred.";

            case CRIMINAL ->
                    "File FIR immediately.";

            default ->
                    "Consult a lawyer.";
        };
    }

    private String generateCaseNumber(
            Case.CaseType type) {

        String prefix =
                type.name().substring(
                        0,
                        Math.min(3,
                                type.name().length()));

        String year =
                String.valueOf(
                        LocalDate.now().getYear());

        String seq =
                String.format(
                        "%06d",
                        (long)(Math.random() * 999999));

        return "NYA/" + prefix + "/" + year + "/" + seq;
    }
    
    @Transactional(readOnly = true)
    public List<Case> getTodaysCauseList(UserDetailsImpl currentUser) {
        User judge = userService.findById(currentUser.getId());

        return caseRepository.findByAssignedJudge(judge)
                .stream()
                .filter(c -> c.getNextHearingDate() != null &&
                             c.getNextHearingDate().equals(LocalDate.now()))
                .sorted((a, b) -> Integer.compare(
                        b.getPriorityScore() != null ? b.getPriorityScore() : 0,
                        a.getPriorityScore() != null ? a.getPriorityScore() : 0
                ))
                .toList();
    }
}
