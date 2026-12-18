package com.example.edupath.demo.repository;

import com.example.edupath.demo.model.TechnicalSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TechnicalSkillRepository extends JpaRepository<TechnicalSkill, Long> {
    List<TechnicalSkill> findByUser_IdOrderByProficiencyDesc(Long userId);
}
