package com.example.edupath.demo.service;

import com.example.edupath.demo.exception.ResourceNotFoundException;
import com.example.edupath.demo.model.User;
import com.example.edupath.demo.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserResolver {

    private final UserRepository userRepository;

    public CurrentUserResolver(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User requireByEmail(String email) {
        if (email == null || email.isBlank() || "anonymousUser".equals(email)) {
            throw new AccessDeniedException("Authentication required");
        }
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found: " + email));
    }

    public void assertOwnerOrAdmin(User owner, User requester, String entityLabel) {
        if (!owner.getId().equals(requester.getId())) {
            throw new AccessDeniedException("You can only modify your own " + entityLabel);
        }
    }
}
