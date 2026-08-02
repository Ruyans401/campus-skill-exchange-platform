package com.skillexchange.backend.service.impl;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.session.CreateSessionRequest;
import com.skillexchange.backend.dto.session.SessionResponse;
import com.skillexchange.backend.dto.session.UpdateSessionRequest;
import com.skillexchange.backend.entity.CourseRequest;
import com.skillexchange.backend.entity.Session;
import com.skillexchange.backend.entity.enums.AuditAction;
import com.skillexchange.backend.entity.enums.NotificationType;
import com.skillexchange.backend.entity.enums.RequestStatus;
import com.skillexchange.backend.entity.enums.SessionStatus;
import com.skillexchange.backend.exception.BadRequestException;
import com.skillexchange.backend.exception.DuplicateResourceException;
import com.skillexchange.backend.exception.ResourceNotFoundException;
import com.skillexchange.backend.exception.UnauthorizedActionException;
import com.skillexchange.backend.mapper.SessionMapper;
import com.skillexchange.backend.repository.CourseRequestRepository;
import com.skillexchange.backend.repository.SessionRepository;
import com.skillexchange.backend.service.AuditLogService;
import com.skillexchange.backend.service.LeaderboardService;
import com.skillexchange.backend.service.NotificationService;
import com.skillexchange.backend.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {

    private final SessionRepository sessionRepository;
    private final CourseRequestRepository courseRequestRepository;
    private final SessionMapper sessionMapper;
    private final NotificationService notificationService;
    private final LeaderboardService leaderboardService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public SessionResponse schedule(Long userId, CreateSessionRequest request) {
        CourseRequest courseRequest = courseRequestRepository.findById(request.getRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("CourseRequest", "id", request.getRequestId()));

        if (!courseRequest.getTeacher().getId().equals(userId)) {
            throw new UnauthorizedActionException("Only the teacher can schedule the session");
        }
        if (courseRequest.getStatus() != RequestStatus.ACCEPTED) {
            throw new BadRequestException("The request must be accepted before scheduling a session");
        }
        if (sessionRepository.findByCourseRequestId(courseRequest.getId()).isPresent()) {
            throw new DuplicateResourceException("A session already exists for this request");
        }

        Session session = Session.builder()
                .courseRequest(courseRequest)
                .scheduledAt(request.getScheduledAt())
                .durationMinutes(request.getDurationMinutes())
                .meetingLink(request.getMeetingLink())
                .status(SessionStatus.SCHEDULED)
                .build();
        session = sessionRepository.save(session);

        notificationService.notify(
                courseRequest.getRequester().getId(),
                "Session scheduled",
                "Your session on " + courseRequest.getSkill().getName() + " is scheduled",
                NotificationType.SESSION_SCHEDULED,
                "/sessions/" + session.getId()
        );
        auditLogService.log(userId, AuditAction.SESSION_CREATED, "Scheduled session for request " + courseRequest.getId());

        return sessionMapper.toResponse(session);
    }

    @Override
    @Transactional
    public SessionResponse update(Long userId, Long sessionId, UpdateSessionRequest request) {
        Session session = findSessionForParticipant(userId, sessionId);

        if (request.getScheduledAt() != null) {
            session.setScheduledAt(request.getScheduledAt());
        }
        if (request.getDurationMinutes() != null) {
            session.setDurationMinutes(request.getDurationMinutes());
        }
        if (StringUtils.hasText(request.getMeetingLink())) {
            session.setMeetingLink(request.getMeetingLink());
        }
        if (StringUtils.hasText(request.getNotes())) {
            session.setNotes(request.getNotes());
        }
        if (request.getStatus() != null) {
            session.setStatus(request.getStatus());
        }

        session = sessionRepository.save(session);
        auditLogService.log(userId, AuditAction.SESSION_UPDATED, "Updated session " + sessionId);
        return sessionMapper.toResponse(session);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionResponse getById(Long userId, Long sessionId) {
        return sessionMapper.toResponse(findSessionForParticipant(userId, sessionId));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SessionResponse> listForUser(Long userId, Pageable pageable) {
        Page<Session> page = sessionRepository.findAllForUser(userId, pageable);
        return PageResponse.from(page.map(sessionMapper::toResponse));
    }

    @Override
    @Transactional
    public SessionResponse markCompleted(Long userId, Long sessionId) {
        Session session = findSessionForParticipant(userId, sessionId);

        if (session.getStatus() == SessionStatus.COMPLETED) {
            throw new BadRequestException("Session is already marked completed");
        }

        session.setStatus(SessionStatus.COMPLETED);
        session = sessionRepository.save(session);

        Long teacherId = session.getCourseRequest().getTeacher().getId();
        Long learnerId = session.getCourseRequest().getRequester().getId();
        leaderboardService.awardPointsForCompletedSession(teacherId, learnerId);

        Long otherParty = userId.equals(teacherId) ? learnerId : teacherId;
        notificationService.notify(
                otherParty,
                "Session completed",
                "Your session on " + session.getCourseRequest().getSkill().getName() + " was marked completed",
                NotificationType.SESSION_SCHEDULED,
                "/sessions/" + session.getId()
        );

        return sessionMapper.toResponse(session);
    }

    @Override
    @Transactional
    public SessionResponse cancel(Long userId, Long sessionId) {
        Session session = findSessionForParticipant(userId, sessionId);
        session.setStatus(SessionStatus.CANCELLED);
        session = sessionRepository.save(session);

        Long teacherId = session.getCourseRequest().getTeacher().getId();
        Long learnerId = session.getCourseRequest().getRequester().getId();
        Long otherParty = userId.equals(teacherId) ? learnerId : teacherId;

        notificationService.notify(
                otherParty,
                "Session cancelled",
                "Your session on " + session.getCourseRequest().getSkill().getName() + " was cancelled",
                NotificationType.SESSION_CANCELLED,
                "/sessions/" + session.getId()
        );

        return sessionMapper.toResponse(session);
    }

    private Session findSessionForParticipant(Long userId, Long sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", "id", sessionId));

        boolean isParticipant = session.getCourseRequest().getTeacher().getId().equals(userId)
                || session.getCourseRequest().getRequester().getId().equals(userId);
        if (!isParticipant) {
            throw new UnauthorizedActionException("You are not part of this session");
        }
        return session;
    }
}
