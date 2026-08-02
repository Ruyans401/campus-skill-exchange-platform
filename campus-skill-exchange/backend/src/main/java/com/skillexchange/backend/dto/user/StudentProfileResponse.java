package com.skillexchange.backend.dto.user;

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
public class StudentProfileResponse {

    private Long id;
    private Long userId;
    private String fullName;
    private String college;
    private String department;
    private Integer yearOfStudy;
    private String bio;
    private String linkedinUrl;
    private String githubUrl;
    private Integer totalPoints;
}
