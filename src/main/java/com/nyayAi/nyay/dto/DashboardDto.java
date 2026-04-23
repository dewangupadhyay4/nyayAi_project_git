package com.nyayAi.nyay.dto;

import java.util.List;
import java.util.Map;

import lombok.Data;

public class DashboardDto {
	
	@Data
    public static class JudgeDashboard {
        private Long totalActiveCases;
        private Long hearingsTodayCount;
        private Long pendingAdjournmentRequests;
        private Long abuseAdjournmentFlags;
        private Long disposedThisMonth;
        private List<CaseDto.CaseSummary> todaysCauseList;
        private List<CaseDto.CaseSummary> urgentCases;
        private Map<String, Long> casesByStatus;
        private Double avgCaseAgeInDays;
    }
 
    @Data
    public static class AdminDashboard {
        private Long totalCases;
        private Long activeCases;
        private Long disposedCases;
        private Long odrSettledCases;
        private Long triageRequestsToday;
        private Long pendingFilings;
        private Double caseReductionPercentage;
        private Map<String, Long> casesByType;
        private Map<String, Long> casesByStatus;
        private Map<String, Long> casesByMonth;
        private Long totalUsers;
        private Long activeMediators;
        private Long totalAdjournmentAbuses;
        private Double avgResolutionDays;
    }
 
    @Data
    public static class CitizenDashboard {
        private Long myCases;
        private Long pendingHearings;
        private Long odrSessions;
        private List<CaseDto.CaseSummary> recentCases;
        private List<NotificationDto.NotificationResponse> recentNotifications;
    }
 
    @Data
    public static class CauseListEntry {
        private Integer serialNumber;
        private String caseNumber;
        private String caseTitle;
        private String parties;
        private String hearingTime;
        private String stage;
        private Integer priorityScore;
        private String urgencyFlag;
    }

}
