package com.skillexchange.backend.service;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.user.StudentProfileResponse;
import com.skillexchange.backend.dto.user.UpdateStudentProfileRequest;
import com.skillexchange.backend.dto.user.UpdateUserRequest;
import com.skillexchange.backend.dto.user.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse getById(Long userId);

    UserResponse updateProfile(Long userId, UpdateUserRequest request);

    StudentProfileResponse getStudentProfile(Long userId);

    StudentProfileResponse updateStudentProfile(Long userId, UpdateStudentProfileRequest request);

    PageResponse<UserResponse> searchUsers(String keyword, Pageable pageable);

    PageResponse<UserResponse> listAll(Pageable pageable);

    void setActive(Long userId, boolean active);
}
