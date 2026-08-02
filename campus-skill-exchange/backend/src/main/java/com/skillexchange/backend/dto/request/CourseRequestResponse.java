package com.skillexchange.backend.dto.request;

import com.skillexchange.backend.entity.enums.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseRequestResponse {

    private Long id;
    private Long requesterId;
    private String requesterName;
    private Long teacherId;
    private String teacherName;
    private Long skillId;
    private String skillName;
    private String message;
    private RequestStatus status;
    private LocalDateTime createdAt;
}
