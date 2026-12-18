package com.example.edupath.demo;

import com.example.edupath.demo.dto.*;
import com.example.edupath.demo.exception.ResourceNotFoundException;
import com.example.edupath.demo.model.*;
import com.example.edupath.demo.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class PlacementPlatformIntegrationTest {

    @Autowired private AuthService authService;
    @Autowired private StudentProfileService profileService;
    @Autowired private DsaTrackerService dsaService;
    @Autowired private ProjectSkillService projectSkillService;
    @Autowired private MockInterviewService mockService;
    @Autowired private AptitudeService aptitudeService;
    @Autowired private GoalService goalService;
    @Autowired private PlacementAnalyticsService analyticsService;
    @Autowired private RoadmapService roadmapService;
    @Autowired private WebApplicationContext webApplicationContext;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void seededStudentAnalyticsAndDiagnosticsWorkEndToEnd() {
        PlacementDashboardDto dash = analyticsService.buildDashboard("vignesh@elevatex.edu");

        assertNotNull(dash);
        assertEquals("Vignesh K", dash.getStudentName());
        assertEquals("23CS101", dash.getRegNo());
        assertTrue(dash.getPlacementReadinessIndex() > 0 && dash.getPlacementReadinessIndex() <= 100);
        assertEquals(20, dash.getTotalDsaSolved());
        assertEquals(10, dash.getTopicProgress().size());
        assertEquals(14, dash.getDailyActivity().size());
        assertFalse(dash.getWeakAreaDiagnostics().isEmpty());

        PlacementDashboardDto.WeakAreaRecommendationDto firstRec = dash.getWeakAreaDiagnostics().get(0);
        assertNotNull(firstRec.getMatchedPlaybookId());
        assertNotNull(firstRec.getSuggestedQuestionTitle());
    }

    @Test
    void fullPlacementWorkflowCrudAndCrossModuleSync() {
        // 1. Register a brand-new student and verify student-only role & profile initialization
        AuthResponse reg = authService.register(new AuthRequest(
                "24CS999", "Test Student", "test999@elevatex.edu", "password123", null
        ));
        assertNotNull(reg.getToken());
        assertEquals(Role.STUDENT, reg.getRole());

        StudentProfileDto profile = profileService.getMyProfile("test999@elevatex.edu");
        profile.setTargetRole("Backend SDE-1");
        profile.setCgpa(8.9);
        StudentProfileDto updatedProfile = profileService.updateMyProfile("test999@elevatex.edu", profile);
        assertEquals("Backend SDE-1", updatedProfile.getTargetRole());
        assertEquals(8.9, updatedProfile.getCgpa());

        // 2. Log DSA problem and toggle revision
        DsaProblemDto pReq = new DsaProblemDto();
        pReq.setTitle("0/1 Knapsack");
        pReq.setPlatform(PracticePlatform.LEETCODE);
        pReq.setTopic(DsaTopic.DYNAMIC_PROGRAMMING);
        pReq.setDifficulty(DifficultyLevel.MEDIUM);
        pReq.setStatus(ProblemStatus.NEEDS_REVISION);
        pReq.setSolveTimeMinutes(40);
        pReq.setConfidenceLevel(2);
        pReq.setSolvedDate(LocalDate.now());
        DsaProblemDto savedProblem = dsaService.logProblem("test999@elevatex.edu", pReq);
        assertTrue(savedProblem.getNeedsRevision());

        DsaProblemDto toggled = dsaService.toggleRevision("test999@elevatex.edu", savedProblem.getId());
        assertFalse(toggled.getNeedsRevision());
        assertEquals(ProblemStatus.SOLVED, toggled.getStatus());

        // 3. Add project & skill and verify project-backed linking
        StudentProjectDto proj = new StudentProjectDto();
        proj.setTitle("Placement Analytics Engine");
        proj.setTechStack("Java, Spring Boot, MySQL");
        proj.setStatus("DEPLOYED");
        proj.setGithubUrl("https://github.com/test/repo");
        proj.setLiveUrl("https://demo.test.dev");
        proj.setHasReadme(true);
        proj.setIsDeployed(true);
        proj.setHasTests(true);
        proj.setHasArchitectureDoc(true);
        StudentProjectDto savedProj = projectSkillService.createProject("test999@elevatex.edu", proj);
        assertEquals(100, savedProj.getReadinessScore());

        TechnicalSkillDto skill = new TechnicalSkillDto();
        skill.setSkillName("Spring Boot");
        skill.setCategory("FRAMEWORKS");
        skill.setProficiency(85);
        skill.setTargetProficiency(90);
        TechnicalSkillDto savedSkill = projectSkillService.createOrUpdateSkill("test999@elevatex.edu", skill);
        assertEquals(1, savedSkill.getProjectBackedCount());

        // 4. Student logs Peer Mock Interview scorecard
        MockInterviewDto peerMock = new MockInterviewDto();
        peerMock.setTitle("Peer Mock DSA Round");
        peerMock.setCompanyTarget("Zoho");
        peerMock.setRoundType("DSA_CODING");
        peerMock.setInterviewerName("Ananya R (Peer Student)");
        peerMock.setInterviewerType("PEER");
        peerMock.setProblemSolvingScore(85);
        peerMock.setCodeQualityScore(82);
        peerMock.setCsFundamentalsScore(78);
        peerMock.setCommunicationScore(80);
        MockInterviewDto savedMock = mockService.createSelfLogged("test999@elevatex.edu", peerMock);
        assertTrue(savedMock.getVerifiedByMentor());
        assertTrue(savedMock.getOverallScore() >= 80);

        // 5. Log aptitude test
        AptitudeRecordDto apt = new AptitudeRecordDto();
        apt.setTestName("Quantitative Mock #1");
        apt.setCategory("QUANTITATIVE");
        apt.setTotalQuestions(20);
        apt.setCorrectAnswers(16);
        apt.setTimeTakenMinutes(20);
        AptitudeRecordDto savedApt = aptitudeService.logRecord("test999@elevatex.edu", apt);
        assertEquals(80.0, savedApt.getAccuracyPercentage());
        assertEquals(1.0, savedApt.getQuestionsPerMinute());

        // 6. Auto-synced goal reflects live DP solved count (1)
        PreparationGoalDto goal = new PreparationGoalDto();
        goal.setTitle("Master 5 DP Problems");
        goal.setCategory("DSA");
        goal.setTargetValue(5);
        goal.setUnit("problems");
        goal.setAutoSyncKey("DP_SOLVED");
        PreparationGoalDto savedGoal = goalService.createGoal("test999@elevatex.edu", goal);
        assertEquals(1, savedGoal.getCurrentValue());
        assertEquals(20, savedGoal.getProgressPct());

        // 7. Roadmap generation, newest-first ordering, & node completion toggle
        RoadmapResponse roadmap = roadmapService.generateAiRoadmap(
                "test999@elevatex.edu",
                new GenerateRoadmapRequest("Full Stack Java Developer", "My SDE Graph", 5)
        );
        assertFalse(roadmap.getNodes().isEmpty());
        Long firstNodeId = roadmap.getNodes().get(0).getNodeId();
        boolean originalStatus = roadmap.getNodes().get(0).getCompleted();

RoadmapNodeDto toggledNode = roadmapService.toggleNodeCompletion(
        firstNodeId, "test999@elevatex.edu", false
);

assertEquals(!originalStatus, toggledNode.getCompleted());

        RoadmapResponse mlRoadmap = roadmapService.generateAiRoadmap(
                "test999@elevatex.edu",
                new GenerateRoadmapRequest("AI & Machine Learning Engineer", "Placement Graph: AI & ML", 5)
        );
        List<RoadmapResponse> userRoadmaps = roadmapService.getRoadmaps("test999@elevatex.edu");
        assertEquals(2, userRoadmaps.size());
        assertEquals(mlRoadmap.getRoadmapId(), userRoadmaps.get(0).getRoadmapId());

        // 8. Re-compute dashboard after all activities
        PlacementDashboardDto finalDash = analyticsService.buildDashboard("test999@elevatex.edu");
        assertEquals(1, finalDash.getTotalDsaSolved());
        assertEquals(100, finalDash.getAvgProjectReadiness());
        assertEquals(80.0, finalDash.getAvgAptitudeAccuracy());
        assertTrue(
    finalDash.getPlacementReadinessIndex() >= 25 &&
    finalDash.getPlacementReadinessIndex() <= 100,
    "Unexpected PRI: " + finalDash.getPlacementReadinessIndex()
);
        assertEquals("COMPETITIVE", finalDash.getReadinessTier());
        List<MockInterviewDto> studentMocks = mockService.listMyInterviews("test999@elevatex.edu");
        assertEquals(1, studentMocks.size());
    }

    @Test
    void publicStudentQaSingleResponderAndExclusiveReplyFlow() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        AuthResponse vignesh = authService.login(new AuthRequest("23CS101", null, null, "password123", null));
        AuthResponse ananya = authService.login(new AuthRequest("23CS102", null, null, "password123", null));
        AuthResponse rohan = authService.login(new AuthRequest("23CS103", null, null, "password123", null));

        // 1. Vignesh sends a public question
        String qTitle = "How to handle Sliding Window duplicates cleanly?";
        MvcResult createRes = mockMvc.perform(post("/api/v1/questions")
                        .header("Authorization", "Bearer " + vignesh.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + qTitle + "\",\"category\":\"Placement\",\"questionBody\":\"Should I use a HashSet or int[256] index table?\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("OPEN"))
                .andExpect(jsonPath("$.data.isPublic").value(true))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createRes.getResponse().getContentAsString());
        long qId = createdNode.path("data").path("questionId").asLong();

        // 2. Question is visible publicly to OTHER students (Ananya and Rohan)
        mockMvc.perform(get("/api/v1/questions/public")
                        .header("Authorization", "Bearer " + ananya.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].title", hasItem(qTitle)));

        mockMvc.perform(get("/api/v1/questions/public")
                        .header("Authorization", "Bearer " + rohan.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].title", hasItem(qTitle)));

        // Vignesh cannot answer his own question
        mockMvc.perform(post("/api/v1/questions/" + qId + "/answers")
                        .header("Authorization", "Bearer " + vignesh.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerBody\":\"Self reply\"}"))
                .andExpect(status().isBadRequest());

        // 3. Ananya (first student) answers the question
        String replyText = "Use int[256] storing last-seen index so left jumps directly past the duplicate in O(1).";
        mockMvc.perform(post("/api/v1/questions/" + qId + "/answers")
                        .header("Authorization", "Bearer " + ananya.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerBody\":\"" + replyText + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.authorName").value("Ananya R"))
                .andExpect(jsonPath("$.data.answerBody").value(replyText));

        // 4. Question MUST disappear from ALL other students (both Rohan & Ananya)
        mockMvc.perform(get("/api/v1/questions/public")
                        .header("Authorization", "Bearer " + rohan.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].title", not(hasItem(qTitle))));

        mockMvc.perform(get("/api/v1/questions/public")
                        .header("Authorization", "Bearer " + ananya.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].title", not(hasItem(qTitle))));

        // Second student attempting to answer must be rejected with 409 Conflict
        mockMvc.perform(post("/api/v1/questions/" + qId + "/answers")
                        .header("Authorization", "Bearer " + rohan.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"answerBody\":\"Late answer\"}"))
                .andExpect(status().isConflict());

        // Other students cannot access answered question details directly either
        mockMvc.perform(get("/api/v1/questions/" + qId)
                        .header("Authorization", "Bearer " + rohan.getToken()))
                .andExpect(status().isForbidden());

        // 5. Respective asking student (Vignesh) receives the reply directly
        mockMvc.perform(get("/api/v1/questions/" + qId)
                        .header("Authorization", "Bearer " + vignesh.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ANSWERED"))
                .andExpect(jsonPath("$.data.answerCount").value(1))
                .andExpect(jsonPath("$.data.answers[0].authorName").value("Ananya R"))
                .andExpect(jsonPath("$.data.answers[0].answerBody").value(replyText));

        mockMvc.perform(get("/api/v1/questions/mine")
                        .header("Authorization", "Bearer " + vignesh.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.questionId == " + qId + ")].answers[0].answerBody", hasItem(replyText)));
    }

    @Test
    void studentOnlyAuthAndProtectedEndpointsVerifyEndToEnd() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        // Unauthenticated requests are blocked (401)
        mockMvc.perform(get("/api/v1/analytics/dashboard"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/questions/public"))
                .andExpect(status().isUnauthorized());

        // Removed senior & alumni logins no longer exist
        assertThrows(ResourceNotFoundException.class,
                () -> authService.login(new AuthRequest("21CS010", null, null, "password123", null)));
        assertThrows(ResourceNotFoundException.class,
                () -> authService.login(new AuthRequest("19CS002", null, null, "password123", null)));

        // Student login works & returns STUDENT role
        AuthResponse login = authService.login(new AuthRequest("23CS101", null, null, "password123", null));
        assertEquals(Role.STUDENT, login.getRole());

        mockMvc.perform(get("/api/v1/analytics/dashboard")
                        .header("Authorization", "Bearer " + login.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.regNo").value("23CS101"))
                .andExpect(jsonPath("$.data.totalDsaSolved").value(20));

        // Legacy senior/alumni endpoint is gone / denied
        mockMvc.perform(get("/api/v1/alumni")
                        .header("Authorization", "Bearer " + login.getToken()))
                .andExpect(status().is4xxClientError());
    }
}
