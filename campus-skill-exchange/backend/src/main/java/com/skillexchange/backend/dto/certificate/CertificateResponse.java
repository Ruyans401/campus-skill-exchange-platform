package com.skillexchange.backend.dto.certificate;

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
public class CertificateResponse {

    private Long id;
    private Long userId;
    private String userFullName;
    private Long sessionId;
    private String skillName;
    private String certificateCode;
    private String certificateUrl;
    private LocalDateTime issuedAt;
}
