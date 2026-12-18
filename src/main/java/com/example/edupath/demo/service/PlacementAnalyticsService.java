package com.example.edupath.demo.service;

import com.example.edupath.demo.dto.DsaTopicProgressDto;
import com.example.edupath.demo.dto.PlacementDashboardDto;
import com.example.edupath.demo.dto.StudentProfileDto;
import com.example.edupath.demo.dto.PlacementDashboardDto.CategoryMetricDto;
import com.example.edupath.demo.dto.PlacementDashboardDto.DailyActivityDto;
import com.example.edupath.demo.dto.PlacementDashboardDto.MockTrendPointDto;
import com.example.edupath.demo.dto.PlacementDashboardDto.WeakAreaRecommendationDto;
import com.example.edupath.demo.dto.PreparationGoalDto;
import com.example.edupath.demo.model.*;
import com.example.edupath.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PlacementAnalyticsService {

    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("MMM d");

    private final CurrentUserResolver userResolver;
    private final StudentProfileRepository profileRepository;
    private final DsaProblemRepository dsaRepository;
    private final DsaTrackerService dsaTrackerService;
    private final StudentProjectRepository projectRepository;
    private final TechnicalSkillRepository skillRepository;
    private final MockInterviewRepository mockRepository;
    private final AptitudeRecordRepository aptitudeRepository;
    private final GoalService goalService;
    private final PlaybookRepository playbookRepository;

    public PlacementAnalyticsService(
            CurrentUserResolver userResolver,
            StudentProfileRepository profileRepository,
            DsaProblemRepository dsaRepository,
            DsaTrackerService dsaTrackerService,
            StudentProjectRepository projectRepository,
            TechnicalSkillRepository skillRepository,
            MockInterviewRepository mockRepository,
            AptitudeRecordRepository aptitudeRepository,
            GoalService goalService,
            PlaybookRepository playbookRepository
    ) {
        this.userResolver = userResolver;
        this.profileRepository = profileRepository;
        this.dsaRepository = dsaRepository;
        this.dsaTrackerService = dsaTrackerService;
        this.projectRepository = projectRepository;
        this.skillRepository = skillRepository;
        this.mockRepository = mockRepository;
        this.aptitudeRepository = aptitudeRepository;
        this.goalService = goalService;
        this.playbookRepository = playbookRepository;
    }

    public PlacementDashboardDto buildDashboard(String email) {
        User user = userResolver.requireByEmail(email);
        Long userId = user.getId();

        StudentProfile profile = profileRepository.findById(userId).orElse(null);
        List<DsaProblem> problems = dsaRepository.findByUser_IdOrderBySolvedDateDescCreatedAtDesc(userId);
        List<DsaTopicProgressDto> topicProgress = dsaTrackerService.computeTopicProgress(userId);
        List<StudentProject> projects = projectRepository.findByUser_IdOrderByUpdatedAtDesc(userId);
        List<TechnicalSkill> skills = skillRepository.findByUser_IdOrderByProficiencyDesc(userId);
        List<MockInterview> mocks = mockRepository.findByUser_IdOrderByInterviewDateDescCreatedAtDesc(userId);
        List<AptitudeRecord> aptitudes = aptitudeRepository.findByUser_IdOrderByAttemptedDateDescCreatedAtDesc(userId);
        List<PreparationGoalDto> goals = goalService.listGoalsForUserId(userId);
        List<PlaybookPost> playbooks = playbookRepository.findAll();

        PlacementDashboardDto dto = new PlacementDashboardDto();
        dto.setStudentName(user.getName());
        dto.setRegNo(user.getRegNo());
        dto.setProfileCompleted(StudentProfileDto.hasFilledProfile(profile));
        dto.setTargetRole(profile != null && profile.getTargetRole() != null && !profile.getTargetRole().isBlank() ? profile.getTargetRole() : "");
        dto.setTargetCompanies(profile != null && profile.getTargetCompanies() != null && !profile.getTargetCompanies().isBlank() ? profile.getTargetCompanies() : "");

        // 1. DSA Summary
        int solvedTotal = 0, easy = 0, med = 0, hard = 0, revisionCount = 0;
        for (DsaProblem p : problems) {
            if (p.getStatus() != ProblemStatus.IN_PROGRESS) solvedTotal++;
            if (p.getDifficulty() == DifficultyLevel.EASY) easy++;
            else if (p.getDifficulty() == DifficultyLevel.MEDIUM) med++;
            else if (p.getDifficulty() == DifficultyLevel.HARD) hard++;
            if (Boolean.TRUE.equals(p.getNeedsRevision())) revisionCount++;
        }
        dto.setTotalDsaSolved(solvedTotal);
        dto.setDsaEasyCount(easy);
        dto.setDsaMediumCount(med);
        dto.setDsaHardCount(hard);
        dto.setRevisionQueueCount(revisionCount);
        dto.setTopicProgress(topicProgress);

        // 2. 14-day Daily Activity & Streak
        List<DailyActivityDto> daily = buildDailyActivity(problems, mocks, aptitudes);
        dto.setDailyActivity(daily);
        dto.setActiveDaysLast14((int) daily.stream().filter(d -> d.getTotalActions() > 0).count());
        dto.setCurrentStreakDays(computeCurrentStreak(problems, mocks, aptitudes));

        // 3. Projects & Skills
        dto.setTotalProjectsCount(projects.size());
        int completedProjects = (int) projects.stream()
                .filter(p -> "COMPLETED".equalsIgnoreCase(p.getStatus()) || "DEPLOYED".equalsIgnoreCase(p.getStatus()))
                .count();
        dto.setCompletedProjectsCount(completedProjects);
        int avgProjectReadiness = projects.isEmpty() ? 0 :
                (int) Math.round(projects.stream().mapToInt(StudentProject::calculateReadinessScore).average().orElse(0));
        dto.setAvgProjectReadiness(avgProjectReadiness);
        dto.setSkillsCount(skills.size());

        // 4. Mock Interviews & Rubric Averages
        int avgMock = mocks.isEmpty() ? 0 :
                (int) Math.round(mocks.stream().mapToInt(MockInterview::getOverallScore).average().orElse(0));
        dto.setAvgMockScore(avgMock);
        dto.setMockCount(mocks.size());

        List<MockInterview> chronologicalMocks = new ArrayList<>(mocks);
        chronologicalMocks.sort(Comparator.comparing(MockInterview::getInterviewDate));
        int delta = 0;
        if (chronologicalMocks.size() >= 2) {
            delta = chronologicalMocks.get(chronologicalMocks.size() - 1).getOverallScore()
                    - chronologicalMocks.get(0).getOverallScore();
        }
        dto.setMockTrendDelta(delta);

        Map<String, Integer> rubric = new LinkedHashMap<>();
        rubric.put("Problem Solving", avgField(mocks, MockInterview::getProblemSolvingScore));
        rubric.put("Code Quality", avgField(mocks, MockInterview::getCodeQualityScore));
        rubric.put("CS Fundamentals", avgField(mocks, MockInterview::getCsFundamentalsScore));
        rubric.put("Communication", avgField(mocks, MockInterview::getCommunicationScore));
        dto.setMockRubricAverages(rubric);

        List<MockTrendPointDto> trendPoints = chronologicalMocks.stream()
                .map(m -> new MockTrendPointDto(
                        m.getId(),
                        m.getInterviewDate().toString(),
                        m.getInterviewDate().format(SHORT_DATE),
                        m.getRoundType(),
                        m.getOverallScore(),
                        Boolean.TRUE.equals(m.getVerifiedByMentor())
                )).toList();
        dto.setMockHistoryTrend(trendPoints);

        // 5. Aptitude Summary & Category Breakdown
        double avgAptAcc = aptitudes.isEmpty() ? 0.0 :
                Math.round(aptitudes.stream().mapToDouble(AptitudeRecord::getAccuracyPercentage).average().orElse(0.0) * 10.0) / 10.0;
        double avgAptQpm = aptitudes.isEmpty() ? 0.0 :
                Math.round(aptitudes.stream().mapToDouble(AptitudeRecord::getQuestionsPerMinute).average().orElse(0.0) * 100.0) / 100.0;
        dto.setAvgAptitudeAccuracy(avgAptAcc);
        dto.setAvgAptitudeQpm(avgAptQpm);
        dto.setAptitudeTestsCount(aptitudes.size());
        dto.setAptitudeByCategory(buildAptitudeCategoryMetrics(aptitudes));

        // 6. Goals
        int completedGoals = (int) goals.stream().filter(g -> "COMPLETED".equalsIgnoreCase(g.getStatus())).count();
        dto.setCompletedGoalsCount(completedGoals);
        dto.setActiveGoalsCount(goals.size() - completedGoals);

        // 7. Composite Placement Readiness Index (0-100)
        int dsaComp = computeDsaComponent(solvedTotal, med, hard, dto.getCurrentStreakDays());
        int breadthComp = (int) Math.round(topicProgress.stream().mapToInt(DsaTopicProgressDto::getMasteryPct).average().orElse(0));
        int avgSkillProf = skills.isEmpty() ? 0 :
                (int) Math.round(skills.stream().mapToInt(TechnicalSkill::getProficiency).average().orElse(0));
        int projectComp = projects.isEmpty() && skills.isEmpty() ? 0 :
                (int) Math.min(100, Math.round(avgProjectReadiness * 0.65 + avgSkillProf * 0.35));
        int mockComp = mocks.isEmpty() ? 0 : Math.min(100, avgMock);
        int aptComp = aptitudes.isEmpty() ? 0 : (int) Math.min(100, Math.round(avgAptAcc));

        final int basePri = 25;
        double weightedScore =
                dsaComp * 0.30 +
                breadthComp * 0.15 +
                projectComp * 0.20 +
                mockComp * 0.20 +
                aptComp * 0.15;
        int earnedPri = (int) Math.round((weightedScore / 100.0) * 75.0);
        int pri = Math.min(100, basePri + earnedPri);

        dto.setDsaComponentScore(dsaComp);
        dto.setTopicBreadthScore(breadthComp);
        dto.setProjectSkillsScore(projectComp);
        dto.setMockInterviewScore(mockComp);
        dto.setAptitudeScore(aptComp);
        dto.setBasePriScore(basePri);
        dto.setEarnedPriScore(pri - basePri);
        dto.setPlacementReadinessIndex(pri);
        dto.setReadinessTier(pri >= 80 ? "PLACEMENT_READY"
                : (pri >= 62 ? "COMPETITIVE"
                : (pri >= 40 ? "BUILDING_MOMENTUM" : "FOUNDATION_STAGE")));

        // 8. Closed-Loop Weak Area Diagnostic Engine
        dto.setWeakAreaDiagnostics(buildWeakAreaDiagnostics(
                topicProgress, revisionCount, projects, rubric, dto.getAptitudeByCategory(), playbooks
        ));

        return dto;
    }

    private int computeDsaComponent(int solvedTotal, int med, int hard, int streak) {
        double volumeScore = Math.min(60.0, (solvedTotal / 60.0) * 60.0);
        double rigorScore = Math.min(25.0, ((med * 1.0 + hard * 2.0) / 30.0) * 25.0);
        double streakScore = Math.min(15.0, (streak / 7.0) * 15.0);
        return (int) Math.min(100, Math.round(volumeScore + rigorScore + streakScore));
    }

    private List<DailyActivityDto> buildDailyActivity(
            List<DsaProblem> problems, List<MockInterview> mocks, List<AptitudeRecord> aptitudes
    ) {
        LocalDate today = LocalDate.now();
        Map<LocalDate, Integer> dsaByDay = problems.stream()
                .collect(Collectors.groupingBy(DsaProblem::getSolvedDate, Collectors.summingInt(x -> 1)));
        Map<LocalDate, Integer> mockByDay = mocks.stream()
                .collect(Collectors.groupingBy(MockInterview::getInterviewDate, Collectors.summingInt(x -> 1)));
        Map<LocalDate, Integer> aptByDay = aptitudes.stream()
                .collect(Collectors.groupingBy(AptitudeRecord::getAttemptedDate, Collectors.summingInt(x -> 1)));

        List<DailyActivityDto> list = new ArrayList<>();
        for (int i = 13; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            list.add(new DailyActivityDto(
                    d.toString(),
                    d.format(SHORT_DATE),
                    dsaByDay.getOrDefault(d, 0),
                    mockByDay.getOrDefault(d, 0),
                    aptByDay.getOrDefault(d, 0)
            ));
        }
        return list;
    }

    private int computeCurrentStreak(
            List<DsaProblem> problems, List<MockInterview> mocks, List<AptitudeRecord> aptitudes
    ) {
        Set<LocalDate> activeDates = new HashSet<>();
        problems.forEach(p -> activeDates.add(p.getSolvedDate()));
        mocks.forEach(m -> activeDates.add(m.getInterviewDate()));
        aptitudes.forEach(a -> activeDates.add(a.getAttemptedDate()));

        LocalDate cursor = LocalDate.now();
        if (!activeDates.contains(cursor)) {
            cursor = cursor.minusDays(1);
        }
        int streak = 0;
        while (activeDates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    private int avgField(List<MockInterview> mocks, java.util.function.ToIntFunction<MockInterview> fn) {
        if (mocks.isEmpty()) return 0;
        return (int) Math.round(mocks.stream().mapToInt(fn).average().orElse(0));
    }

    private List<CategoryMetricDto> buildAptitudeCategoryMetrics(List<AptitudeRecord> records) {
        Map<String, String> labels = new LinkedHashMap<>();
        labels.put("QUANTITATIVE", "Quantitative");
        labels.put("LOGICAL_REASONING", "Logical Reasoning");
        labels.put("VERBAL_ABILITY", "Verbal Ability");
        labels.put("CS_CORE_MCQ", "CS Core MCQs");
        labels.put("FULL_OA_SIMULATION", "Full OA Mock");

        Map<String, List<AptitudeRecord>> grouped = records.stream()
                .collect(Collectors.groupingBy(AptitudeRecord::getCategory));

        List<CategoryMetricDto> result = new ArrayList<>();
        for (Map.Entry<String, String> entry : labels.entrySet()) {
            List<AptitudeRecord> items = grouped.getOrDefault(entry.getKey(), Collections.emptyList());
            if (!items.isEmpty() || !entry.getKey().equals("FULL_OA_SIMULATION")) {
                double acc = items.isEmpty() ? 0.0 :
                        Math.round(items.stream().mapToDouble(AptitudeRecord::getAccuracyPercentage).average().orElse(0) * 10.0) / 10.0;
                double qpm = items.isEmpty() ? 0.0 :
                        Math.round(items.stream().mapToDouble(AptitudeRecord::getQuestionsPerMinute).average().orElse(0) * 100.0) / 100.0;
                result.add(new CategoryMetricDto(entry.getKey(), entry.getValue(), items.size(), acc, qpm));
            }
        }
        return result;
    }

    private List<WeakAreaRecommendationDto> buildWeakAreaDiagnostics(
            List<DsaTopicProgressDto> topics,
            int revisionCount,
            List<StudentProject> projects,
            Map<String, Integer> mockRubric,
            List<CategoryMetricDto> aptitudeMetrics,
            List<PlaybookPost> playbooks
    ) {
        List<WeakAreaRecommendationDto> alerts = new ArrayList<>();

        // 1. Weakest DSA Topic
        topics.stream()
                .min(Comparator.comparingInt(DsaTopicProgressDto::getMasteryPct))
                .ifPresent(weakest -> {
                    if (weakest.getMasteryPct() < 55) {
                        WeakAreaRecommendationDto rec = new WeakAreaRecommendationDto();
                        rec.setId("dsa-weak-" + weakest.getTopic().name());
                        rec.setDomain("DSA");
                        rec.setSeverity(weakest.getMasteryPct() < 30 ? "HIGH" : "MEDIUM");
                        rec.setTitle("DSA Bottleneck: " + weakest.getDisplayName());
                        rec.setFinding(String.format("%s mastery is at %d%% (%d/%d target solved).",
                                weakest.getDisplayName(), weakest.getMasteryPct(), weakest.getSolvedCount(), weakest.getTargetCount()));
                        rec.setActionStep("Solve 3 Medium problems in " + weakest.getDisplayName() + " under a 35-minute timer this week.");
                        rec.setSuggestedPlaybookCategory("Placement");
                        attachBestPlaybook(rec, playbooks, "Placement", "DSA", "Coding");
                        rec.setSuggestedQuestionTitle("How should I master " + weakest.getDisplayName() + " for product company rounds?");
                        rec.setSuggestedQuestionBody("My current mastery in " + weakest.getDisplayName() + " is " + weakest.getMasteryPct()
                                + "% (" + weakest.getSolvedCount() + " solved). Which foundational patterns and problems should I prioritize first?");
                        alerts.add(rec);
                    }
                });

        // 2. Spaced Revision Backlog
        if (revisionCount >= 2) {
            WeakAreaRecommendationDto rec = new WeakAreaRecommendationDto();
            rec.setId("dsa-revision-backlog");
            rec.setDomain("DSA");
            rec.setSeverity(revisionCount >= 4 ? "HIGH" : "MEDIUM");
            rec.setTitle("Spaced Revision Queue (" + revisionCount + " Problems)");
            rec.setFinding(revisionCount + " solved problems are flagged as Needs Revision or low confidence.");
            rec.setActionStep("Re-solve your flagged problems without hints and mark them mastered once confidence reaches 4/5.");
            rec.setSuggestedPlaybookCategory("Academics");
            attachBestPlaybook(rec, playbooks, "Academics", "Data Structures", "Blueprint");
            rec.setSuggestedQuestionTitle("Best spaced repetition schedule to revise tricky DSA patterns before placements?");
            rec.setSuggestedQuestionBody("I have " + revisionCount + " problems in my revision queue. How often do fellow students recommend revisiting old DSA problems?");
            alerts.add(rec);
        }

        // 3. Mock Interview Weakest Rubric
        mockRubric.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .min(Map.Entry.comparingByValue())
                .ifPresent(lowestRubric -> {
                    if (lowestRubric.getValue() < 75) {
                        WeakAreaRecommendationDto rec = new WeakAreaRecommendationDto();
                        rec.setId("mock-rubric-gap");
                        rec.setDomain("MOCK_INTERVIEW");
                        rec.setSeverity(lowestRubric.getValue() < 65 ? "HIGH" : "MEDIUM");
                        rec.setTitle("Interview Rubric Gap: " + lowestRubric.getKey());
                        rec.setFinding("Your average mock score in " + lowestRubric.getKey() + " is " + lowestRubric.getValue() + "%, trailing your other interview signals.");
                        rec.setActionStep("Schedule a timed peer mock focused specifically on " + lowestRubric.getKey() + " with structured think-aloud narration.");
                        rec.setSuggestedPlaybookCategory("Placement");
                        attachBestPlaybook(rec, playbooks, "Placement", "Interview", "Amazon");
                        rec.setSuggestedQuestionTitle("How can I improve my " + lowestRubric.getKey() + " score during live technical interviews?");
                        rec.setSuggestedQuestionBody("My mock interview rubric shows " + lowestRubric.getKey() + " averaging " + lowestRubric.getValue()
                                + "%. What specific habits help students score 80%+ in this rubric?");
                        alerts.add(rec);
                    }
                });

        // 4. Aptitude Cutoff Check
        aptitudeMetrics.stream()
                .filter(m -> m.getTestsCount() > 0)
                .min(Comparator.comparingDouble(CategoryMetricDto::getAvgAccuracy))
                .ifPresent(weakApt -> {
                    if (weakApt.getAvgAccuracy() < 75.0) {
                        WeakAreaRecommendationDto rec = new WeakAreaRecommendationDto();
                        rec.setId("aptitude-cutoff-" + weakApt.getCategory());
                        rec.setDomain("APTITUDE");
                        rec.setSeverity(weakApt.getAvgAccuracy() < 65.0 ? "HIGH" : "MEDIUM");
                        rec.setTitle("OA Risk: " + weakApt.getLabel() + " Accuracy");
                        rec.setFinding(String.format("%s accuracy is %.1f%% (below the 75%% campus OA screening benchmark).",
                                weakApt.getLabel(), weakApt.getAvgAccuracy()));
                        rec.setActionStep("Take 2 timed 20-question drills in " + weakApt.getLabel() + " focusing on accuracy before speed.");
                        rec.setSuggestedPlaybookCategory("Internships");
                        attachBestPlaybook(rec, playbooks, "Internships", "Placement", "Strategy");
                        rec.setSuggestedQuestionTitle("Tips to cross 80% accuracy in " + weakApt.getLabel() + " online assessments?");
                        rec.setSuggestedQuestionBody("My average accuracy in " + weakApt.getLabel() + " tests is "
                                + weakApt.getAvgAccuracy() + "%. How are fellow students balancing speed and accuracy during OA rounds?");
                        alerts.add(rec);
                    }
                });

        // 5. Project Proof Verification
        long unverifiedProjects = projects.stream().filter(p -> p.calculateReadinessScore() < 70).count();
        if (projects.isEmpty() || unverifiedProjects > 0) {
            WeakAreaRecommendationDto rec = new WeakAreaRecommendationDto();
            rec.setId("project-proof-gap");
            rec.setDomain("PROJECTS");
            rec.setSeverity(projects.isEmpty() ? "HIGH" : "MEDIUM");
            rec.setTitle(projects.isEmpty() ? "No Portfolio Projects Logged" : "Project Proof Checklist Incomplete");
            rec.setFinding(projects.isEmpty()
                    ? "You haven't added technical projects yet to back your skill matrix."
                    : unverifiedProjects + " project(s) score below 70% on placement proof (missing live deployment, tests, README, or impact metrics).");
            rec.setActionStep("Add a live demo URL, automated test badge, and quantifiable impact metric to your top project.");
            rec.setSuggestedPlaybookCategory("Internships");
            attachBestPlaybook(rec, playbooks, "Internships", "Resume", "Projects");
            rec.setSuggestedQuestionTitle("What makes a student project stand out to campus recruiters?");
            rec.setSuggestedQuestionBody("I want to raise my project readiness score above 85%. Which proof artifacts (tests, deployment, architecture diagrams) matter most in interviews?");
            alerts.add(rec);
        }

        if (alerts.isEmpty()) {
            WeakAreaRecommendationDto healthy = new WeakAreaRecommendationDto();
            healthy.setId("all-healthy");
            healthy.setDomain("OVERALL");
            healthy.setSeverity("GOOD");
            healthy.setTitle("Balanced Placement Momentum");
            healthy.setFinding("All tracked domains exceed baseline readiness thresholds.");
            healthy.setActionStep("Maintain your streak with Hard DSA problems and peer full-loop mock interviews.");
            healthy.setSuggestedPlaybookCategory("Placement");
            attachBestPlaybook(healthy, playbooks, "Placement", "System Design", "Amazon");
            healthy.setSuggestedQuestionTitle("How to transition from general prep to company-specific final rounds?");
            healthy.setSuggestedQuestionBody("My core metrics are healthy. What final-month focus areas help convert strong prep into Tier-1 offers?");
            alerts.add(healthy);
        }

        return alerts;
    }

    private void attachBestPlaybook(WeakAreaRecommendationDto rec, List<PlaybookPost> playbooks, String... keywords) {
        if (playbooks == null || playbooks.isEmpty()) return;
        for (String kw : keywords) {
            for (PlaybookPost post : playbooks) {
                if (!"PUBLISHED".equalsIgnoreCase(post.getStatus())) continue;
                String hay = (post.getCategory() + " " + post.getTitle() + " " + post.getMarkdownContent()).toLowerCase();
                if (hay.contains(kw.toLowerCase())) {
                    rec.setMatchedPlaybookId(post.getPostId());
                    rec.setMatchedPlaybookTitle(post.getTitle());
                    return;
                }
            }
        }
        PlaybookPost first = playbooks.get(0);
        rec.setMatchedPlaybookId(first.getPostId());
        rec.setMatchedPlaybookTitle(first.getTitle());
    }
}
