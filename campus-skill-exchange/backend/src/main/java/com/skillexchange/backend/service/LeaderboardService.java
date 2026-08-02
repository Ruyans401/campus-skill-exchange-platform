package com.skillexchange.backend.service;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.leaderboard.LeaderboardResponse;
import org.springframework.data.domain.Pageable;

public interface LeaderboardService {

    void awardPointsForCompletedSession(Long teacherId, Long learnerId);

    void updateAverageRating(Long userId);

    PageResponse<LeaderboardResponse> getTopLeaderboard(Pageable pageable);

    LeaderboardResponse getForUser(Long userId);

    void recomputeRanks();
}
