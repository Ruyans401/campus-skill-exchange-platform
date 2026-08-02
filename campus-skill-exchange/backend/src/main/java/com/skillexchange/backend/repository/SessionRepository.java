package com.skillexchange.backend.repository;

import com.skillexchange.backend.entity.Session;
import com.skillexchange.backend.entity.enums.SessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, Long> {

    Optional<Session> findByCourseRequestId(Long courseRequestId);

    @Query("SELECT s FROM Session s WHERE " +
           "s.courseRequest.requester.id = :userId OR s.courseRequest.teacher.id = :userId " +
           "ORDER BY s.scheduledAt DESC")
    Page<Session> findAllForUser(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT s FROM Session s WHERE " +
           "(s.courseRequest.requester.id = :userId OR s.courseRequest.teacher.id = :userId) " +
           "AND s.status = :status")
    Page<Session> findAllForUserByStatus(@Param("userId") Long userId,
                                          @Param("status") SessionStatus status,
                                          Pageable pageable);

    @Query("SELECT s FROM Session s WHERE s.status = :status AND s.scheduledAt BETWEEN :from AND :to")
    List<Session> findByStatusAndScheduledAtBetween(@Param("status") SessionStatus status,
                                                      @Param("from") LocalDateTime from,
                                                      @Param("to") LocalDateTime to);

    long countByStatus(SessionStatus status);

    @Query("SELECT COUNT(s) FROM Session s WHERE " +
           "(s.courseRequest.requester.id = :userId OR s.courseRequest.teacher.id = :userId) " +
           "AND s.status = 'COMPLETED'")
    long countCompletedForUser(@Param("userId") Long userId);
}
