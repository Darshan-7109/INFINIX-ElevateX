package com.example.edupath.demo.dto.ai;

import java.time.LocalDateTime;
import java.util.List;

public class AiChatResponse {
    private String answer;
    private List<String> sources;
    private LocalDateTime generatedAt = LocalDateTime.now();

    public AiChatResponse() { }
    public AiChatResponse(String answer, List<String> sources) { this.answer = answer; this.sources = sources; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public List<String> getSources() { return sources; }
    public void setSources(List<String> sources) { this.sources = sources; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }
}
