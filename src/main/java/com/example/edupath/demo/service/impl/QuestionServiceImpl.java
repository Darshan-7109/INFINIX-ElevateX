package com.example.edupath.demo.service.impl;

import com.example.edupath.demo.dto.AnswerRequest;
import com.example.edupath.demo.dto.AnswerResponse;
import com.example.edupath.demo.dto.QuestionRequest;
import com.example.edupath.demo.dto.QuestionResponse;
import com.example.edupath.demo.exception.ResourceNotFoundException;
import com.example.edupath.demo.model.Answer;
import com.example.edupath.demo.model.Question;
import com.example.edupath.demo.model.User;
import com.example.edupath.demo.repository.AnswerRepository;
import com.example.edupath.demo.repository.QuestionRepository;
import com.example.edupath.demo.repository.UserRepository;
import com.example.edupath.demo.service.CurrentUserResolver;
import com.example.edupath.demo.service.QuestionService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final UserRepository userRepository;
    private final CurrentUserResolver userResolver;

    public QuestionServiceImpl(
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            UserRepository userRepository,
            CurrentUserResolver userResolver
    ) {
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.userRepository = userRepository;
        this.userResolver = userResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getPublicOpenQuestions(String currentUserEmail, String category, String search) {
        User currentUser = userResolver.requireByEmail(currentUserEmail);

        // Only OPEN public questions asked by OTHER students appear in the public answer feed.
        // Once any student submits an answer, status transitions to ANSWERED and it disappears from all other students.
        List<Question> openQuestions = questionRepository
                .findByStatusAndIsPublicTrueAndAuthor_IdNotOrderByCreatedAtDesc("OPEN", currentUser.getId());

        String normalizedCategory = (category != null && !category.isBlank() && !"ALL".equalsIgnoreCase(category))
                ? category.trim().toLowerCase(Locale.ROOT)
                : null;
        String normalizedSearch = (search != null && !search.isBlank())
                ? search.trim().toLowerCase(Locale.ROOT)
                : null;

        return openQuestions.stream()
                .filter(q -> normalizedCategory == null ||
                        (q.getCategory() != null && q.getCategory().toLowerCase(Locale.ROOT).equals(normalizedCategory)))
                .filter(q -> normalizedSearch == null ||
                        (q.getTitle() != null && q.getTitle().toLowerCase(Locale.ROOT).contains(normalizedSearch)) ||
                        (q.getQuestionBody() != null && q.getQuestionBody().toLowerCase(Locale.ROOT).contains(normalizedSearch)))
                .map(q -> QuestionResponse.fromEntity(q, false))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getMyQuestions(String currentUserEmail) {
        User currentUser = userResolver.requireByEmail(currentUserEmail);
        List<Question> mine = questionRepository.findByAuthor_IdOrderByCreatedAtDesc(currentUser.getId());

        return mine.stream()
                .map(q -> toQuestionResponse(q, answerRepository.findByQuestion_QuestionIdOrderByCreatedAtAsc(q.getQuestionId())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionResponse getQuestionById(Long id, String currentUserEmail) {
        User currentUser = userResolver.requireByEmail(currentUserEmail);
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with ID: " + id));

        boolean isAuthor = question.getAuthor() != null && question.getAuthor().getId().equals(currentUser.getId());
        if ("ANSWERED".equalsIgnoreCase(question.getStatus()) && !isAuthor) {
            throw new AccessDeniedException("This question has already been answered and delivered to the respective student.");
        }

        List<Answer> answers = isAuthor
                ? answerRepository.findByQuestion_QuestionIdOrderByCreatedAtAsc(id)
                : List.of();
        return toQuestionResponse(question, answers);
    }

    private QuestionResponse toQuestionResponse(Question q, List<Answer> answers) {
        List<AnswerResponse> answerResponses = (answers == null)
                ? List.of()
                : answers.stream().map(AnswerResponse::fromEntity).toList();
        return new QuestionResponse(
                q.getQuestionId(),
                q.getAuthor() != null ? q.getAuthor().getId() : null,
                q.getAuthor() != null ? q.getAuthor().getName() : null,
                q.getAuthor() != null ? q.getAuthor().getRegNo() : null,
                q.getAuthor() != null && q.getAuthor().getRole() != null ? q.getAuthor().getRole().name() : null,
                q.getTitle(),
                q.getQuestionBody(),
                q.getCategory(),
                q.getIsPublic(),
                q.getStatus(),
                q.getAnsweredAt(),
                q.getCreatedAt(),
                answerResponses.size(),
                answerResponses
        );
    }

    @Override
    public QuestionResponse createQuestion(String userEmail, QuestionRequest request) {
        User author = userResolver.requireByEmail(userEmail);

        Question question = new Question();
        question.setAuthor(author);
        question.setTitle(request.getTitle().trim());
        question.setQuestionBody(request.getQuestionBody().trim());
        question.setCategory(request.getCategory() != null && !request.getCategory().isBlank()
                ? request.getCategory().trim()
                : "Placement");
        question.setIsPublic(true);
        question.setStatus("OPEN");

        Question saved = questionRepository.save(question);
        return QuestionResponse.fromEntity(saved, false);
    }

    @Override
    public void deleteQuestion(Long id, String userEmail) {
        User currentUser = userResolver.requireByEmail(userEmail);
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with ID: " + id));

        if (!question.getAuthor().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You can only delete questions that you asked");
        }

        questionRepository.delete(question);
    }

    @Override
    public AnswerResponse addAnswer(Long questionId, String userEmail, AnswerRequest request) {
        User responder = userResolver.requireByEmail(userEmail);
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with ID: " + questionId));

        if (question.getAuthor() != null && question.getAuthor().getId().equals(responder.getId())) {
            throw new IllegalArgumentException("You cannot answer your own question. Another student can reply to it.");
        }

        if ("ANSWERED".equalsIgnoreCase(question.getStatus())) {
            throw new IllegalStateException("This question has already been answered by another student.");
        }

        Long responderId = responder.getId();
        String responderName = responder.getName();
        String responderRegNo = responder.getRegNo();
        String responderRole = responder.getRole() != null ? responder.getRole().name() : "STUDENT";

        LocalDateTime now = LocalDateTime.now();
        int claimed = questionRepository.claimQuestionForAnswer(questionId, now);
        if (claimed == 0) {
            throw new IllegalStateException("This question has already been answered by another student.");
        }

        Answer answer = new Answer();
        answer.setQuestion(questionRepository.getReferenceById(questionId));
        answer.setAuthor(userRepository.getReferenceById(responderId));
        answer.setAnswerBody(request.getAnswerBody().trim());
        answer.setIsVerifiedAnswer(false);
        answer.setCreatedAt(now);

        Answer saved = answerRepository.save(answer);
        return new AnswerResponse(
                saved.getAnswerId(),
                questionId,
                responderId,
                responderName,
                responderRegNo,
                responderRole,
                saved.getAnswerBody(),
                saved.getIsVerifiedAnswer(),
                saved.getCreatedAt()
        );
    }
}
