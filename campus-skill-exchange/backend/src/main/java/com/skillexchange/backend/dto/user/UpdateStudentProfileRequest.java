package com.skillexchange.backend.dto.user;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStudentProfileRequest {

    @Size(max = 100)
    private String college;

    @Size(max = 100)
    private String department;

    private Integer yearOfStudy;

    @Size(max = 500)
    private String bio;

    private String linkedinUrl;

    private String githubUrl;
}
