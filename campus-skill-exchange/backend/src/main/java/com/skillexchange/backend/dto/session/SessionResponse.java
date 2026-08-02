package com.skillexchange.backend.dto.session;

import com.skillexchange.backend.entity.enums.SessionStatus;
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
public class SessionResponse {

    private Long id;
    private Long requestId;
    private String skillName;
    private Long teacherId;
    private String teacherName;
    private Long learnerId;
    private String learnerName;
    private LocalDateTime scheduledAt;
    private Integer durationMinutes;
    private String meetingLink;
    private SessionStatus status;
    private String notes;
}
