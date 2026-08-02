package com.skillexchange.backend.dto.session;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateSessionRequest {

    @NotNull
    private Long requestId;

    @NotNull
    @Future(message = "Session must be scheduled in the future")
    private LocalDateTime scheduledAt;

    @NotNull
    private Integer durationMinutes;

    private String meetingLink;
}
