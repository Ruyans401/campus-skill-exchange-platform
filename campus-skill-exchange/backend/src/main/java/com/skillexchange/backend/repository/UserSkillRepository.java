package com.skillexchange.backend.repository;

import com.skillexchange.backend.entity.UserSkill;
import com.skillexchange.backend.entity.enums.SkillType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {

    List<UserSkill> findByUserId(Long userId);

    List<UserSkill> findByUserIdAndType(Long userId, SkillType type);

    Optional<UserSkill> findByUserIdAndSkillIdAndType(Long userId, Long skillId, SkillType type);

    boolean existsByUserIdAndSkillIdAndType(Long userId, Long skillId, SkillType type);

    /**
     * Skill-matching core query: find students who want to TEACH a given skill,
     * excluding the requesting user themselves.
     */
    @Query("SELECT us FROM UserSkill us WHERE us.skill.id = :skillId " +
           "AND us.type = :type AND us.user.id <> :excludeUserId AND us.user.active = true")
    Page<UserSkill> findMatchesForSkill(@Param("skillId") Long skillId,
                                         @Param("type") SkillType type,
                                         @Param("excludeUserId") Long excludeUserId,
                                         Pageable pageable);

    void deleteByUserIdAndSkillIdAndType(Long userId, Long skillId, SkillType type);
}
