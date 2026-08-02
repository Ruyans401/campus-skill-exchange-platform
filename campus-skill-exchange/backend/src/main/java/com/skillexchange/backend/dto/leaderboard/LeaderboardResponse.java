package com.skillexchange.backend.dto.leaderboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaderboardResponse {

    private Long userId;
    private String userFullName;
    private String profilePictureUrl;
    private Integer points;
    private Integer sessionsCompleted;
    private Double averageRating;
    private Integer rankPosition;
}
