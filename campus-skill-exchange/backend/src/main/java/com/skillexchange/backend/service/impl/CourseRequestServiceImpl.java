package com.skillexchange.backend.service.impl;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.request.CourseRequestResponse;
import com.skillexchange.backend.dto.request.CreateCourseRequestDto;
import com.skillexchange.backend.entity.CourseRequest;
import com.skillexchange.backend.entity.Skill;
import com.skillexchange.backend.entity.User;
import com.skillexchange.backend.entity.enums.AuditAction;
import com.skillexchange.backend.entity.enums.NotificationType;
import com.skillexchange.backend.entity.enums.RequestStatus;
import com.skillexchange.backend.exception.BadRequestException;
import com.skillexchange.backend.exception.DuplicateResourceException;
import com.skillexchange.backend.exception.ResourceNotFoundException;
import com.skillexchange.backend.exception.UnauthorizedActionException;
import com.skillexchange.backend.mapper.CourseRequestMapper;
import com.skillexchange.backend.repository.CourseRequestRepository;
import com.skillexchange.backend.repository.SkillRepository;
import com.skillexchange.backend.repository.UserRepository;
import com.skillexchange.backend.service.AuditLogService;
import com.skillexchange.backend.service.CourseRequestService;
import com.skillexchange.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseRequestServiceImpl implements CourseRequestService {

    private final CourseRequestRepository courseRequestRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final CourseRequestMapper courseRequestMapper;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public CourseRequestResponse create(Long requesterId, CreateCourseRequestDto request) {
        if (requesterId.equals(request.getTeacherId())) {
            throw new BadRequestException("You cannot send a request to yourself");
        }

        if (courseRequestRepository.existsByRequesterIdAndTeacherIdAndSkillIdAndStatus(
                requesterId, request.getTeacherId(), request.getSkillId(), RequestStatus.PENDING)) {
            throw new DuplicateResourceException("You already have a pending request for this skill with this teacher");
        }

        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", requesterId));
        User teacher = userRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getTeacherId()));
        Skill skill = skillRepository.findById(request.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", request.getSkillId()));

        CourseRequest courseRequest = CourseRequest.builder()
                .requester(requester)
                .teacher(teacher)
                .skill(skill)
                .message(request.getMessage())
                .status(RequestStatus.PENDING)
                .build();
        courseRequest = courseRequestRepository.save(courseRequest);

        notificationService.notify(
                teacher.getId(),
                "New skill exchange request",
                requester.getFullName() + " wants to learn " + skill.getName() + " from you",
                NotificationType.REQUEST_RECEIVED,
                "/requests/" + courseRequest.getId()
        );
        auditLogService.log(requesterId, AuditAction.REQUEST_CREATED,
                "Requested " + skill.getName() + " from user " + teacher.getId());

        return courseRequestMapper.toResponse(courseRequest);
    }

    @Override
    @Transactional
    public CourseRequestResponse updateStatus(Long userId, Long requestId, RequestStatus newStatus) {
        CourseRequest courseRequest = courseRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("CourseRequest", "id", requestId));

        boolean isTeacher = courseRequest.getTeacher().getId().equals(userId);
        boolean isRequester = courseRequest.getRequester().getId().equals(userId);

        if (!isTeacher && !isRequester) {
            throw new UnauthorizedActionException("You are not part of this request");
        }

        validateTransition(courseRequest.getStatus(), newStatus, isTeacher, isRequester);

        courseRequest.setStatus(newStatus);
        courseRequest = courseRequestRepository.save(courseRequest);

        Long notifyUserId = isTeacher ? courseRequest.getRequester().getId() : courseRequest.getTeacher().getId();
        NotificationType type = newStatus == RequestStatus.ACCEPTED
                ? NotificationType.REQUEST_ACCEPTED
                : NotificationType.REQUEST_REJECTED;
        notificationService.notify(
                notifyUserId,
                "Request update",
                "Your request for " + courseRequest.getSkill().getName() + " is now " + newStatus,
                type,
                "/requests/" + courseRequest.getId()
        );
        auditLogService.log(userId, AuditAction.REQUEST_UPDATED,
                "Request " + requestId + " transitioned to " + newStatus);

        return courseRequestMapper.toResponse(courseRequest);
    }

    private void validateTransition(RequestStatus current, RequestStatus target, boolean isTeacher, boolean isRequester) {
        if (current != RequestStatus.PENDING && (target == RequestStatus.ACCEPTED || target == RequestStatus.REJECTED)) {
            throw new BadRequestException("Only pending requests can be accepted or rejected");
        }
        if ((target == RequestStatus.ACCEPTED || target == RequestStatus.REJECTED) && !isTeacher) {
            throw new UnauthorizedActionException("Only the teacher can accept or reject a request");
        }
        if (target == RequestStatus.CANCELLED && !isRequester) {
            throw new UnauthorizedActionException("Only the requester can cancel a request");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CourseRequestResponse getById(Long userId, Long requestId) {
        CourseRequest courseRequest = courseRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("CourseRequest", "id", requestId));

        boolean isParticipant = courseRequest.getTeacher().getId().equals(userId)
                || courseRequest.getRequester().getId().equals(userId);
        if (!isParticipant) {
            throw new UnauthorizedActionException("You are not part of this request");
        }

        return courseRequestMapper.toResponse(courseRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CourseRequestResponse> listForUser(Long userId, Pageable pageable) {
        Page<CourseRequest> page = courseRequestRepository.findAllForUser(userId, pageable);
        return PageResponse.from(page.map(courseRequestMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CourseRequestResponse> listIncoming(Long teacherId, RequestStatus status, Pageable pageable) {
        Page<CourseRequest> page = status != null
                ? courseRequestRepository.findByTeacherIdAndStatus(teacherId, status, pageable)
                : courseRequestRepository.findByTeacherId(teacherId, pageable);
        return PageResponse.from(page.map(courseRequestMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CourseRequestResponse> listOutgoing(Long requesterId, RequestStatus status, Pageable pageable) {
        Page<CourseRequest> page = status != null
                ? courseRequestRepository.findByRequesterIdAndStatus(requesterId, status, pageable)
                : courseRequestRepository.findByRequesterId(requesterId, pageable);
        return PageResponse.from(page.map(courseRequestMapper::toResponse));
    }
}
