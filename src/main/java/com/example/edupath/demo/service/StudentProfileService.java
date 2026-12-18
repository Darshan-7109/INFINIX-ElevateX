package com.example.edupath.demo.service;

import com.example.edupath.demo.dto.StudentProfileDto;
import com.example.edupath.demo.model.StudentProfile;
import com.example.edupath.demo.model.User;
import com.example.edupath.demo.repository.StudentProfileRepository;
import com.example.edupath.demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class StudentProfileService {

    private final CurrentUserResolver userResolver;
    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;

    public StudentProfileService(
            CurrentUserResolver userResolver,
            UserRepository userRepository,
            StudentProfileRepository profileRepository
    ) {
        this.userResolver = userResolver;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    public StudentProfileDto getMyProfile(String email) {
        User user = userResolver.requireByEmail(email);
        StudentProfile profile = profileRepository.findById(user.getId())
                .orElseGet(() -> profileRepository.save(new StudentProfile(user)));
        return StudentProfileDto.fromEntities(user, profile);
    }

    public StudentProfileDto updateMyProfile(String email, StudentProfileDto dto) {
        User user = userResolver.requireByEmail(email);
        if (dto.getName() != null && !dto.getName().isBlank()) {
            user.setName(dto.getName().trim());
            userRepository.save(user);
        }

        StudentProfile profile = profileRepository.findById(user.getId())
                .orElseGet(() -> new StudentProfile(user));

        profile.setDepartment(blankToNull(dto.getDepartment()));
        profile.setCurrentSemester(dto.getCurrentSemester());
        profile.setGraduationYear(dto.getGraduationYear());
        profile.setCgpa(dto.getCgpa());
        profile.setTargetRole(blankToNull(dto.getTargetRole()));
        profile.setTargetCompanies(blankToNull(dto.getTargetCompanies()));
        profile.setPreferredLanguage(blankToNull(dto.getPreferredLanguage()));
        profile.setGithubUrl(blankToNull(dto.getGithubUrl()));
        profile.setLeetcodeHandle(blankToNull(dto.getLeetcodeHandle()));
        profile.setLinkedinUrl(blankToNull(dto.getLinkedinUrl()));
        profile.setResumeUrl(blankToNull(dto.getResumeUrl()));
        profile.setDailyStudyHoursGoal(dto.getDailyStudyHoursGoal());
        profile.setBio(blankToNull(dto.getBio()));

        StudentProfile saved = profileRepository.save(profile);
        return StudentProfileDto.fromEntities(user, saved);
    }

    private String blankToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
