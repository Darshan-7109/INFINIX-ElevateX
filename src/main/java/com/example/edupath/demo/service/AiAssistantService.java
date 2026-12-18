package com.example.edupath.demo.service;

import com.example.edupath.demo.dto.AiPathRequest;
import com.example.edupath.demo.dto.AiPathResponse;
import com.example.edupath.demo.dto.ai.AiChatResponse;
import com.example.edupath.demo.dto.ai.AiChatRequest;
import com.example.edupath.demo.dto.ai.AiInsightsResponse;

public interface AiAssistantService {
    AiPathResponse generatePath(String userEmail, AiPathRequest request);
    AiChatResponse chat(String userEmail, String message, java.util.List<AiChatRequest.ChatTurn> history);
    AiInsightsResponse generateInsights(String userEmail);
}
