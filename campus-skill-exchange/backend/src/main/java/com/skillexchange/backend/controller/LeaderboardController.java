package com.skillexchange.backend.controller;

import com.skillexchange.backend.dto.common.ApiResponse;
import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.leaderboard.LeaderboardResponse;
import com.skillexchange.backend.security.CurrentUserId;
import com.skillexchange.backend.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LeaderboardResponse>>> top(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(leaderboardService.getTopLeaderboard(pageable)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<LeaderboardResponse>> mine(@CurrentUserId Long userId) {
        return ResponseEntity.ok(ApiResponse.success(leaderboardService.getForUser(userId)));
    }
}
