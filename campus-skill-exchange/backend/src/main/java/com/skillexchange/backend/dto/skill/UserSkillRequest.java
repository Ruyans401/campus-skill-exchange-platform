package com.skillexchange.backend.dto.skill;

import com.skillexchange.backend.entity.enums.ProficiencyLevel;
import com.skillexchange.backend.entity.enums.SkillType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserSkillRequest {

    @NotNull
    private Long skillId;

    @NotNull
    private SkillType type;

    private ProficiencyLevel proficiencyLevel;
}
