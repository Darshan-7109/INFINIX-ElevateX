package com.example.edupath.demo.service;

import com.example.edupath.demo.dto.AnswerRequest;
import com.example.edupath.demo.dto.AnswerResponse;
import com.example.edupath.demo.dto.QuestionRequest;
import com.example.edupath.demo.dto.QuestionResponse;

import java.util.List;

public interface QuestionService {

    List<QuestionResponse> getPublicOpenQuestions(String currentUserEmail, String category, String search);

    List<QuestionResponse> getMyQuestions(String currentUserEmail);

    QuestionResponse getQuestionById(Long id, String currentUserEmail);

    QuestionResponse createQuestion(String userEmail, QuestionRequest request);

    void deleteQuestion(Long id, String userEmail);

    AnswerResponse addAnswer(Long questionId, String userEmail, AnswerRequest request);
}
