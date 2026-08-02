package com.skillexchange.backend.repository;

import com.skillexchange.backend.entity.Rating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    Page<Rating> findByRateeId(Long rateeId, Pageable pageable);

    Optional<Rating> findBySessionIdAndRaterId(Long sessionId, Long raterId);

    boolean existsBySessionIdAndRaterId(Long sessionId, Long raterId);

    @Query("SELECT AVG(r.score) FROM Rating r WHERE r.ratee.id = :userId")
    Double findAverageScoreForUser(@Param("userId") Long userId);

    long countByRateeId(Long rateeId);
}
