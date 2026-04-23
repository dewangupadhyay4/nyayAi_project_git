package com.nyayAi.nyay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.nyayAi.nyay.dto.CaseDto;
import com.nyayAi.nyay.dto.DashboardDto;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.HearingSchedule;
import com.nyayAi.nyay.entity.OdrSession.SessionStatus;
import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.repository.AdjournmentRepository;
import com.nyayAi.nyay.repository.CaseRepository;
import com.nyayAi.nyay.repository.HearingScheduleRepository;
import com.nyayAi.nyay.repository.OdrSessionRepository;
import com.nyayAi.nyay.repository.TriageRequestRepository;
import com.nyayAi.nyay.repository.UserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class DashboardService {

	@Autowired
	private CaseRepository caseRepository;
	@Autowired
	private HearingScheduleRepository hearingRepository;
	@Autowired
	private AdjournmentRepository adjournmentRepository;
	@Autowired
	private OdrSessionRepository odrSessionRepository;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private TriageRequestRepository triageRepository;
	@Autowired
	private CaseService caseService;
	@Autowired
	private UserService userService;
	@Autowired
	private NotificationService notificationService;

	public DashboardDto.JudgeDashboard getJudgeDashboard(UserDetailsImpl currentUser) {
		User judge = userService.findById(currentUser.getId());
		DashboardDto.JudgeDashboard dashboard = new DashboardDto.JudgeDashboard();

		List<Case> activeCases = caseRepository.findActiveCasesByJudgeOrderByPriority(judge);
		dashboard.setTotalActiveCases((long) activeCases.size());

		List<HearingSchedule> todayHearings = hearingRepository.findJudgeHearingsForDate(judge, LocalDate.now());
		dashboard.setHearingsTodayCount((long) todayHearings.size());

		long pendingAdjourns = activeCases.stream().mapToLong(c -> adjournmentRepository.findPendingByCase(c).size())
				.sum();
		dashboard.setPendingAdjournmentRequests(pendingAdjourns);
		dashboard.setAbuseAdjournmentFlags((long) adjournmentRepository.findByIsAbuseFlaggedTrue().size());

		LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
		dashboard.setDisposedThisMonth(caseRepository.countDisposedSince(monthStart));

		// Today's cause list (top 20 by priority)
		List<CaseDto.CaseSummary> causeList = activeCases.stream().limit(20).map(this::toCaseSummary)
				.collect(Collectors.toList());
		dashboard.setTodaysCauseList(causeList);

		List<CaseDto.CaseSummary> urgentCases = caseRepository.findUrgentActiveCases().stream()
				.filter(c -> judge.equals(c.getAssignedJudge())).map(this::toCaseSummary).collect(Collectors.toList());
		dashboard.setUrgentCases(urgentCases);
		dashboard.setCasesByStatus(caseService.getCaseStatusStats());
		dashboard.setAvgCaseAgeInDays(caseRepository.averagePendingDays());

		return dashboard;
	}

	public DashboardDto.AdminDashboard getAdminDashboard() {
		DashboardDto.AdminDashboard dashboard = new DashboardDto.AdminDashboard();

		long total = caseRepository.count();
		long active = caseRepository.countActiveCases();
//		long odrSettled = odrSessionRepository.countByStatus(com.nyayai.model.OdrSession.SessionStatus.SETTLED);
		long odrSettled = odrSessionRepository.countByStatus(SessionStatus.SETTLED);

		dashboard.setTotalCases(total);
		dashboard.setActiveCases(active);
		dashboard.setDisposedCases(total - active);
		dashboard.setOdrSettledCases(odrSettled);
		dashboard.setTriageRequestsToday((long) triageRepository.findAll(PageRequest.of(0, 1000)).stream()
				.filter(t -> t.getCreatedAt() != null && t.getCreatedAt().toLocalDate().equals(LocalDate.now()))
				.count());
		dashboard.setCasesByType(caseService.getCaseTypeStats());
		dashboard.setCasesByStatus(caseService.getCaseStatusStats());
		dashboard.setTotalUsers(userService.getTotalUsers());
		dashboard.setActiveMediators((long) userService.getAllMediators().size());
		dashboard.setTotalAdjournmentAbuses((long) adjournmentRepository.findByIsAbuseFlaggedTrue().size());
		dashboard.setAvgResolutionDays(caseRepository.averagePendingDays());

		if (total > 0) {
			dashboard.setCaseReductionPercentage(((double) (odrSettled) / total) * 100);
		} else {
			dashboard.setCaseReductionPercentage(0.0);
		}
		return dashboard;
	}

	public DashboardDto.CitizenDashboard getCitizenDashboard(UserDetailsImpl currentUser) {
		User user = userService.findById(currentUser.getId());
		DashboardDto.CitizenDashboard dashboard = new DashboardDto.CitizenDashboard();

		var myCasesPage = caseRepository.findByPetitioner(user, PageRequest.of(0, 5));
		dashboard.setMyCases(myCasesPage.getTotalElements());

		long pendingHearings = myCasesPage.stream()
				.filter(c -> c.getNextHearingDate() != null && !c.getNextHearingDate().isBefore(LocalDate.now()))
				.count();
		dashboard.setPendingHearings(pendingHearings);

		dashboard.setRecentCases(myCasesPage.stream().map(this::toCaseSummary).collect(Collectors.toList()));
		dashboard.setRecentNotifications(
				notificationService.getUserNotifications(currentUser, PageRequest.of(0, 5)).getContent());
		return dashboard;
	}

	public List<DashboardDto.CauseListEntry> generateCauseList(LocalDate date, UserDetailsImpl currentUser) {
		User judge = userService.findById(currentUser.getId());
		List<HearingSchedule> hearings = hearingRepository.findJudgeHearingsForDate(judge, date);

		AtomicInteger serial = new AtomicInteger(1);
		return hearings.stream().map(h -> {
			DashboardDto.CauseListEntry entry = new DashboardDto.CauseListEntry();
			entry.setSerialNumber(serial.getAndIncrement());
			entry.setCaseNumber(String.valueOf(h.getCourtCase().getCaseNumber()));
			entry.setCaseTitle(h.getCourtCase().getTitle());
			entry.setHearingTime(h.getHearingTime() != null ? h.getHearingTime().toString() : "TBD");
			entry.setStage(h.getHearingType() != null ? h.getHearingType().name() : "N/A");
			entry.setPriorityScore(h.getCourtCase().getPriorityScore());
			entry.setUrgencyFlag(Boolean.TRUE.equals(h.getCourtCase().getIsUrgent()) ? "🔴 URGENT" : "");
			return entry;
		}).collect(Collectors.toList());
	}

	private CaseDto.CaseSummary toCaseSummary(Case c) {
		CaseDto.CaseSummary s = new CaseDto.CaseSummary();
		s.setId(c.getId());
		s.setCaseNumber(String.valueOf(c.getCaseNumber()));
		s.setTitle(c.getTitle());
		s.setCaseType(c.getCaseType());
		s.setCaseStatus(c.getCaseStatus());
		s.setPriorityLevel(c.getPriorityLevel());
		s.setNextHearingDate(c.getNextHearingDate());
		s.setIsUrgent(c.getIsUrgent());
		s.setAdjournmentCount(c.getAdjournmentCount());
		return s;
	}
}
