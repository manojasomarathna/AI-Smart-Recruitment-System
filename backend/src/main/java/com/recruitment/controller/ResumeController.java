package com.recruitment.controller;

import com.recruitment.model.Resume;
import com.recruitment.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping("/upload")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Resume> uploadResume(@RequestParam("file") MultipartFile file) throws Exception {
        if (!file.getContentType().equals("application/pdf")) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(resumeService.uploadResume(file));
    }

    @GetMapping("/my-resume")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<Resume> getMyResume() {
        return ResponseEntity.ok(resumeService.getMyResume());
    }
}
