package com.example.edupath.demo.repository;

import com.example.edupath.demo.model.PreparationGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PreparationGoalRepository extends JpaRepository<PreparationGoal, Long> {
    List<PreparationGoal> findByUser_IdOrderByDeadlineDateAscCreatedAtDesc(Long userId);
}
