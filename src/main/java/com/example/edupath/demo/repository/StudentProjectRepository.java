package com.example.edupath.demo.repository;

import com.example.edupath.demo.model.StudentProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentProjectRepository extends JpaRepository<StudentProject, Long> {
    List<StudentProject> findByUser_IdOrderByUpdatedAtDesc(Long userId);
}
