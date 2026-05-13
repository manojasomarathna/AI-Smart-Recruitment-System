package com.recruitment.controller;

import com.recruitment.dto.JobDto;
import com.recruitment.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping("/public")
    public ResponseEntity<Page<JobDto.Response>> getActiveJobs(
            @RequestParam(required = false) String keyword, Pageable pageable) {
        return ResponseEntity.ok(jobService.getActiveJobs(keyword, pageable));
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<JobDto.Response> getJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<JobDto.Response> createJob(@Valid @RequestBody JobDto.Request request) {
        return ResponseEntity.ok(jobService.createJob(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<JobDto.Response> updateJob(@PathVariable Long id,
                                                      @Valid @RequestBody JobDto.Request request) {
        return ResponseEntity.ok(jobService.updateJob(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Void> deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my-jobs")
    @PreAuthorize("hasRole('RECRUITER') or hasRole('ADMIN')")
    public ResponseEntity<Page<JobDto.Response>> getMyJobs(Pageable pageable) {
        return ResponseEntity.ok(jobService.getMyJobs(pageable));
    }
}
