package com.skillexchange.backend.mapper;

import com.skillexchange.backend.dto.leaderboard.LeaderboardResponse;
import com.skillexchange.backend.entity.Leaderboard;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LeaderboardMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userFullName", source = "user.fullName")
    @Mapping(target = "profilePictureUrl", source = "user.profilePictureUrl")
    LeaderboardResponse toResponse(Leaderboard leaderboard);
}
