package com.skillexchange.backend.controller;

import com.skillexchange.backend.dto.common.ApiResponse;
import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.session.CreateSessionRequest;
import com.skillexchange.backend.dto.session.SessionResponse;
import com.skillexchange.backend.dto.session.UpdateSessionRequest;
import com.skillexchange.backend.security.CurrentUserId;
import com.skillexchange.backend.service.SessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    @PostMapping
    public ResponseEntity<ApiResponse<SessionResponse>> schedule(
            @CurrentUserId Long userId, @Valid @RequestBody CreateSessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Session scheduled", sessionService.schedule(userId, request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SessionResponse>> getById(@CurrentUserId Long userId, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(sessionService.getById(userId, id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SessionResponse>> update(
            @CurrentUserId Long userId, @PathVariable Long id, @RequestBody UpdateSessionRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Session updated", sessionService.update(userId, id, request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<SessionResponse>>> list(
            @CurrentUserId Long userId, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(sessionService.listForUser(userId, pageable)));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<SessionResponse>> complete(@CurrentUserId Long userId, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Session marked completed", sessionService.markCompleted(userId, id)));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<SessionResponse>> cancel(@CurrentUserId Long userId, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Session cancelled", sessionService.cancel(userId, id)));
    }
}
