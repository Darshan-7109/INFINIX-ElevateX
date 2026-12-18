package com.example.edupath.demo.repository;

import com.example.edupath.demo.model.MockInterview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MockInterviewRepository extends JpaRepository<MockInterview, Long> {
    List<MockInterview> findByUser_IdOrderByInterviewDateDescCreatedAtDesc(Long userId);
}
