package com.skillexchange.backend.service.impl;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.user.StudentProfileResponse;
import com.skillexchange.backend.dto.user.UpdateStudentProfileRequest;
import com.skillexchange.backend.dto.user.UpdateUserRequest;
import com.skillexchange.backend.dto.user.UserResponse;
import com.skillexchange.backend.entity.StudentProfile;
import com.skillexchange.backend.entity.User;
import com.skillexchange.backend.entity.enums.AuditAction;
import com.skillexchange.backend.exception.ResourceNotFoundException;
import com.skillexchange.backend.mapper.UserMapper;
import com.skillexchange.backend.repository.StudentProfileRepository;
import com.skillexchange.backend.repository.UserRepository;
import com.skillexchange.backend.service.AuditLogService;
import com.skillexchange.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final UserMapper userMapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long userId) {
        User user = findUser(userId);
        return userMapper.toUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateUserRequest request) {
        User user = findUser(userId);

        if (StringUtils.hasText(request.getFullName())) {
            user.setFullName(request.getFullName());
        }
        if (StringUtils.hasText(request.getPhone())) {
            user.setPhone(request.getPhone());
        }
        if (StringUtils.hasText(request.getProfilePictureUrl())) {
            user.setProfilePictureUrl(request.getProfilePictureUrl());
        }

        user = userRepository.save(user);
        auditLogService.log(userId, AuditAction.PROFILE_UPDATED, "Basic account details updated");
        return userMapper.toUserResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentProfileResponse getStudentProfile(Long userId) {
        StudentProfile profile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("StudentProfile", "userId", userId));
        return userMapper.toStudentProfileResponse(profile);
    }

    @Override
    @Transactional
    public StudentProfileResponse updateStudentProfile(Long userId, UpdateStudentProfileRequest request) {
        StudentProfile profile = studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("StudentProfile", "userId", userId));

        if (StringUtils.hasText(request.getCollege())) {
            profile.setCollege(request.getCollege());
        }
        if (StringUtils.hasText(request.getDepartment())) {
            profile.setDepartment(request.getDepartment());
        }
        if (request.getYearOfStudy() != null) {
            profile.setYearOfStudy(request.getYearOfStudy());
        }
        if (StringUtils.hasText(request.getBio())) {
            profile.setBio(request.getBio());
        }
        if (StringUtils.hasText(request.getLinkedinUrl())) {
            profile.setLinkedinUrl(request.getLinkedinUrl());
        }
        if (StringUtils.hasText(request.getGithubUrl())) {
            profile.setGithubUrl(request.getGithubUrl());
        }

        profile = studentProfileRepository.save(profile);
        auditLogService.log(userId, AuditAction.PROFILE_UPDATED, "Student profile details updated");
        return userMapper.toStudentProfileResponse(profile);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> searchUsers(String keyword, Pageable pageable) {
        Page<User> page = userRepository.searchByKeyword(keyword, pageable);
        return PageResponse.from(page.map(userMapper::toUserResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> listAll(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        return PageResponse.from(page.map(userMapper::toUserResponse));
    }

    @Override
    @Transactional
    public void setActive(Long userId, boolean active) {
        User user = findUser(userId);
        user.setActive(active);
        userRepository.save(user);
        auditLogService.log(userId,
                active ? AuditAction.USER_ACTIVATED : AuditAction.USER_SUSPENDED,
                "Account " + (active ? "activated" : "suspended") + " by admin");
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }
}
