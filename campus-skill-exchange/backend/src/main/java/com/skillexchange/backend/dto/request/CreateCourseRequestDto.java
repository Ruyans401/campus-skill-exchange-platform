package com.skillexchange.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateCourseRequestDto {

    @NotNull
    private Long teacherId;

    @NotNull
    private Long skillId;

    @Size(max = 500)
    private String message;
}
