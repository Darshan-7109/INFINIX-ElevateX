package com.example.edupath.demo.controller;

import com.example.edupath.demo.dto.ApiResponse;
import com.example.edupath.demo.dto.TechnicalSkillDto;
import com.example.edupath.demo.service.ProjectSkillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final ProjectSkillService projectSkillService;

    public SkillController(ProjectSkillService projectSkillService) {
        this.projectSkillService = projectSkillService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TechnicalSkillDto>>> listSkills(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Technical skills retrieved", projectSkillService.listSkills(authentication.getName())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TechnicalSkillDto>> saveSkill(
            Authentication authentication,
            @Valid @RequestBody TechnicalSkillDto request
    ) {
        return new ResponseEntity<>(
                ApiResponse.success("Technical skill saved", projectSkillService.createOrUpdateSkill(authentication.getName(), request)),
                HttpStatus.CREATED
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSkill(
            @PathVariable Long id,
            Authentication authentication
    ) {
        projectSkillService.deleteSkill(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Skill removed", null));
    }
}
