package com.skillexchange.backend.service;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.rating.CreateRatingRequest;
import com.skillexchange.backend.dto.rating.RatingResponse;
import org.springframework.data.domain.Pageable;

public interface RatingService {

    RatingResponse create(Long raterId, CreateRatingRequest request);

    PageResponse<RatingResponse> listForUser(Long userId, Pageable pageable);
}
