package com.skillexchange.backend.mapper;

import com.skillexchange.backend.dto.certificate.CertificateResponse;
import com.skillexchange.backend.entity.Certificate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CertificateMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userFullName", source = "user.fullName")
    @Mapping(target = "sessionId", source = "session.id")
    @Mapping(target = "skillName", source = "session.courseRequest.skill.name")
    CertificateResponse toResponse(Certificate certificate);
}
