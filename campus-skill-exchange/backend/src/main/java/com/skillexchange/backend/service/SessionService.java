package com.skillexchange.backend.service;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.session.CreateSessionRequest;
import com.skillexchange.backend.dto.session.SessionResponse;
import com.skillexchange.backend.dto.session.UpdateSessionRequest;
import org.springframework.data.domain.Pageable;

public interface SessionService {

    SessionResponse schedule(Long userId, CreateSessionRequest request);

    SessionResponse update(Long userId, Long sessionId, UpdateSessionRequest request);

    SessionResponse getById(Long userId, Long sessionId);

    PageResponse<SessionResponse> listForUser(Long userId, Pageable pageable);

    SessionResponse markCompleted(Long userId, Long sessionId);

    SessionResponse cancel(Long userId, Long sessionId);
}
