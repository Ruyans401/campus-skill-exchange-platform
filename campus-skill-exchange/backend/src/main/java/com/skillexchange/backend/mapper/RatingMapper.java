package com.skillexchange.backend.mapper;

import com.skillexchange.backend.dto.rating.RatingResponse;
import com.skillexchange.backend.entity.Rating;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RatingMapper {

    @Mapping(target = "sessionId", source = "session.id")
    @Mapping(target = "raterId", source = "rater.id")
    @Mapping(target = "raterName", source = "rater.fullName")
    @Mapping(target = "rateeId", source = "ratee.id")
    @Mapping(target = "rateeName", source = "ratee.fullName")
    RatingResponse toResponse(Rating rating);
}
