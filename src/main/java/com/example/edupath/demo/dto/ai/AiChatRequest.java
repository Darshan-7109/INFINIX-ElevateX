package com.example.edupath.demo.dto.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

public class AiChatRequest {
    @NotBlank(message = "Message cannot be empty")
    @Size(max = 4000, message = "Message must be 4000 characters or fewer")
    private String message;
    @Size(max = 8, message = "At most 8 recent chat turns can be sent")
    private List<ChatTurn> history = new ArrayList<>();

    public static class ChatTurn {
        @Size(max = 20)
        private String role;
        @Size(max = 2000)
        private String content;
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<ChatTurn> getHistory() { return history; }
    public void setHistory(List<ChatTurn> history) { this.history = history == null ? new ArrayList<>() : history; }
}
