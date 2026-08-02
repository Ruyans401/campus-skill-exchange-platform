package com.skillexchange.backend.dto.skill;

import com.skillexchange.backend.entity.enums.ProficiencyLevel;
import com.skillexchange.backend.entity.enums.SkillType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSkillResponse {

    private Long id;
    private Long userId;
    private String userFullName;
    private Long skillId;
    private String skillName;
    private String skillCategory;
    private SkillType type;
    private ProficiencyLevel proficiencyLevel;
}
