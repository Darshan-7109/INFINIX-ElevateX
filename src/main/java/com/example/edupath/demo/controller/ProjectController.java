package com.example.edupath.demo.controller;

import com.example.edupath.demo.dto.ApiResponse;
import com.example.edupath.demo.dto.StudentProjectDto;
import com.example.edupath.demo.service.ProjectSkillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectSkillService projectSkillService;

    public ProjectController(ProjectSkillService projectSkillService) {
        this.projectSkillService = projectSkillService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentProjectDto>>> listProjects(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Projects retrieved", projectSkillService.listProjects(authentication.getName())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StudentProjectDto>> createProject(
            Authentication authentication,
            @Valid @RequestBody StudentProjectDto request
    ) {
        return new ResponseEntity<>(
                ApiResponse.success("Project added to portfolio", projectSkillService.createProject(authentication.getName(), request)),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentProjectDto>> updateProject(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody StudentProjectDto request
    ) {
        return ResponseEntity.ok(ApiResponse.success("Project updated", projectSkillService.updateProject(authentication.getName(), id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(
            @PathVariable Long id,
            Authentication authentication
    ) {
        projectSkillService.deleteProject(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Project deleted", null));
    }
}
