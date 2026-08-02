package com.skillexchange.backend.controller;

import com.skillexchange.backend.dto.common.ApiResponse;
import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.user.StudentProfileResponse;
import com.skillexchange.backend.dto.user.UpdateStudentProfileRequest;
import com.skillexchange.backend.dto.user.UpdateUserRequest;
import com.skillexchange.backend.dto.user.UserResponse;
import com.skillexchange.backend.security.CurrentUserId;
import com.skillexchange.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMe(@CurrentUserId Long userId) {
        return ResponseEntity.ok(ApiResponse.success(userService.getById(userId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getById(id)));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateMe(@CurrentUserId Long userId,
                                                                @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated", userService.updateProfile(userId, request)));
    }

    @GetMapping("/me/profile")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> getMyProfile(@CurrentUserId Long userId) {
        return ResponseEntity.ok(ApiResponse.success(userService.getStudentProfile(userId)));
    }

    @GetMapping("/{id}/profile")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> getProfile(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getStudentProfile(id)));
    }

    @PutMapping("/me/profile")
    public ResponseEntity<ApiResponse<StudentProfileResponse>> updateMyProfile(
            @CurrentUserId Long userId, @Valid @RequestBody UpdateStudentProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated", userService.updateStudentProfile(userId, request)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> search(
            @RequestParam String keyword, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(userService.searchUsers(keyword, pageable)));
    }

    @GetMapping
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> listAll(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(userService.listAll(pageable)));
    }

    @PatchMapping("/{id}/status")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> setActive(@PathVariable Long id, @RequestParam boolean active) {
        userService.setActive(id, active);
        return ResponseEntity.ok(ApiResponse.success("User status updated", null));
    }
}
