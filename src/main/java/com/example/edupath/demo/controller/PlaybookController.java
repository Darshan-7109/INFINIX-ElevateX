package com.example.edupath.demo.controller;

import com.example.edupath.demo.dto.ApiResponse;
import com.example.edupath.demo.dto.PlaybookRequest;
import com.example.edupath.demo.dto.PlaybookResponse;
import com.example.edupath.demo.service.PlaybookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/playbooks")
public class PlaybookController {

    private final PlaybookService playbookService;

    public PlaybookController(PlaybookService playbookService) {
        this.playbookService = playbookService;
    }

    /**
     * Student Preparation Guides Feed
     * Filters: category (Academics, Internships, Higher Studies, Placement), status (PUBLISHED, DRAFT), search
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<PlaybookResponse>>> getPlaybooks(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search
    ) {
        List<PlaybookResponse> playbooks = playbookService.getAllPlaybooks(category, status, search);
        return ResponseEntity.ok(ApiResponse.success("Student preparation guides retrieved successfully", playbooks));
    }

    /**
     * Get specific preparation guide post by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlaybookResponse>> getPlaybookById(@PathVariable Long id) {
        PlaybookResponse response = playbookService.getPlaybookById(id);
        return ResponseEntity.ok(ApiResponse.success("Guide details retrieved", response));
    }

    /**
     * Create / Publish a student preparation guide
     */
    @PostMapping({"", "/create"})
    public ResponseEntity<ApiResponse<PlaybookResponse>> createPlaybook(
            Authentication authentication,
            @Valid @RequestBody PlaybookRequest request
    ) {
        PlaybookResponse created = playbookService.createPlaybook(authentication.getName(), request);
        return new ResponseEntity<>(
            ApiResponse.success("Preparation guide published successfully", created),
            HttpStatus.CREATED
        );
    }

    /**
     * Update preparation guide post (Author only)
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PlaybookResponse>> updatePlaybook(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody PlaybookRequest request
    ) {
        PlaybookResponse updated = playbookService.updatePlaybook(id, authentication.getName(), false, request);
        return ResponseEntity.ok(ApiResponse.success("Preparation guide updated successfully", updated));
    }

    /**
     * Delete preparation guide post (Author only)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePlaybook(
            @PathVariable Long id,
            Authentication authentication
    ) {
        playbookService.deletePlaybook(id, authentication.getName(), false);
        return ResponseEntity.ok(ApiResponse.success("Preparation guide deleted successfully", null));
    }
}
