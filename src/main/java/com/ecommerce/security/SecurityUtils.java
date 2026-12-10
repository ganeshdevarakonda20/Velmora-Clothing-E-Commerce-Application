package com.ecommerce.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.ecommerce.entity.User;
import com.ecommerce.repository.UserRepository;

@Component
public class SecurityUtils {

    @Autowired
    private UserRepository userRepository;

    public Authentication getAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new AccessDeniedException("Authentication is required.");
        }
        return auth;
    }

    public boolean isAdmin() {
        Authentication auth = getAuthentication();
        return auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    public User getCurrentUser() {
        Authentication auth = getAuthentication();
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new AccessDeniedException("Authenticated user not found."));
    }

    public void requireOwnerOrAdmin(int targetUserId) {
        if (isAdmin()) {
            return;
        }
        User currentUser = getCurrentUser();
        if (currentUser.getUserId() != targetUserId) {
            throw new AccessDeniedException("You are not authorized to access this resource.");
        }
    }

    public void requireOwnerOrAdmin(String targetEmail) {
        if (isAdmin()) {
            return;
        }
        User currentUser = getCurrentUser();
        if (!currentUser.getEmail().equalsIgnoreCase(targetEmail)) {
            throw new AccessDeniedException("You are not authorized to access this resource.");
        }
    }
}
