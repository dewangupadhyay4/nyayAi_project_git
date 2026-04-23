package com.nyayAi.nyay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nyayAi.nyay.dto.OdrDto;
import com.nyayAi.nyay.dto.UserDto;
import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.OdrSession;
import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.repository.OdrSessionRepository;
import com.nyayAi.nyay.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OdrService {

    @Autowired private OdrSessionRepository odrSessionRepository;
    @Autowired private CaseService caseService;
    @Autowired private UserService userService;
    @Autowired private UserRepository userRepository;
    @Autowired private NotificationService notificationService;

    public OdrDto.OdrSessionResponse initiateOdr(OdrDto.InitiateOdrRequest request) {
        Case courtCase = caseService.findById(request.getCaseId());

        if (!Boolean.TRUE.equals(courtCase.getOdrEligible())) {
            throw new RuntimeException("This case type is not eligible for ODR");
        }

        // Auto-assign mediator if not specified
        User mediator;
        if (request.getMediatorId() != null) {
            mediator = userService.findById(request.getMediatorId());
        } else {
            List<User> mediators = userService.getAllMediators();
            if (mediators.isEmpty()) throw new RuntimeException("No mediators available");
            mediator = mediators.get((int)(Math.random() * mediators.size()));
        }

        OdrSession.SessionType sessionType = request.getSessionType() != null
                ? request.getSessionType() : OdrSession.SessionType.CHAT;

        String sessionLink = "https://nyayai.in/odr/session/" + UUID.randomUUID();

        OdrSession session = OdrSession.builder()
                .courtCase(courtCase)
                .mediator(mediator)
                .sessionType(sessionType)
                .status(OdrSession.SessionStatus.INITIATED)
                .sessionLink(sessionLink)
                .build();

        OdrSession saved = odrSessionRepository.save(session);

        // Update case status
        courtCase.setCaseStatus(Case.CaseStatus.ODR_IN_PROGRESS);
        courtCase.setMediator(mediator);

        notificationService.sendOdrInvitation(courtCase, saved);

        return toResponse(saved);
    }

    public OdrDto.OdrSessionResponse updateSession(Long sessionId, OdrDto.UpdateSessionRequest request) {
        OdrSession session = odrSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("ODR Session not found: " + sessionId));

        if (request.getStatus() != null) {
            session.setStatus(request.getStatus());
            if (request.getStatus() == OdrSession.SessionStatus.IN_PROGRESS && session.getStartedAt() == null) {
                session.setStartedAt(LocalDateTime.now());
            }
            if (request.getStatus() == OdrSession.SessionStatus.SETTLED ||
                request.getStatus() == OdrSession.SessionStatus.FAILED) {
                session.setEndedAt(LocalDateTime.now());
                // Update case status
                if (request.getStatus() == OdrSession.SessionStatus.SETTLED) {
                    session.getCourtCase().setCaseStatus(Case.CaseStatus.ODR_SETTLED);
                } else {
                    session.getCourtCase().setCaseStatus(Case.CaseStatus.FILED);
                }
            }
        }
        if (request.getSessionNotes() != null) session.setSessionNotes(request.getSessionNotes());
        if (request.getSettlementTerms() != null) session.setSettlementTerms(request.getSettlementTerms());
        if (request.getNextSessionAt() != null) session.setNextSessionAt(request.getNextSessionAt());

        return toResponse(odrSessionRepository.save(session));
    }

    public OdrDto.OdrSessionResponse recordAgreement(OdrDto.AgreementRequest request, Long userId) {
        OdrSession session = odrSessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new RuntimeException("ODR Session not found"));

        Case courtCase = session.getCourtCase();
        boolean isPetitioner = courtCase.getPetitioner() != null &&
                courtCase.getPetitioner().getId().equals(userId);

        if (isPetitioner) {
            session.setPartyOneAgreed(request.getAgreed());
        } else {
            session.setPartyTwoAgreed(request.getAgreed());
        }

        // If both agree, mark as settled
        if (Boolean.TRUE.equals(session.getPartyOneAgreed()) &&
            Boolean.TRUE.equals(session.getPartyTwoAgreed())) {
            session.setStatus(OdrSession.SessionStatus.SETTLED);
            session.setEndedAt(LocalDateTime.now());
            courtCase.setCaseStatus(Case.CaseStatus.ODR_SETTLED);
        }

        return toResponse(odrSessionRepository.save(session));
    }

    public OdrDto.OdrSessionResponse getSessionByCase(Long caseId) {
        Case courtCase = caseService.findById(caseId);
        OdrSession session = odrSessionRepository.findByCourtCase(courtCase)
                .orElseThrow(() -> new RuntimeException("No ODR session for case: " + caseId));
        return toResponse(session);
    }

    public Page<OdrDto.OdrSessionResponse> getMediatorSessions(Long mediatorId, Pageable pageable) {
        User mediator = userService.findById(mediatorId);
        return odrSessionRepository.findByMediator(mediator, pageable).map(this::toResponse);
    }

    private OdrDto.OdrSessionResponse toResponse(OdrSession s) {
        OdrDto.OdrSessionResponse res = new OdrDto.OdrSessionResponse();
        res.setId(s.getId());
        res.setCaseId(s.getCourtCase().getId());
        res.setCaseNumber(String.valueOf(s.getCourtCase().getCaseNumber()));
        res.setSessionType(s.getSessionType());
        res.setStatus(s.getStatus());
        res.setSessionLink(s.getSessionLink());
        res.setSettlementTerms(s.getSettlementTerms());
        res.setPartyOneAgreed(s.getPartyOneAgreed());
        res.setPartyTwoAgreed(s.getPartyTwoAgreed());
        res.setStartedAt(s.getStartedAt());
        res.setEndedAt(s.getEndedAt());
        res.setNextSessionAt(s.getNextSessionAt());
        if (s.getMediator() != null) {
            UserDto.UserSummary mediatorSummary = new UserDto.UserSummary();
            mediatorSummary.setId(s.getMediator().getId());
            mediatorSummary.setFullName(s.getMediator().getFullName());
            mediatorSummary.setEmail(s.getMediator().getEmail());
            res.setMediator(mediatorSummary);
        }
        return res;
    }
}