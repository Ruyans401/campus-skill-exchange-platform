package com.skillexchange.backend.controller;

import com.skillexchange.backend.dto.certificate.CertificateResponse;
import com.skillexchange.backend.dto.common.ApiResponse;
import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.security.CurrentUserId;
import com.skillexchange.backend.service.CertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/certificates")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;

    @PostMapping("/session/{sessionId}")
    public ResponseEntity<ApiResponse<CertificateResponse>> generate(
            @CurrentUserId Long userId, @PathVariable Long sessionId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Certificate issued", certificateService.generateForSession(userId, sessionId)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CertificateResponse>>> list(
            @CurrentUserId Long userId, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(certificateService.listForUser(userId, pageable)));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@CurrentUserId Long userId, @PathVariable Long id) {
        byte[] pdf = certificateService.downloadPdf(userId, id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=certificate-" + id + ".pdf")
                .body(pdf);
    }
}
