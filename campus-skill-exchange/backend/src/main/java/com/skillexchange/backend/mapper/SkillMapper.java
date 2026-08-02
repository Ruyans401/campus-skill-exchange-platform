package com.skillexchange.backend.mapper;

import com.skillexchange.backend.dto.skill.SkillResponse;
import com.skillexchange.backend.dto.skill.UserSkillResponse;
import com.skillexchange.backend.entity.Skill;
import com.skillexchange.backend.entity.UserSkill;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SkillMapper {

    SkillResponse toSkillResponse(Skill skill);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userFullName", source = "user.fullName")
    @Mapping(target = "skillId", source = "skill.id")
    @Mapping(target = "skillName", source = "skill.name")
    @Mapping(target = "skillCategory", source = "skill.category")
    UserSkillResponse toUserSkillResponse(UserSkill userSkill);
}
