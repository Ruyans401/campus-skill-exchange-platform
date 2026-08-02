package com.skillexchange.backend.service;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.skill.CreateSkillRequest;
import com.skillexchange.backend.dto.skill.SkillResponse;
import com.skillexchange.backend.dto.skill.UserSkillRequest;
import com.skillexchange.backend.dto.skill.UserSkillResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SkillService {

    SkillResponse createSkill(CreateSkillRequest request);

    PageResponse<SkillResponse> listSkills(String category, Pageable pageable);

    PageResponse<SkillResponse> searchSkills(String keyword, Pageable pageable);

    List<String> listCategories();

    UserSkillResponse addUserSkill(Long userId, UserSkillRequest request);

    void removeUserSkill(Long userId, Long userSkillId);

    List<UserSkillResponse> listUserSkills(Long userId);

    PageResponse<UserSkillResponse> findMatches(Long requestingUserId, Long skillId, Pageable pageable);
}
