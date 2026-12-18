package com.example.edupath.demo.repository;

import com.example.edupath.demo.model.AptitudeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AptitudeRecordRepository extends JpaRepository<AptitudeRecord, Long> {
    List<AptitudeRecord> findByUser_IdOrderByAttemptedDateDescCreatedAtDesc(Long userId);
}
