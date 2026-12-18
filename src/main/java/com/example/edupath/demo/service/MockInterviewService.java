package com.example.edupath.demo.service;

import com.example.edupath.demo.dto.MockInterviewDto;
import com.example.edupath.demo.exception.ResourceNotFoundException;
import com.example.edupath.demo.model.MockInterview;
import com.example.edupath.demo.model.User;
import com.example.edupath.demo.repository.MockInterviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class MockInterviewService {

    private final CurrentUserResolver userResolver;
    private final MockInterviewRepository mockRepository;

    public MockInterviewService(
            CurrentUserResolver userResolver,
            MockInterviewRepository mockRepository
    ) {
        this.userResolver = userResolver;
        this.mockRepository = mockRepository;
    }

    @Transactional(readOnly = true)
    public List<MockInterviewDto> listMyInterviews(String email) {
        User user = userResolver.requireByEmail(email);
        return mockRepository.findByUser_IdOrderByInterviewDateDescCreatedAtDesc(user.getId()).stream()
                .map(MockInterviewDto::fromEntity)
                .toList();
    }

    public MockInterviewDto createSelfLogged(String email, MockInterviewDto dto) {
        User user = userResolver.requireByEmail(email);
        MockInterview entity = new MockInterview(
                user,
                null,
                dto.getTitle().trim(),
                dto.getCompanyTarget(),
                dto.getRoundType(),
                dto.getInterviewerName() != null && !dto.getInterviewerName().isBlank() ? dto.getInterviewerName() : "Self / Peer Mock",
                dto.getInterviewerType() != null ? dto.getInterviewerType() : "PEER",
                safeScore(dto.getProblemSolvingScore()),
                safeScore(dto.getCodeQualityScore()),
                safeScore(dto.getCsFundamentalsScore()),
                safeScore(dto.getCommunicationScore()),
                dto.getStrengths(),
                dto.getImprovementAreas(),
                dto.getActionItems(),
                "PEER".equalsIgnoreCase(dto.getInterviewerType()),
                dto.getInterviewDate() != null ? dto.getInterviewDate() : LocalDate.now()
        );
        return MockInterviewDto.fromEntity(mockRepository.save(entity));
    }

    public void deleteInterview(String email, Long id) {
        User user = userResolver.requireByEmail(email);
        MockInterview interview = mockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mock interview not found: " + id));
        userResolver.assertOwnerOrAdmin(interview.getUser(), user, "mock interview");
        mockRepository.delete(interview);
    }

    private int safeScore(Integer v) {
        return v != null ? Math.max(0, Math.min(100, v)) : 70;
    }
}
