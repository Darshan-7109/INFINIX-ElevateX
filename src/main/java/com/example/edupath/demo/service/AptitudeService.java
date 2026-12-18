package com.example.edupath.demo.service;

import com.example.edupath.demo.dto.AptitudeRecordDto;
import com.example.edupath.demo.exception.ResourceNotFoundException;
import com.example.edupath.demo.model.AptitudeRecord;
import com.example.edupath.demo.model.User;
import com.example.edupath.demo.repository.AptitudeRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class AptitudeService {

    private final CurrentUserResolver userResolver;
    private final AptitudeRecordRepository aptitudeRepository;

    public AptitudeService(CurrentUserResolver userResolver, AptitudeRecordRepository aptitudeRepository) {
        this.userResolver = userResolver;
        this.aptitudeRepository = aptitudeRepository;
    }

    @Transactional(readOnly = true)
    public List<AptitudeRecordDto> listRecords(String email, String category) {
        User user = userResolver.requireByEmail(email);
        return aptitudeRepository.findByUser_IdOrderByAttemptedDateDescCreatedAtDesc(user.getId()).stream()
                .filter(a -> category == null || category.isBlank() || category.equalsIgnoreCase("ALL")
                        || a.getCategory().equalsIgnoreCase(category))
                .map(AptitudeRecordDto::fromEntity)
                .toList();
    }

    public AptitudeRecordDto logRecord(String email, AptitudeRecordDto dto) {
        User user = userResolver.requireByEmail(email);
        if (dto.getCorrectAnswers() > dto.getTotalQuestions()) {
            throw new IllegalArgumentException("Correct answers cannot exceed total questions");
        }
        AptitudeRecord record = new AptitudeRecord(
                user,
                dto.getTestName().trim(),
                dto.getCategory(),
                dto.getSubTopic() != null ? dto.getSubTopic().trim() : null,
                dto.getTotalQuestions(),
                dto.getCorrectAnswers(),
                dto.getTimeTakenMinutes(),
                dto.getTimeLimitMinutes(),
                dto.getWeakTopicsNotes() != null ? dto.getWeakTopicsNotes().trim() : null,
                dto.getAttemptedDate() != null ? dto.getAttemptedDate() : LocalDate.now()
        );
        return AptitudeRecordDto.fromEntity(aptitudeRepository.save(record));
    }

    public void deleteRecord(String email, Long id) {
        User user = userResolver.requireByEmail(email);
        AptitudeRecord record = aptitudeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aptitude record not found: " + id));
        userResolver.assertOwnerOrAdmin(record.getUser(), user, "aptitude record");
        aptitudeRepository.delete(record);
    }
}
