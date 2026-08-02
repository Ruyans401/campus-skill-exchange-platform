package com.skillexchange.backend.service.impl;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.rating.CreateRatingRequest;
import com.skillexchange.backend.dto.rating.RatingResponse;
import com.skillexchange.backend.entity.Rating;
import com.skillexchange.backend.entity.Session;
import com.skillexchange.backend.entity.User;
import com.skillexchange.backend.entity.enums.AuditAction;
import com.skillexchange.backend.entity.enums.NotificationType;
import com.skillexchange.backend.entity.enums.SessionStatus;
import com.skillexchange.backend.exception.BadRequestException;
import com.skillexchange.backend.exception.DuplicateResourceException;
import com.skillexchange.backend.exception.ResourceNotFoundException;
import com.skillexchange.backend.exception.UnauthorizedActionException;
import com.skillexchange.backend.mapper.RatingMapper;
import com.skillexchange.backend.repository.RatingRepository;
import com.skillexchange.backend.repository.SessionRepository;
import com.skillexchange.backend.repository.UserRepository;
import com.skillexchange.backend.service.AuditLogService;
import com.skillexchange.backend.service.LeaderboardService;
import com.skillexchange.backend.service.NotificationService;
import com.skillexchange.backend.service.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final RatingMapper ratingMapper;
    private final NotificationService notificationService;
    private final LeaderboardService leaderboardService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public RatingResponse create(Long raterId, CreateRatingRequest request) {
        Session session = sessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Session", "id", request.getSessionId()));

        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new BadRequestException("You can only rate completed sessions");
        }

        Long teacherId = session.getCourseRequest().getTeacher().getId();
        Long requesterId = session.getCourseRequest().getRequester().getId();
        boolean raterIsParticipant = raterId.equals(teacherId) || raterId.equals(requesterId);
        boolean rateeIsParticipant = request.getRateeId().equals(teacherId) || request.getRateeId().equals(requesterId);

        if (!raterIsParticipant || !rateeIsParticipant || raterId.equals(request.getRateeId())) {
            throw new UnauthorizedActionException("Ratings can only be exchanged between the two session participants");
        }

        if (ratingRepository.existsBySessionIdAndRaterId(request.getSessionId(), raterId)) {
            throw new DuplicateResourceException("You have already rated this session");
        }

        User rater = userRepository.getReferenceById(raterId);
        User ratee = userRepository.findById(request.getRateeId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getRateeId()));

        Rating rating = Rating.builder()
                .session(session)
                .rater(rater)
                .ratee(ratee)
                .score(request.getScore())
                .review(request.getReview())
                .build();
        rating = ratingRepository.save(rating);

        leaderboardService.updateAverageRating(ratee.getId());

        notificationService.notify(
                ratee.getId(),
                "You received a new rating",
                "You were rated " + request.getScore() + "/5 for a recent session",
                NotificationType.NEW_RATING,
                "/sessions/" + session.getId()
        );
        auditLogService.log(raterId, AuditAction.RATING_SUBMITTED,
                "Rated user " + ratee.getId() + " with score " + request.getScore());

        return ratingMapper.toResponse(rating);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RatingResponse> listForUser(Long userId, Pageable pageable) {
        Page<Rating> page = ratingRepository.findByRateeId(userId, pageable);
        return PageResponse.from(page.map(ratingMapper::toResponse));
    }
}
