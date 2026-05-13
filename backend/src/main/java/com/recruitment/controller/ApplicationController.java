package com.recruitment.controller;

import com.recruitment.dto.ApplicationDto;
import com.recruitment.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/apply/{jobId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<ApplicationDto.Response> apply(@PathVariable Long jobId,
                                                          @RequestBody ApplicationDto.Request request) {
        return ResponseEntity.ok(applicationService.applyForJob(jobId, request));
    }

    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Page<ApplicationDto.Response>> getMyApplications(Pageable pageable) {
        return ResponseEntity.ok(applicationService.getMyApplications(pageable));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<ApplicationDto.Response>> getJobApplications(@PathVariable Long jobId,
                                                                              Pageable pageable) {
        return ResponseEntity.ok(applicationService.getJobApplications(jobId, pageable));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<ApplicationDto.Response> updateStatus(@PathVariable Long id,
                                                                 @RequestParam String status) {
        return ResponseEntity.ok(applicationService.updateStatus(id, status));
    }
}
