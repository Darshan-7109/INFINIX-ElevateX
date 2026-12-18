package com.example.edupath.demo.repository;

import com.example.edupath.demo.model.DsaTopic;
import com.example.edupath.demo.model.DsaTopicTarget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DsaTopicTargetRepository extends JpaRepository<DsaTopicTarget, Long> {
    List<DsaTopicTarget> findByUser_Id(Long userId);
    Optional<DsaTopicTarget> findByUser_IdAndTopic(Long userId, DsaTopic topic);
}
