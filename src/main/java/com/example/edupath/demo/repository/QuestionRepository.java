package com.example.edupath.demo.repository;

import com.example.edupath.demo.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByAuthor_IdOrderByCreatedAtDesc(Long authorId);

    List<Question> findByStatusAndIsPublicTrueOrderByCreatedAtDesc(String status);

    List<Question> findByStatusAndIsPublicTrueAndAuthor_IdNotOrderByCreatedAtDesc(String status, Long excludedAuthorId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Question q SET q.status = 'ANSWERED', q.answeredAt = :answeredAt WHERE q.questionId = :questionId AND q.status = 'OPEN'")
    int claimQuestionForAnswer(@Param("questionId") Long questionId, @Param("answeredAt") LocalDateTime answeredAt);
}
