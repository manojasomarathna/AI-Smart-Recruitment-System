package com.recruitment.controller;

import com.recruitment.model.User;
import com.recruitment.repository.ApplicationRepository;
import com.recruitment.repository.JobRepository;
import com.recruitment.repository.UserRepository;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    @GetMapping("/recruiter")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<RecruiterStats> getRecruiterDashboard() {
        User recruiter = getCurrentUser();
        return ResponseEntity.ok(RecruiterStats.builder()
                .totalJobs(jobRepository.countByPostedBy(recruiter))
                .totalApplications(applicationRepository.countByRecruiter(recruiter))
                .pendingApplications(applicationRepository.countPendingByRecruiter(recruiter))
                .build());
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminStats> getAdminDashboard() {
        return ResponseEntity.ok(AdminStats.builder()
                .totalUsers(userRepository.count())
                .totalJobs(jobRepository.count())
                .totalApplications(applicationRepository.count())
                .build());
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Data @Builder
    public static class RecruiterStats {
        private long totalJobs;
        private long totalApplications;
        private long pendingApplications;
    }

    @Data @Builder
    public static class AdminStats {
        private long totalUsers;
        private long totalJobs;
        private long totalApplications;
    }
}
