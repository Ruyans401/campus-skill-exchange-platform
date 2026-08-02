package com.skillexchange.backend.repository;

import com.skillexchange.backend.entity.Leaderboard;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeaderboardRepository extends JpaRepository<Leaderboard, Long> {

    Optional<Leaderboard> findByUserId(Long userId);

    Page<Leaderboard> findAllByOrderByPointsDesc(Pageable pageable);
}
