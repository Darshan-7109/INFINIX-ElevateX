package com.example.edupath.demo.service;

import com.example.edupath.demo.dto.DsaProblemDto;
import com.example.edupath.demo.dto.DsaTopicProgressDto;
import com.example.edupath.demo.exception.ResourceNotFoundException;
import com.example.edupath.demo.model.*;
import com.example.edupath.demo.repository.DsaProblemRepository;
import com.example.edupath.demo.repository.DsaTopicTargetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DsaTrackerService {

    private final CurrentUserResolver userResolver;
    private final DsaProblemRepository problemRepository;
    private final DsaTopicTargetRepository targetRepository;

    public DsaTrackerService(
            CurrentUserResolver userResolver,
            DsaProblemRepository problemRepository,
            DsaTopicTargetRepository targetRepository
    ) {
        this.userResolver = userResolver;
        this.problemRepository = problemRepository;
        this.targetRepository = targetRepository;
    }

    @Transactional(readOnly = true)
    public List<DsaProblemDto> listProblems(
            String email,
            DsaTopic topic,
            DifficultyLevel difficulty,
            ProblemStatus status,
            Boolean needsRevision,
            String search
    ) {
        User user = userResolver.requireByEmail(email);
        String query = search != null ? search.trim().toLowerCase() : "";

        return problemRepository.findByUser_IdOrderBySolvedDateDescCreatedAtDesc(user.getId()).stream()
                .filter(p -> topic == null || p.getTopic() == topic)
                .filter(p -> difficulty == null || p.getDifficulty() == difficulty)
                .filter(p -> status == null || p.getStatus() == status)
                .filter(p -> !Boolean.TRUE.equals(needsRevision) || Boolean.TRUE.equals(p.getNeedsRevision()))
                .filter(p -> query.isEmpty()
                        || p.getTitle().toLowerCase().contains(query)
                        || (p.getKeyTakeaway() != null && p.getKeyTakeaway().toLowerCase().contains(query)))
                .map(DsaProblemDto::fromEntity)
                .toList();
    }

    public DsaProblemDto logProblem(String email, DsaProblemDto dto) {
        User user = userResolver.requireByEmail(email);
        ProblemStatus status = dto.getStatus() != null ? dto.getStatus() : ProblemStatus.SOLVED;
        boolean revision = dto.getNeedsRevision() != null
                ? dto.getNeedsRevision()
                : (status == ProblemStatus.NEEDS_REVISION);

        DsaProblem problem = new DsaProblem(
                user,
                dto.getTitle().trim(),
                dto.getPlatform(),
                dto.getProblemUrl() != null ? dto.getProblemUrl().trim() : null,
                dto.getTopic(),
                dto.getDifficulty(),
                status,
                dto.getSolveTimeMinutes(),
                dto.getAttemptsCount(),
                dto.getConfidenceLevel(),
                revision,
                dto.getKeyTakeaway() != null ? dto.getKeyTakeaway().trim() : null,
                dto.getSolvedDate() != null ? dto.getSolvedDate() : LocalDate.now()
        );
        return DsaProblemDto.fromEntity(problemRepository.save(problem));
    }

    public DsaProblemDto updateProblem(String email, Long id, DsaProblemDto dto) {
        User user = userResolver.requireByEmail(email);
        DsaProblem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DSA problem not found: " + id));
        userResolver.assertOwnerOrAdmin(problem.getUser(), user, "DSA problem");

        if (dto.getTitle() != null && !dto.getTitle().isBlank()) problem.setTitle(dto.getTitle().trim());
        if (dto.getPlatform() != null) problem.setPlatform(dto.getPlatform());
        if (dto.getProblemUrl() != null) problem.setProblemUrl(dto.getProblemUrl().trim());
        if (dto.getTopic() != null) problem.setTopic(dto.getTopic());
        if (dto.getDifficulty() != null) problem.setDifficulty(dto.getDifficulty());
        if (dto.getStatus() != null) problem.setStatus(dto.getStatus());
        if (dto.getSolveTimeMinutes() != null) problem.setSolveTimeMinutes(dto.getSolveTimeMinutes());
        if (dto.getAttemptsCount() != null) problem.setAttemptsCount(dto.getAttemptsCount());
        if (dto.getConfidenceLevel() != null) problem.setConfidenceLevel(dto.getConfidenceLevel());
        if (dto.getNeedsRevision() != null) problem.setNeedsRevision(dto.getNeedsRevision());
        if (dto.getKeyTakeaway() != null) problem.setKeyTakeaway(dto.getKeyTakeaway().trim());
        if (dto.getSolvedDate() != null) problem.setSolvedDate(dto.getSolvedDate());

        return DsaProblemDto.fromEntity(problemRepository.save(problem));
    }

    public DsaProblemDto toggleRevision(String email, Long id) {
        User user = userResolver.requireByEmail(email);
        DsaProblem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DSA problem not found: " + id));
        userResolver.assertOwnerOrAdmin(problem.getUser(), user, "DSA problem");

        boolean nextRevision = !Boolean.TRUE.equals(problem.getNeedsRevision());
        problem.setNeedsRevision(nextRevision);
        if (!nextRevision && problem.getStatus() == ProblemStatus.NEEDS_REVISION) {
            problem.setStatus(ProblemStatus.SOLVED);
            if (problem.getConfidenceLevel() != null && problem.getConfidenceLevel() < 4) {
                problem.setConfidenceLevel(4);
            }
        } else if (nextRevision && problem.getStatus() == ProblemStatus.SOLVED) {
            problem.setStatus(ProblemStatus.NEEDS_REVISION);
        }
        return DsaProblemDto.fromEntity(problemRepository.save(problem));
    }

    public void deleteProblem(String email, Long id) {
        User user = userResolver.requireByEmail(email);
        DsaProblem problem = problemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DSA problem not found: " + id));
        userResolver.assertOwnerOrAdmin(problem.getUser(), user, "DSA problem");
        problemRepository.delete(problem);
    }

    public DsaTopicProgressDto updateTopicTarget(String email, DsaTopic topic, int targetCount) {
        User user = userResolver.requireByEmail(email);
        int clamped = Math.max(1, Math.min(500, targetCount));
        DsaTopicTarget target = targetRepository.findByUser_IdAndTopic(user.getId(), topic)
                .orElseGet(() -> new DsaTopicTarget(user, topic, clamped));
        target.setTargetCount(clamped);
        targetRepository.save(target);

        return computeTopicProgress(user.getId()).stream()
                .filter(t -> t.getTopic() == topic)
                .findFirst()
                .orElseThrow();
    }

    @Transactional(readOnly = true)
    public List<DsaTopicProgressDto> getTopicProgress(String email) {
        User user = userResolver.requireByEmail(email);
        return computeTopicProgress(user.getId());
    }

    @Transactional(readOnly = true)
    public List<DsaTopicProgressDto> computeTopicProgress(Long userId) {
        List<DsaProblem> allProblems = problemRepository.findByUser_IdOrderBySolvedDateDescCreatedAtDesc(userId);
        Map<DsaTopic, List<DsaProblem>> byTopic = allProblems.stream()
                .collect(Collectors.groupingBy(DsaProblem::getTopic));

        Map<DsaTopic, Integer> customTargets = targetRepository.findByUser_Id(userId).stream()
                .collect(Collectors.toMap(DsaTopicTarget::getTopic, DsaTopicTarget::getTargetCount, (a, b) -> b));

        List<DsaTopicProgressDto> list = new ArrayList<>();
        for (DsaTopic topic : DsaTopic.values()) {
            List<DsaProblem> items = byTopic.getOrDefault(topic, Collections.emptyList());
            int target = customTargets.getOrDefault(topic, topic.getDefaultTarget());

            int solved = 0;
            int inProg = 0;
            int easy = 0;
            int med = 0;
            int hard = 0;
            int rev = 0;
            double sumMinutes = 0;
            double sumConf = 0;

            for (DsaProblem p : items) {
                if (p.getStatus() == ProblemStatus.IN_PROGRESS) {
                    inProg++;
                } else {
                    solved++;
                }
                if (p.getDifficulty() == DifficultyLevel.EASY) easy++;
                else if (p.getDifficulty() == DifficultyLevel.MEDIUM) med++;
                else if (p.getDifficulty() == DifficultyLevel.HARD) hard++;

                if (Boolean.TRUE.equals(p.getNeedsRevision())) rev++;
                sumMinutes += (p.getSolveTimeMinutes() != null ? p.getSolveTimeMinutes() : 25);
                sumConf += (p.getConfidenceLevel() != null ? p.getConfidenceLevel() : 3);
            }

            double avgMin = items.isEmpty() ? 0 : Math.round((sumMinutes / items.size()) * 10.0) / 10.0;
            double avgConf = items.isEmpty() ? 0 : Math.round((sumConf / items.size()) * 10.0) / 10.0;

            // Weighted mastery score: completion ratio (70%) + confidence & difficulty rigor (30%)
            double completionRatio = Math.min(1.0, (double) solved / Math.max(1, target));
            double confRatio = items.isEmpty() ? 0.0 : Math.min(1.0, avgConf / 5.0);
            double rigorRatio = solved == 0 ? 0.0 : Math.min(1.0, (easy * 0.6 + med * 1.1 + hard * 1.4) / Math.max(1.0, solved));
            int mastery = (int) Math.min(100, Math.round(completionRatio * 70.0 + confRatio * 18.0 + rigorRatio * 12.0));
            if (solved == 0) mastery = 0;

            String label = mastery >= 70 ? "STRONG" : (mastery >= 40 ? "DEVELOPING" : "WEAK");

            DsaTopicProgressDto dto = new DsaTopicProgressDto();
            dto.setTopic(topic);
            dto.setDisplayName(topic.getDisplayName());
            dto.setSolvedCount(solved);
            dto.setInProgressCount(inProg);
            dto.setTargetCount(target);
            dto.setEasyCount(easy);
            dto.setMediumCount(med);
            dto.setHardCount(hard);
            dto.setRevisionCount(rev);
            dto.setAvgSolveMinutes(avgMin);
            dto.setAvgConfidence(avgConf);
            dto.setMasteryPct(mastery);
            dto.setStatusLabel(label);
            list.add(dto);
        }
        return list;
    }
}
