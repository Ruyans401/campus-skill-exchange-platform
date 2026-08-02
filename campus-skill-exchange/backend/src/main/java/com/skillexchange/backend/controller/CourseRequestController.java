package com.skillexchange.backend.controller;

import com.skillexchange.backend.dto.common.ApiResponse;
import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.request.CourseRequestResponse;
import com.skillexchange.backend.dto.request.CreateCourseRequestDto;
import com.skillexchange.backend.dto.request.UpdateRequestStatusDto;
import com.skillexchange.backend.entity.enums.RequestStatus;
import com.skillexchange.backend.security.CurrentUserId;
import com.skillexchange.backend.service.CourseRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/requests")
@RequiredArgsConstructor
public class CourseRequestController {

    private final CourseRequestService courseRequestService;

    @PostMapping
    public ResponseEntity<ApiResponse<CourseRequestResponse>> create(
            @CurrentUserId Long userId, @Valid @RequestBody CreateCourseRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Request sent", courseRequestService.create(userId, request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseRequestResponse>> getById(@CurrentUserId Long userId, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(courseRequestService.getById(userId, id)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<CourseRequestResponse>> updateStatus(
            @CurrentUserId Long userId, @PathVariable Long id, @Valid @RequestBody UpdateRequestStatusDto request) {
        return ResponseEntity.ok(ApiResponse.success(
                courseRequestService.updateStatus(userId, id, request.getStatus())));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CourseRequestResponse>>> listAllForUser(
            @CurrentUserId Long userId, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(courseRequestService.listForUser(userId, pageable)));
    }

    @GetMapping("/incoming")
    public ResponseEntity<ApiResponse<PageResponse<CourseRequestResponse>>> incoming(
            @CurrentUserId Long userId, @RequestParam(required = false) RequestStatus status, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(courseRequestService.listIncoming(userId, status, pageable)));
    }

    @GetMapping("/outgoing")
    public ResponseEntity<ApiResponse<PageResponse<CourseRequestResponse>>> outgoing(
            @CurrentUserId Long userId, @RequestParam(required = false) RequestStatus status, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(courseRequestService.listOutgoing(userId, status, pageable)));
    }
}
