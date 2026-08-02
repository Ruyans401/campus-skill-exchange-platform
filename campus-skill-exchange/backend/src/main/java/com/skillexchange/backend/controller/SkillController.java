package com.skillexchange.backend.controller;

import com.skillexchange.backend.dto.common.ApiResponse;
import com.skillexchange.backend.dto.common.PageResponse;
import com.skillexchange.backend.dto.skill.CreateSkillRequest;
import com.skillexchange.backend.dto.skill.SkillResponse;
import com.skillexchange.backend.dto.skill.UserSkillRequest;
import com.skillexchange.backend.dto.skill.UserSkillResponse;
import com.skillexchange.backend.security.CurrentUserId;
import com.skillexchange.backend.service.SkillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SkillResponse>> create(@Valid @RequestBody CreateSkillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(skillService.createSkill(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<SkillResponse>>> list(
            @RequestParam(required = false) String category, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(skillService.listSkills(category, pageable)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<SkillResponse>>> search(
            @RequestParam String keyword, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(skillService.searchSkills(keyword, pageable)));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<String>>> categories() {
        return ResponseEntity.ok(ApiResponse.success(skillService.listCategories()));
    }

    @PostMapping("/me")
    public ResponseEntity<ApiResponse<UserSkillResponse>> addMySkill(
            @CurrentUserId Long userId, @Valid @RequestBody UserSkillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(skillService.addUserSkill(userId, request)));
    }

    @DeleteMapping("/me/{userSkillId}")
    public ResponseEntity<ApiResponse<Void>> removeMySkill(@CurrentUserId Long userId, @PathVariable Long userSkillId) {
        skillService.removeUserSkill(userId, userSkillId);
        return ResponseEntity.ok(ApiResponse.success("Skill removed", null));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<UserSkillResponse>>> myList(@CurrentUserId Long userId) {
        return ResponseEntity.ok(ApiResponse.success(skillService.listUserSkills(userId)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<UserSkillResponse>>> userList(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(skillService.listUserSkills(userId)));
    }

    @GetMapping("/{skillId}/matches")
    public ResponseEntity<ApiResponse<PageResponse<UserSkillResponse>>> matches(
            @CurrentUserId Long userId, @PathVariable Long skillId, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(skillService.findMatches(userId, skillId, pageable)));
    }
}
