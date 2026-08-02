package com.skillexchange.backend.dto.rating;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RatingResponse {

    private Long id;
    private Long sessionId;
    private Long raterId;
    private String raterName;
    private Long rateeId;
    private String rateeName;
    private Integer score;
    private String review;
    private LocalDateTime createdAt;
}
