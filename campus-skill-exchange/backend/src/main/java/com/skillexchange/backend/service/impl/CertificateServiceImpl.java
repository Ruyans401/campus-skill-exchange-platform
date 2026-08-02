package com.skillexchange.backend.service.impl;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfWriter;
import com.skillexchange.backend.dto.certificate.CertificateResponse;
import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.entity.Certificate;
import com.skillexchange.backend.entity.Session;
import com.skillexchange.backend.entity.User;
import com.skillexchange.backend.entity.enums.AuditAction;
import com.skillexchange.backend.entity.enums.SessionStatus;
import com.skillexchange.backend.exception.BadRequestException;
import com.skillexchange.backend.exception.DuplicateResourceException;
import com.skillexchange.backend.exception.ResourceNotFoundException;
import com.skillexchange.backend.exception.UnauthorizedActionException;
import com.skillexchange.backend.mapper.CertificateMapper;
import com.skillexchange.backend.repository.CertificateRepository;
import com.skillexchange.backend.repository.SessionRepository;
import com.skillexchange.backend.repository.UserRepository;
import com.skillexchange.backend.service.AuditLogService;
import com.skillexchange.backend.service.CertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CertificateServiceImpl implements CertificateService {

    private final CertificateRepository certificateRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final CertificateMapper certificateMapper;
    private final AuditLogService auditLogService;

    @Value("${app.certificate.storage-path}")
    private String storagePath;

    @Override
    @Transactional
    public CertificateResponse generateForSession(Long userId, Long sessionId) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session", "id", sessionId));

        if (session.getStatus() != SessionStatus.COMPLETED) {
            throw new BadRequestException("Certificates can only be issued for completed sessions");
        }

        boolean isParticipant = session.getCourseRequest().getRequester().getId().equals(userId)
                || session.getCourseRequest().getTeacher().getId().equals(userId);
        if (!isParticipant) {
            throw new UnauthorizedActionException("You were not part of this session");
        }

        if (certificateRepository.existsByUserIdAndSessionId(userId, sessionId)) {
            throw new DuplicateResourceException("A certificate has already been issued for this session");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        String skillName = session.getCourseRequest().getSkill().getName();
        String code = "CSE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        String fileUrl = renderPdf(user.getFullName(), skillName, code);

        Certificate certificate = Certificate.builder()
                .user(user)
                .session(session)
                .certificateCode(code)
                .certificateUrl(fileUrl)
                .issuedAt(LocalDateTime.now())
                .build();
        certificate = certificateRepository.save(certificate);

        auditLogService.log(userId, AuditAction.CERTIFICATE_GENERATED, "Certificate " + code + " issued for " + skillName);

        return certificateMapper.toResponse(certificate);
    }

    private String renderPdf(String recipientName, String skillName, String code) {
        try {
            Files.createDirectories(Path.of(storagePath));
            String fileName = code + ".pdf";
            File file = new File(storagePath, fileName);

            Document document = new Document(PageSize.A4.rotate(), 50, 50, 60, 60);
            PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 28, new BaseColor(34, 45, 90));
            Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, BaseColor.BLACK);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 14, BaseColor.DARK_GRAY);
            Font codeFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10, BaseColor.GRAY);

            Rectangle border = new Rectangle(document.left(), document.bottom(), document.right(), document.top());
            border.setBorder(Rectangle.BOX);
            border.setBorderWidth(3);
            border.setBorderColor(new BaseColor(34, 45, 90));
            document.add(border);

            Paragraph title = new Paragraph("Certificate of Completion", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingBefore(60);
            document.add(title);

            Paragraph subtitle = new Paragraph("Campus Skill Exchange Platform", bodyFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingBefore(10);
            document.add(subtitle);

            Paragraph presentedTo = new Paragraph("This certifies that", bodyFont);
            presentedTo.setAlignment(Element.ALIGN_CENTER);
            presentedTo.setSpacingBefore(40);
            document.add(presentedTo);

            Paragraph name = new Paragraph(recipientName, nameFont);
            name.setAlignment(Element.ALIGN_CENTER);
            name.setSpacingBefore(15);
            document.add(name);

            Paragraph achievement = new Paragraph(
                    "has successfully completed a peer-learning session on \"" + skillName + "\"",
                    bodyFont);
            achievement.setAlignment(Element.ALIGN_CENTER);
            achievement.setSpacingBefore(15);
            document.add(achievement);

            Paragraph date = new Paragraph(
                    "Issued on " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM d, yyyy")),
                    bodyFont);
            date.setAlignment(Element.ALIGN_CENTER);
            date.setSpacingBefore(30);
            document.add(date);

            Paragraph codeParagraph = new Paragraph("Certificate ID: " + code, codeFont);
            codeParagraph.setAlignment(Element.ALIGN_CENTER);
            codeParagraph.setSpacingBefore(40);
            document.add(codeParagraph);

            document.close();

            return file.getPath();
        } catch (IOException | com.itextpdf.text.DocumentException e) {
            throw new UncheckedIOException("Failed to generate certificate PDF",
                    e instanceof IOException ? (IOException) e : new IOException(e));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CertificateResponse> listForUser(Long userId, Pageable pageable) {
        Page<Certificate> page = certificateRepository.findByUserId(userId, pageable);
        return PageResponse.from(page.map(certificateMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadPdf(Long userId, Long certificateId) {
        Certificate certificate = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate", "id", certificateId));

        if (!certificate.getUser().getId().equals(userId)) {
            throw new UnauthorizedActionException("You cannot access another user's certificate");
        }

        try {
            return Files.readAllBytes(Path.of(certificate.getCertificateUrl()));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read certificate file", e);
        }
    }
}
