package com.skillexchange.backend.service.impl;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.leaderboard.LeaderboardResponse;
import com.skillexchange.backend.entity.Leaderboard;
import com.skillexchange.backend.entity.User;
import com.skillexchange.backend.mapper.LeaderboardMapper;
import com.skillexchange.backend.repository.LeaderboardRepository;
import com.skillexchange.backend.repository.RatingRepository;
import com.skillexchange.backend.repository.UserRepository;
import com.skillexchange.backend.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private static final int POINTS_PER_SESSION_TEACHER = 15;
    private static final int POINTS_PER_SESSION_LEARNER = 5;

    private final LeaderboardRepository leaderboardRepository;
    private final RatingRepository ratingRepository;
    private final UserRepository userRepository;
    private final LeaderboardMapper leaderboardMapper;

    @Override
    @Transactional
    public void awardPointsForCompletedSession(Long teacherId, Long learnerId) {
        addPoints(teacherId, POINTS_PER_SESSION_TEACHER);
        addPoints(learnerId, POINTS_PER_SESSION_LEARNER);
    }

    private void addPoints(Long userId, int points) {
        Leaderboard entry = leaderboardRepository.findByUserId(userId)
                .orElseGet(() -> Leaderboard.builder()
                        .user(userRepository.getReferenceById(userId))
                        .points(0)
                        .sessionsCompleted(0)
                        .build());
        entry.setPoints(entry.getPoints() + points);
        entry.setSessionsCompleted(entry.getSessionsCompleted() + 1);
        leaderboardRepository.save(entry);
    }

    @Override
    @Transactional
    public void updateAverageRating(Long userId) {
        Double avg = ratingRepository.findAverageScoreForUser(userId);
        Leaderboard entry = leaderboardRepository.findByUserId(userId)
                .orElseGet(() -> Leaderboard.builder()
                        .user(userRepository.getReferenceById(userId))
                        .points(0)
                        .sessionsCompleted(0)
                        .build());
        entry.setAverageRating(avg);
        leaderboardRepository.save(entry);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LeaderboardResponse> getTopLeaderboard(Pageable pageable) {
        Page<Leaderboard> page = leaderboardRepository.findAllByOrderByPointsDesc(pageable);
        return PageResponse.from(page.map(leaderboardMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public LeaderboardResponse getForUser(Long userId) {
        return leaderboardRepository.findByUserId(userId)
                .map(leaderboardMapper::toResponse)
                .orElse(LeaderboardResponse.builder()
                        .userId(userId)
                        .points(0)
                        .sessionsCompleted(0)
                        .build());
    }

    @Override
    @Transactional
    public void recomputeRanks() {
        List<Leaderboard> all = leaderboardRepository.findAllByOrderByPointsDesc(
                PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.DESC, "points"))).getContent();
        int rank = 1;
        for (Leaderboard entry : all) {
            entry.setRankPosition(rank++);
        }
        leaderboardRepository.saveAll(all);
    }
}
