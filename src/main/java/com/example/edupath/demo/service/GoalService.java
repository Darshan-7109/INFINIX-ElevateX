package com.example.edupath.demo.service;

import com.example.edupath.demo.dto.PreparationGoalDto;
import com.example.edupath.demo.exception.ResourceNotFoundException;
import com.example.edupath.demo.model.*;
import com.example.edupath.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GoalService {

    private final CurrentUserResolver userResolver;
    private final PreparationGoalRepository goalRepository;
    private final DsaProblemRepository dsaRepository;
    private final StudentProjectRepository projectRepository;
    private final MockInterviewRepository mockRepository;
    private final AptitudeRecordRepository aptitudeRepository;

    public GoalService(
            CurrentUserResolver userResolver,
            PreparationGoalRepository goalRepository,
            DsaProblemRepository dsaRepository,
            StudentProjectRepository projectRepository,
            MockInterviewRepository mockRepository,
            AptitudeRecordRepository aptitudeRepository
    ) {
        this.userResolver = userResolver;
        this.goalRepository = goalRepository;
        this.dsaRepository = dsaRepository;
        this.projectRepository = projectRepository;
        this.mockRepository = mockRepository;
        this.aptitudeRepository = aptitudeRepository;
    }

    @Transactional(readOnly = true)
    public List<PreparationGoalDto> listGoals(String email) {
        User user = userResolver.requireByEmail(email);
        return listGoalsForUserId(user.getId());
    }

    @Transactional(readOnly = true)
    public List<PreparationGoalDto> listGoalsForUserId(Long userId) {
        List<PreparationGoal> goals = goalRepository.findByUser_IdOrderByDeadlineDateAscCreatedAtDesc(userId);
        List<DsaProblem> dsa = dsaRepository.findByUser_IdOrderBySolvedDateDescCreatedAtDesc(userId);
        List<StudentProject> projects = projectRepository.findByUser_IdOrderByUpdatedAtDesc(userId);
        List<MockInterview> mocks = mockRepository.findByUser_IdOrderByInterviewDateDescCreatedAtDesc(userId);
        List<AptitudeRecord> aptitudes = aptitudeRepository.findByUser_IdOrderByAttemptedDateDescCreatedAtDesc(userId);

        return goals.stream()
                .map(g -> PreparationGoalDto.fromEntity(g, resolveEffectiveCurrent(g, dsa, projects, mocks, aptitudes)))
                .toList();
    }

    public PreparationGoalDto createGoal(String email, PreparationGoalDto dto) {
        User user = userResolver.requireByEmail(email);
        PreparationGoal goal = new PreparationGoal(
                user,
                dto.getTitle().trim(),
                dto.getCategory(),
                dto.getTargetValue(),
                dto.getCurrentValue(),
                dto.getUnit(),
                dto.getPriority(),
                dto.getAutoSyncKey(),
                dto.getDeadlineDate()
        );
        PreparationGoal saved = goalRepository.save(goal);
        return listGoalsForUserId(user.getId()).stream()
                .filter(g -> g.getId().equals(saved.getId()))
                .findFirst()
                .orElseThrow();
    }

    public PreparationGoalDto incrementProgress(String email, Long id, int delta) {
        User user = userResolver.requireByEmail(email);
        PreparationGoal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found: " + id));
        userResolver.assertOwnerOrAdmin(goal.getUser(), user, "preparation goal");

        int current = goal.getCurrentValue() != null ? goal.getCurrentValue() : 0;
        goal.setCurrentValue(Math.max(0, current + delta));
        goal.recomputeStatus();
        PreparationGoal saved = goalRepository.save(goal);
        return listGoalsForUserId(user.getId()).stream()
                .filter(g -> g.getId().equals(saved.getId()))
                .findFirst()
                .orElseThrow();
    }

    public void deleteGoal(String email, Long id) {
        User user = userResolver.requireByEmail(email);
        PreparationGoal goal = goalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Goal not found: " + id));
        userResolver.assertOwnerOrAdmin(goal.getUser(), user, "preparation goal");
        goalRepository.delete(goal);
    }

    private int resolveEffectiveCurrent(
            PreparationGoal g,
            List<DsaProblem> dsa,
            List<StudentProject> projects,
            List<MockInterview> mocks,
            List<AptitudeRecord> aptitudes
    ) {
        String key = g.getAutoSyncKey();
        if (key == null || key.isBlank() || "MANUAL".equalsIgnoreCase(key)) {
            return g.getCurrentValue() != null ? g.getCurrentValue() : 0;
        }
        return switch (key.toUpperCase()) {
            case "DSA_SOLVED_TOTAL" -> (int) dsa.stream().filter(p -> p.getStatus() != ProblemStatus.IN_PROGRESS).count();
            case "DP_SOLVED" -> (int) dsa.stream().filter(p -> p.getTopic() == DsaTopic.DYNAMIC_PROGRAMMING && p.getStatus() != ProblemStatus.IN_PROGRESS).count();
            case "GRAPHS_SOLVED" -> (int) dsa.stream().filter(p -> p.getTopic() == DsaTopic.GRAPHS && p.getStatus() != ProblemStatus.IN_PROGRESS).count();
            case "PROJECTS_READY" -> (int) projects.stream().filter(p -> p.calculateReadinessScore() >= 70).count();
            case "MOCK_COUNT" -> mocks.size();
            case "MOCK_AVG_SCORE" -> mocks.isEmpty() ? 0 : (int) Math.round(mocks.stream().mapToInt(MockInterview::getOverallScore).average().orElse(0));
            case "APTITUDE_AVG_ACCURACY" -> aptitudes.isEmpty() ? 0 : (int) Math.round(aptitudes.stream().mapToDouble(AptitudeRecord::getAccuracyPercentage).average().orElse(0));
            default -> g.getCurrentValue() != null ? g.getCurrentValue() : 0;
        };
    }
}
