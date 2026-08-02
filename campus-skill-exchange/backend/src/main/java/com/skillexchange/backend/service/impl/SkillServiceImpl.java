package com.skillexchange.backend.service.impl;

import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.skill.CreateSkillRequest;
import com.skillexchange.backend.dto.skill.SkillResponse;
import com.skillexchange.backend.dto.skill.UserSkillRequest;
import com.skillexchange.backend.dto.skill.UserSkillResponse;
import com.skillexchange.backend.entity.Skill;
import com.skillexchange.backend.entity.User;
import com.skillexchange.backend.entity.UserSkill;
import com.skillexchange.backend.entity.enums.AuditAction;
import com.skillexchange.backend.entity.enums.SkillType;
import com.skillexchange.backend.exception.DuplicateResourceException;
import com.skillexchange.backend.exception.ResourceNotFoundException;
import com.skillexchange.backend.exception.UnauthorizedActionException;
import com.skillexchange.backend.mapper.SkillMapper;
import com.skillexchange.backend.repository.SkillRepository;
import com.skillexchange.backend.repository.UserRepository;
import com.skillexchange.backend.repository.UserSkillRepository;
import com.skillexchange.backend.service.AuditLogService;
import com.skillexchange.backend.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final UserRepository userRepository;
    private final SkillMapper skillMapper;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public SkillResponse createSkill(CreateSkillRequest request) {
        if (skillRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("A skill with this name already exists");
        }
        Skill skill = Skill.builder()
                .name(request.getName())
                .category(request.getCategory())
                .description(request.getDescription())
                .active(true)
                .build();
        return skillMapper.toSkillResponse(skillRepository.save(skill));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SkillResponse> listSkills(String category, Pageable pageable) {
        Page<Skill> page = (category != null && !category.isBlank())
                ? skillRepository.findByCategoryIgnoreCase(category, pageable)
                : skillRepository.findByActive(true, pageable);
        return PageResponse.from(page.map(skillMapper::toSkillResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SkillResponse> searchSkills(String keyword, Pageable pageable) {
        Page<Skill> page = skillRepository.searchByName(keyword, pageable);
        return PageResponse.from(page.map(skillMapper::toSkillResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listCategories() {
        return skillRepository.findAllCategories();
    }

    @Override
    @Transactional
    public UserSkillResponse addUserSkill(Long userId, UserSkillRequest request) {
        if (userSkillRepository.existsByUserIdAndSkillIdAndType(userId, request.getSkillId(), request.getType())) {
            throw new DuplicateResourceException("This skill is already in your " +
                    (request.getType() == SkillType.TEACH ? "teaching" : "learning") + " list");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        Skill skill = skillRepository.findById(request.getSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", request.getSkillId()));

        UserSkill userSkill = UserSkill.builder()
                .user(user)
                .skill(skill)
                .type(request.getType())
                .proficiencyLevel(request.getProficiencyLevel())
                .build();

        userSkill = userSkillRepository.save(userSkill);
        auditLogService.log(userId, AuditAction.SKILL_ADDED,
                "Added " + skill.getName() + " as " + request.getType());
        return skillMapper.toUserSkillResponse(userSkill);
    }

    @Override
    @Transactional
    public void removeUserSkill(Long userId, Long userSkillId) {
        UserSkill userSkill = userSkillRepository.findById(userSkillId)
                .orElseThrow(() -> new ResourceNotFoundException("UserSkill", "id", userSkillId));

        if (!userSkill.getUser().getId().equals(userId)) {
            throw new UnauthorizedActionException("You can only remove your own skills");
        }

        userSkillRepository.delete(userSkill);
        auditLogService.log(userId, AuditAction.SKILL_REMOVED, "Removed skill entry " + userSkillId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserSkillResponse> listUserSkills(Long userId) {
        return userSkillRepository.findByUserId(userId).stream()
                .map(skillMapper::toUserSkillResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserSkillResponse> findMatches(Long requestingUserId, Long skillId, Pageable pageable) {
        // A learner looking for a skill is matched against users who listed that skill as TEACH.
        Page<UserSkill> page = userSkillRepository.findMatchesForSkill(
                skillId, SkillType.TEACH, requestingUserId, pageable);
        return PageResponse.from(page.map(skillMapper::toUserSkillResponse));
    }
}
