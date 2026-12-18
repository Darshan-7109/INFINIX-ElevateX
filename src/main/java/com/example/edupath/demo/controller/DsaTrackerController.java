package com.example.edupath.demo.controller;

import com.example.edupath.demo.dto.ApiResponse;
import com.example.edupath.demo.dto.DsaProblemDto;
import com.example.edupath.demo.dto.DsaTopicProgressDto;
import com.example.edupath.demo.model.DifficultyLevel;
import com.example.edupath.demo.model.DsaTopic;
import com.example.edupath.demo.model.ProblemStatus;
import com.example.edupath.demo.service.DsaTrackerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dsa")
public class DsaTrackerController {

    private final DsaTrackerService dsaService;

    public DsaTrackerController(DsaTrackerService dsaService) {
        this.dsaService = dsaService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<DsaProblemDto>>> listProblems(
            Authentication authentication,
            @RequestParam(required = false) DsaTopic topic,
            @RequestParam(required = false) DifficultyLevel difficulty,
            @RequestParam(required = false) ProblemStatus status,
            @RequestParam(required = false) Boolean needsRevision,
            @RequestParam(required = false) String search
    ) {
        List<DsaProblemDto> items = dsaService.listProblems(authentication.getName(), topic, difficulty, status, needsRevision, search);
        return ResponseEntity.ok(ApiResponse.success("DSA problems retrieved", items));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DsaProblemDto>> logProblem(
            Authentication authentication,
            @Valid @RequestBody DsaProblemDto request
    ) {
        DsaProblemDto created = dsaService.logProblem(authentication.getName(), request);
        return new ResponseEntity<>(ApiResponse.success("DSA problem logged", created), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DsaProblemDto>> updateProblem(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody DsaProblemDto request
    ) {
        return ResponseEntity.ok(ApiResponse.success("DSA problem updated", dsaService.updateProblem(authentication.getName(), id, request)));
    }

    @PatchMapping("/{id}/revision")
    public ResponseEntity<ApiResponse<DsaProblemDto>> toggleRevision(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(ApiResponse.success("Revision status updated", dsaService.toggleRevision(authentication.getName(), id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProblem(
            @PathVariable Long id,
            Authentication authentication
    ) {
        dsaService.deleteProblem(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("DSA problem deleted", null));
    }

    @GetMapping("/topics")
    public ResponseEntity<ApiResponse<List<DsaTopicProgressDto>>> getTopicProgress(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Topic-wise DSA progress computed", dsaService.getTopicProgress(authentication.getName())));
    }

    @PutMapping("/topic-targets/{topic}")
    public ResponseEntity<ApiResponse<DsaTopicProgressDto>> updateTopicTarget(
            @PathVariable DsaTopic topic,
            @RequestBody Map<String, Integer> body,
            Authentication authentication
    ) {
        int targetCount = body != null && body.get("targetCount") != null ? body.get("targetCount") : topic.getDefaultTarget();
        return ResponseEntity.ok(ApiResponse.success("Topic target updated", dsaService.updateTopicTarget(authentication.getName(), topic, targetCount)));
    }
}
