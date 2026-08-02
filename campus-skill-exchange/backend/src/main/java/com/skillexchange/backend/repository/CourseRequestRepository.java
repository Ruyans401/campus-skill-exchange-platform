package com.skillexchange.backend.repository;

import com.skillexchange.backend.entity.CourseRequest;
import com.skillexchange.backend.entity.enums.RequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CourseRequestRepository extends JpaRepository<CourseRequest, Long> {

    Page<CourseRequest> findByRequesterId(Long requesterId, Pageable pageable);

    Page<CourseRequest> findByTeacherId(Long teacherId, Pageable pageable);

    Page<CourseRequest> findByTeacherIdAndStatus(Long teacherId, RequestStatus status, Pageable pageable);

    Page<CourseRequest> findByRequesterIdAndStatus(Long requesterId, RequestStatus status, Pageable pageable);

    @Query("SELECT cr FROM CourseRequest cr WHERE " +
           "(cr.requester.id = :userId OR cr.teacher.id = :userId)")
    Page<CourseRequest> findAllForUser(@Param("userId") Long userId, Pageable pageable);

    Optional<CourseRequest> findByIdAndRequesterId(Long id, Long requesterId);

    Optional<CourseRequest> findByIdAndTeacherId(Long id, Long teacherId);

    boolean existsByRequesterIdAndTeacherIdAndSkillIdAndStatus(
            Long requesterId, Long teacherId, Long skillId, RequestStatus status);

    long countByTeacherIdAndStatus(Long teacherId, RequestStatus status);
}
