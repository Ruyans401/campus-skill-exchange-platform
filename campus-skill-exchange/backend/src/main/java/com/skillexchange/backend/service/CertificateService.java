package com.skillexchange.backend.service;

import com.skillexchange.backend.dto.certificate.CertificateResponse;
import com.skillexchange.backend.dto.common.PageResponse;
import org.springframework.data.domain.Pageable;

public interface CertificateService {

    CertificateResponse generateForSession(Long userId, Long sessionId);

    PageResponse<CertificateResponse> listForUser(Long userId, Pageable pageable);

    byte[] downloadPdf(Long userId, Long certificateId);
}
