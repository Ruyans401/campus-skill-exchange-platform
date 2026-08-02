package com.skillexchange.backend.dto.common;

import com.skillexchange.backend.entity.enums.AuditAction;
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
public class AuditLogResponse {

    private Long id;
    private Long userId;
    private String userFullName;
    private AuditAction action;
    private String details;
    private LocalDateTime createdAt;
}
