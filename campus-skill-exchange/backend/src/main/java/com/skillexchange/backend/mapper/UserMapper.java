package com.skillexchange.backend.mapper;

import com.skillexchange.backend.dto.user.StudentProfileResponse;
import com.skillexchange.backend.dto.user.UserResponse;
import com.skillexchange.backend.entity.StudentProfile;
import com.skillexchange.backend.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    UserResponse toUserResponse(User user);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "fullName", source = "user.fullName")
    StudentProfileResponse toStudentProfileResponse(StudentProfile profile);
}
