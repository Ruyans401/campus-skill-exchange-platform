package com.skillexchange.backend.controller;

import com.skillexchange.backend.dto.common.ApiResponse;
import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.rating.CreateRatingRequest;
import com.skillexchange.backend.dto.rating.RatingResponse;
import com.skillexchange.backend.security.CurrentUserId;
import com.skillexchange.backend.service.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping
    public ResponseEntity<ApiResponse<RatingResponse>> create(
            @CurrentUserId Long userId, @Valid @RequestBody CreateRatingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(ratingService.create(userId, request)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<PageResponse<RatingResponse>>> listForUser(
            @PathVariable Long userId, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(ratingService.listForUser(userId, pageable)));
    }
}
