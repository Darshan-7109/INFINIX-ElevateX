package com.example.edupath.demo.controller;

import com.example.edupath.demo.dto.AnswerRequest;
import com.example.edupath.demo.dto.AnswerResponse;
import com.example.edupath.demo.dto.ApiResponse;
import com.example.edupath.demo.dto.QuestionRequest;
import com.example.edupath.demo.dto.QuestionResponse;
import com.example.edupath.demo.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    /**
     * List public OPEN questions posted by other students (disappears once answered by any student)
     */
    @GetMapping({"", "/public"})
    public ResponseEntity<ApiResponse<List<QuestionResponse>>> getPublicOpenQuestions(
            Authentication authentication,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search
    ) {
        List<QuestionResponse> questions = questionService.getPublicOpenQuestions(authentication.getName(), category, search);
        return ResponseEntity.ok(ApiResponse.success("Public open student questions retrieved", questions));
    }

    /**
     * List questions sent by the current logged-in student along with any delivered reply
     */
    @GetMapping("/mine")
    public ResponseEntity<ApiResponse<List<QuestionResponse>>> getMyQuestions(Authentication authentication) {
        List<QuestionResponse> questions = questionService.getMyQuestions(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Your questions and delivered replies retrieved", questions));
    }

    /**
     * Get specific question details (answered threads visible strictly to the asking student)
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuestionResponse>> getQuestionById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        QuestionResponse question = questionService.getQuestionById(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Question details retrieved", question));
    }

    /**
     * Send a new question publicly to all fellow students
     */
    @PostMapping
    public ResponseEntity<ApiResponse<QuestionResponse>> createQuestion(
            Authentication authentication,
            @Valid @RequestBody QuestionRequest request
    ) {
        QuestionResponse created = questionService.createQuestion(authentication.getName(), request);
        return new ResponseEntity<>(
            ApiResponse.success("Question sent publicly to all students", created),
            HttpStatus.CREATED
        );
    }

    /**
     * Delete own question
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteQuestion(
            @PathVariable Long id,
            Authentication authentication
    ) {
        questionService.deleteQuestion(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Question deleted successfully", null));
    }

    /**
     * Answer an open public question.
     * Atomically closes the question from all other students and delivers the reply to the asking student.
     */
    @PostMapping("/{id}/answers")
    public ResponseEntity<ApiResponse<AnswerResponse>> addAnswer(
            @PathVariable Long id,
            Authentication authentication,
            @Valid @RequestBody AnswerRequest request
    ) {
        AnswerResponse created = questionService.addAnswer(id, authentication.getName(), request);
        return new ResponseEntity<>(
            ApiResponse.success("Reply delivered directly to the asking student and removed from all others", created),
            HttpStatus.CREATED
        );
    }
}
