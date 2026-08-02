package com.skillexchange.backend.config;

import com.skillexchange.backend.entity.Session;
import com.skillexchange.backend.entity.enums.NotificationType;
import com.skillexchange.backend.entity.enums.SessionStatus;
import com.skillexchange.backend.repository.SessionRepository;
import com.skillexchange.backend.service.LeaderboardService;
import com.skillexchange.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduledTasks {

    private final LeaderboardService leaderboardService;
    private final SessionRepository sessionRepository;
    private final NotificationService notificationService;

    /** Recompute leaderboard ranks every hour. */
    @Scheduled(fixedRate = 60 * 60 * 1000)
    public void recomputeLeaderboardRanks() {
        log.info("Recomputing leaderboard ranks");
        leaderboardService.recomputeRanks();
    }

    /** Every 15 minutes, remind participants of sessions starting in the next hour. */
    @Scheduled(fixedRate = 15 * 60 * 1000)
    public void sendUpcomingSessionReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Session> upcoming = sessionRepository.findByStatusAndScheduledAtBetween(
                SessionStatus.SCHEDULED, now, now.plusHours(1));

        for (Session session : upcoming) {
            String skillName = session.getCourseRequest().getSkill().getName();
            notificationService.notify(
                    session.getCourseRequest().getTeacher().getId(),
                    "Upcoming session reminder",
                    "Your session on " + skillName + " starts soon",
                    NotificationType.SESSION_REMINDER,
                    "/sessions/" + session.getId()
            );
            notificationService.notify(
                    session.getCourseRequest().getRequester().getId(),
                    "Upcoming session reminder",
                    "Your session on " + skillName + " starts soon",
                    NotificationType.SESSION_REMINDER,
                    "/sessions/" + session.getId()
            );
        }
    }
}
