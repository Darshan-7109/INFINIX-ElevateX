package com.example.edupath.demo.controller;

import com.example.edupath.demo.dto.AiPathRequest;
import com.example.edupath.demo.dto.AiPathResponse;
import com.example.edupath.demo.dto.ApiResponse;
import com.example.edupath.demo.dto.ai.AiChatRequest;
import com.example.edupath.demo.dto.ai.AiChatResponse;
import com.example.edupath.demo.dto.ai.AiInsightsResponse;
import com.example.edupath.demo.service.AiAssistantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai-assistant")
public class AiAssistantController {
    private final AiAssistantService aiAssistantService;
    public AiAssistantController(AiAssistantService aiAssistantService) { this.aiAssistantService = aiAssistantService; }

    @PostMapping("/generate-path")
    public ResponseEntity<ApiResponse<AiPathResponse>> generatePath(Authentication authentication,
            @Valid @RequestBody AiPathRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Gemini generated a personalized career path", 
                aiAssistantService.generatePath(authentication.getName(), request)));
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<AiChatResponse>> chat(Authentication authentication,
            @Valid @RequestBody AiChatRequest request) {
        return ResponseEntity.ok(ApiResponse.success("AI Career Mentor response generated",
                aiAssistantService.chat(authentication.getName(), request.getMessage(), request.getHistory())));
    }

    @GetMapping("/insights")
    public ResponseEntity<ApiResponse<AiInsightsResponse>> insights(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Performance intelligence generated from your preparation records",
                aiAssistantService.generateInsights(authentication.getName())));
    }
}
