package com.skillexchange.backend.repository;

import com.skillexchange.backend.entity.Skill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    Optional<Skill> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    Page<Skill> findByCategoryIgnoreCase(String category, Pageable pageable);

    Page<Skill> findByActive(boolean active, Pageable pageable);

    @Query("SELECT s FROM Skill s WHERE s.active = true AND " +
           "LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Skill> searchByName(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT DISTINCT s.category FROM Skill s WHERE s.active = true ORDER BY s.category")
    List<String> findAllCategories();
}
