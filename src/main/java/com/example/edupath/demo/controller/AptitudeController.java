package com.example.edupath.demo.controller;

import com.example.edupath.demo.dto.ApiResponse;
import com.example.edupath.demo.dto.AptitudeRecordDto;
import com.example.edupath.demo.service.AptitudeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/aptitude")
public class AptitudeController {

    private final AptitudeService aptitudeService;

    public AptitudeController(AptitudeService aptitudeService) {
        this.aptitudeService = aptitudeService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AptitudeRecordDto>>> listRecords(
            Authentication authentication,
            @RequestParam(required = false) String category
    ) {
        return ResponseEntity.ok(ApiResponse.success("Aptitude records retrieved", aptitudeService.listRecords(authentication.getName(), category)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AptitudeRecordDto>> logRecord(
            Authentication authentication,
            @Valid @RequestBody AptitudeRecordDto request
    ) {
        return new ResponseEntity<>(
                ApiResponse.success("Aptitude test score logged", aptitudeService.logRecord(authentication.getName(), request)),
                HttpStatus.CREATED
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRecord(
            @PathVariable Long id,
            Authentication authentication
    ) {
        aptitudeService.deleteRecord(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Aptitude record deleted", null));
    }
}
