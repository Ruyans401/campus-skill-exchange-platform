package com.skillexchange.backend.service;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.request.CourseRequestResponse;
import com.skillexchange.backend.dto.request.CreateCourseRequestDto;
import com.skillexchange.backend.entity.enums.RequestStatus;
import org.springframework.data.domain.Pageable;

public interface CourseRequestService {

    CourseRequestResponse create(Long requesterId, CreateCourseRequestDto request);

    CourseRequestResponse updateStatus(Long userId, Long requestId, RequestStatus newStatus);

    CourseRequestResponse getById(Long userId, Long requestId);

    PageResponse<CourseRequestResponse> listForUser(Long userId, Pageable pageable);

    PageResponse<CourseRequestResponse> listIncoming(Long teacherId, RequestStatus status, Pageable pageable);

    PageResponse<CourseRequestResponse> listOutgoing(Long requesterId, RequestStatus status, Pageable pageable);
}
