package com.skillexchange.backend.repository;

import com.skillexchange.backend.entity.Certificate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    Page<Certificate> findByUserId(Long userId, Pageable pageable);

    Optional<Certificate> findByCertificateCode(String certificateCode);

    boolean existsByUserIdAndSessionId(Long userId, Long sessionId);
}
