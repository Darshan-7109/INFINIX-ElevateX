package com.example.edupath.demo.service;

import com.example.edupath.demo.dto.StudentProjectDto;
import com.example.edupath.demo.dto.TechnicalSkillDto;
import com.example.edupath.demo.exception.ResourceNotFoundException;
import com.example.edupath.demo.model.StudentProject;
import com.example.edupath.demo.model.TechnicalSkill;
import com.example.edupath.demo.model.User;
import com.example.edupath.demo.repository.StudentProjectRepository;
import com.example.edupath.demo.repository.TechnicalSkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ProjectSkillService {

    private final CurrentUserResolver userResolver;
    private final StudentProjectRepository projectRepository;
    private final TechnicalSkillRepository skillRepository;

    public ProjectSkillService(
            CurrentUserResolver userResolver,
            StudentProjectRepository projectRepository,
            TechnicalSkillRepository skillRepository
    ) {
        this.userResolver = userResolver;
        this.projectRepository = projectRepository;
        this.skillRepository = skillRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentProjectDto> listProjects(String email) {
        User user = userResolver.requireByEmail(email);
        return projectRepository.findByUser_IdOrderByUpdatedAtDesc(user.getId()).stream()
                .map(StudentProjectDto::fromEntity)
                .toList();
    }

    public StudentProjectDto createProject(String email, StudentProjectDto dto) {
        User user = userResolver.requireByEmail(email);
        StudentProject project = new StudentProject(
                user,
                dto.getTitle().trim(),
                dto.getSummary(),
                dto.getTechStack(),
                dto.getCategory(),
                dto.getStatus(),
                dto.getGithubUrl(),
                dto.getLiveUrl(),
                dto.getImpactMetric(),
                Boolean.TRUE.equals(dto.getHasReadme()),
                Boolean.TRUE.equals(dto.getIsDeployed()),
                Boolean.TRUE.equals(dto.getHasTests()),
                Boolean.TRUE.equals(dto.getHasArchitectureDoc())
        );
        return StudentProjectDto.fromEntity(projectRepository.save(project));
    }

    public StudentProjectDto updateProject(String email, Long id, StudentProjectDto dto) {
        User user = userResolver.requireByEmail(email);
        StudentProject project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
        userResolver.assertOwnerOrAdmin(project.getUser(), user, "project");

        if (dto.getTitle() != null && !dto.getTitle().isBlank()) project.setTitle(dto.getTitle().trim());
        if (dto.getSummary() != null) project.setSummary(dto.getSummary());
        if (dto.getTechStack() != null) project.setTechStack(dto.getTechStack());
        if (dto.getCategory() != null) project.setCategory(dto.getCategory());
        if (dto.getStatus() != null) project.setStatus(dto.getStatus());
        if (dto.getGithubUrl() != null) project.setGithubUrl(dto.getGithubUrl());
        if (dto.getLiveUrl() != null) project.setLiveUrl(dto.getLiveUrl());
        if (dto.getImpactMetric() != null) project.setImpactMetric(dto.getImpactMetric());
        if (dto.getHasReadme() != null) project.setHasReadme(dto.getHasReadme());
        if (dto.getIsDeployed() != null) project.setIsDeployed(dto.getIsDeployed());
        if (dto.getHasTests() != null) project.setHasTests(dto.getHasTests());
        if (dto.getHasArchitectureDoc() != null) project.setHasArchitectureDoc(dto.getHasArchitectureDoc());

        return StudentProjectDto.fromEntity(projectRepository.save(project));
    }

    public void deleteProject(String email, Long id) {
        User user = userResolver.requireByEmail(email);
        StudentProject project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
        userResolver.assertOwnerOrAdmin(project.getUser(), user, "project");
        projectRepository.delete(project);
    }

    @Transactional(readOnly = true)
    public List<TechnicalSkillDto> listSkills(String email) {
        User user = userResolver.requireByEmail(email);
        List<StudentProject> projects = projectRepository.findByUser_IdOrderByUpdatedAtDesc(user.getId());
        return skillRepository.findByUser_IdOrderByProficiencyDesc(user.getId()).stream()
                .map(skill -> TechnicalSkillDto.fromEntity(skill, countProjectsUsingSkill(skill.getSkillName(), projects)))
                .toList();
    }

    public TechnicalSkillDto createOrUpdateSkill(String email, TechnicalSkillDto dto) {
        User user = userResolver.requireByEmail(email);
        TechnicalSkill skill;
        if (dto.getId() != null) {
            skill = skillRepository.findById(dto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Skill not found: " + dto.getId()));
            userResolver.assertOwnerOrAdmin(skill.getUser(), user, "skill");
        } else {
            skill = new TechnicalSkill();
            skill.setUser(user);
        }

        if (dto.getSkillName() != null && !dto.getSkillName().isBlank()) skill.setSkillName(dto.getSkillName().trim());
        if (dto.getCategory() != null) skill.setCategory(dto.getCategory());
        if (dto.getProficiency() != null) skill.setProficiency(dto.getProficiency());
        if (dto.getTargetProficiency() != null) skill.setTargetProficiency(dto.getTargetProficiency());
        skill.setLastPracticedDate(dto.getLastPracticedDate() != null ? dto.getLastPracticedDate() : LocalDate.now());
        if (dto.getNotes() != null) skill.setNotes(dto.getNotes().trim());

        TechnicalSkill saved = skillRepository.save(skill);
        List<StudentProject> projects = projectRepository.findByUser_IdOrderByUpdatedAtDesc(user.getId());
        return TechnicalSkillDto.fromEntity(saved, countProjectsUsingSkill(saved.getSkillName(), projects));
    }

    public void deleteSkill(String email, Long id) {
        User user = userResolver.requireByEmail(email);
        TechnicalSkill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found: " + id));
        userResolver.assertOwnerOrAdmin(skill.getUser(), user, "skill");
        skillRepository.delete(skill);
    }

    private int countProjectsUsingSkill(String skillName, List<StudentProject> projects) {
        if (skillName == null || skillName.isBlank()) return 0;
        String needle = skillName.toLowerCase().trim();
        String[] tokens = needle.split("[\\s,/&]+");
        int count = 0;
        for (StudentProject p : projects) {
            String hay = ((p.getTechStack() != null ? p.getTechStack() : "") + " " + (p.getTitle() != null ? p.getTitle() : "")).toLowerCase();
            if (hay.contains(needle)) {
                count++;
                continue;
            }
            for (String token : tokens) {
                if (token.length() >= 3 && hay.contains(token)) {
                    count++;
                    break;
                }
            }
        }
        return count;
    }
}
