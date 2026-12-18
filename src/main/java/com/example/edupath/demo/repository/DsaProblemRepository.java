package com.example.edupath.demo.repository;

import com.example.edupath.demo.model.DsaProblem;
import com.example.edupath.demo.model.DsaTopic;
import com.example.edupath.demo.model.ProblemStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DsaProblemRepository extends JpaRepository<DsaProblem, Long> {
    List<DsaProblem> findByUser_IdOrderBySolvedDateDescCreatedAtDesc(Long userId);
    List<DsaProblem> findByUser_IdAndTopicOrderBySolvedDateDesc(Long userId, DsaTopic topic);
    List<DsaProblem> findByUser_IdAndNeedsRevisionTrueOrderBySolvedDateDesc(Long userId);
    long countByUser_IdAndStatus(Long userId, ProblemStatus status);
}
