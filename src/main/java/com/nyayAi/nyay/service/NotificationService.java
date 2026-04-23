package com.nyayAi.nyay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nyayAi.nyay.dto.NotificationDto;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.entity.Adjournment;
import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.HearingSchedule;
import com.nyayAi.nyay.entity.Notification;
import com.nyayAi.nyay.entity.OdrSession;
import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.repository.NotificationRepository;

@Service
@Transactional
public class NotificationService {

    @Autowired private NotificationRepository notificationRepository;
    @Autowired private UserService userService;

    @Async
    public void sendCaseCreatedNotification(Case courtCase) {
        if (courtCase.getPetitioner() == null) return;
        createNotification(
            courtCase.getPetitioner(),
            courtCase,
            "Case Filed Successfully",
            "Your case " + courtCase.getCaseNumber() + " has been filed. AI Recommendation: " + courtCase.getAiRecommendation(),
            Notification.NotificationType.CASE_UPDATE
        );
    }

    @Async
    public void sendCaseUpdatedNotification(Case courtCase) {
        if (courtCase.getPetitioner() == null) return;
        createNotification(
            courtCase.getPetitioner(),
            courtCase,
            "Case Status Updated",
            "Case " + courtCase.getCaseNumber() + " status: " + courtCase.getCaseStatus(),
            Notification.NotificationType.CASE_UPDATE
        );
    }

    @Async
    public void sendAdjournmentAbuseAlert(Case courtCase, Adjournment adjournment) {
        if (courtCase.getAssignedJudge() == null) return;
        createNotification(
            courtCase.getAssignedJudge(),
            courtCase,
            "⚠️ Adjournment Abuse Detected",
            "Case " + courtCase.getCaseNumber() + " has exceeded the maximum adjournment limit (" +
                courtCase.getMaxAdjournments() + "). Immediate review required.",
            Notification.NotificationType.ADJOURNMENT_ALERT
        );
    }

    @Async
    public void sendOdrInvitation(Case courtCase, OdrSession session) {
        String message = "You have been invited to an Online Dispute Resolution session for case " +
                courtCase.getCaseNumber() + ". Session link: " + session.getSessionLink();
        if (courtCase.getPetitioner() != null) {
            createNotification(courtCase.getPetitioner(), courtCase, "ODR Session Initiated", message,
                    Notification.NotificationType.ODR_INVITATION);
        }
        if (courtCase.getRespondent() != null) {
            createNotification(courtCase.getRespondent(), courtCase, "ODR Session Invitation", message,
                    Notification.NotificationType.ODR_INVITATION);
        }
    }

    @Async
    public void sendHearingReminder(HearingSchedule hearing) {
        Case courtCase = hearing.getCourtCase();
        String message = "Reminder: Hearing for case " + courtCase.getCaseNumber() +
                " on " + hearing.getHearingDate() + " at " + hearing.getHearingTime() +
                " in " + hearing.getCourtRoom();
        if (courtCase.getPetitioner() != null) {
            createNotification(courtCase.getPetitioner(), courtCase, "Hearing Reminder", message,
                    Notification.NotificationType.HEARING_REMINDER);
        }
        if (courtCase.getRespondent() != null) {
            createNotification(courtCase.getRespondent(), courtCase, "Hearing Reminder", message,
                    Notification.NotificationType.HEARING_REMINDER);
        }
        hearing.setReminderSent(true);
    }

    private void createNotification(User user, Case courtCase, String title,
                                     String message, Notification.NotificationType type) {
        Notification notification = Notification.builder()
                .user(user)
                .courtCase(courtCase)
                .title(title)
                .message(message)
                .notificationType(type)
                .build();
        notificationRepository.save(notification);
    }

    public Page<NotificationDto.NotificationResponse> getUserNotifications(
            UserDetailsImpl currentUser, Pageable pageable) {
        User user = userService.findById(currentUser.getId());
        return notificationRepository.findByUserOrderByCreatedAtDesc(user, pageable)
                .map(this::toResponse);
    }

    public long getUnreadCount(UserDetailsImpl currentUser) {
        User user = userService.findById(currentUser.getId());
        return notificationRepository.countByUserAndIsReadFalse(user);
    }

    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setIsRead(true);
            notificationRepository.save(n);
        });
    }

    public void markAllAsRead(UserDetailsImpl currentUser) {
        User user = userService.findById(currentUser.getId());
        notificationRepository.findByUserOrderByCreatedAtDesc(user, Pageable.unpaged())
                .forEach(n -> { n.setIsRead(true); notificationRepository.save(n); });
    }

    private NotificationDto.NotificationResponse toResponse(Notification n) {
        NotificationDto.NotificationResponse res = new NotificationDto.NotificationResponse();
        res.setId(n.getId());
        res.setTitle(n.getTitle());
        res.setMessage(n.getMessage());
        res.setNotificationType(n.getNotificationType());
        res.setIsRead(n.getIsRead());
        res.setCreatedAt(n.getCreatedAt());
        if (n.getCourtCase() != null) {
            res.setCaseId(n.getCourtCase().getId());
            res.setCaseNumber(String.valueOf(n.getCourtCase().getCaseNumber()));
        }
        return res;
    }
}
