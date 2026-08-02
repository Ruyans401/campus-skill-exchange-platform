package com.skillexchange.backend.dto.session;

import com.skillexchange.backend.entity.enums.SessionStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSessionRequest {

    private LocalDateTime scheduledAt;
    private Integer durationMinutes;
    private String meetingLink;
    private SessionStatus status;
    private String notes;
}
