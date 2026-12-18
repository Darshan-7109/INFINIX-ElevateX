package com.example.edupath.demo.controller;

import com.example.edupath.demo.dto.ApiResponse;
import com.example.edupath.demo.dto.PreparationGoalDto;
import com.example.edupath.demo.service.GoalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/goals")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PreparationGoalDto>>> listGoals(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Personal goals retrieved", goalService.listGoals(authentication.getName())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PreparationGoalDto>> createGoal(
            Authentication authentication,
            @Valid @RequestBody PreparationGoalDto request
    ) {
        return new ResponseEntity<>(
                ApiResponse.success("Preparation goal created", goalService.createGoal(authentication.getName(), request)),
                HttpStatus.CREATED
        );
    }

    @PatchMapping("/{id}/progress")
    public ResponseEntity<ApiResponse<PreparationGoalDto>> updateProgress(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Integer> body,
            Authentication authentication
    ) {
        int delta = body != null && body.get("delta") != null ? body.get("delta") : 1;
        return ResponseEntity.ok(ApiResponse.success("Goal progress updated", goalService.incrementProgress(authentication.getName(), id, delta)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteGoal(
            @PathVariable Long id,
            Authentication authentication
    ) {
        goalService.deleteGoal(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Goal deleted", null));
    }
}
