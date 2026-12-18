package com.example.edupath.demo.controller;

import com.example.edupath.demo.dto.ApiResponse;
import com.example.edupath.demo.dto.StudentProfileDto;
import com.example.edupath.demo.service.StudentProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile")
public class StudentProfileController {

    private final StudentProfileService profileService;

    public StudentProfileController(StudentProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<StudentProfileDto>> getMyProfile(Authentication authentication) {
        StudentProfileDto profile = profileService.getMyProfile(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Student placement profile retrieved", profile));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<StudentProfileDto>> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody StudentProfileDto request
    ) {
        StudentProfileDto updated = profileService.updateMyProfile(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Student placement profile updated", updated));
    }
}
