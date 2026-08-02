package com.skillexchange.backend.mapper;

import com.skillexchange.backend.dto.session.SessionResponse;
import com.skillexchange.backend.entity.Session;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SessionMapper {

    @Mapping(target = "requestId", source = "courseRequest.id")
    @Mapping(target = "skillName", source = "courseRequest.skill.name")
    @Mapping(target = "teacherId", source = "courseRequest.teacher.id")
    @Mapping(target = "teacherName", source = "courseRequest.teacher.fullName")
    @Mapping(target = "learnerId", source = "courseRequest.requester.id")
    @Mapping(target = "learnerName", source = "courseRequest.requester.fullName")
    SessionResponse toResponse(Session session);
}
