package com.recruitment.service;

import com.recruitment.ai.OpenAiIntegrationService;
import com.recruitment.model.Resume;
import com.recruitment.model.User;
import com.recruitment.repository.ResumeRepository;
import com.recruitment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final OpenAiIntegrationService aiService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public Resume uploadResume(MultipartFile file) throws IOException {
        User user = getCurrentUser();

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path uploadPath = Paths.get(uploadDir);
        Files.createDirectories(uploadPath);
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath);

        String extractedText = extractTextFromPdf(filePath.toFile());
        String aiSummary = aiService.summarizeResume(extractedText);
        String skills = aiService.extractSkills(extractedText);

        Resume resume = resumeRepository.findByUser(user)
                .orElse(Resume.builder().user(user).build());

        resume.setFileName(file.getOriginalFilename());
        resume.setFilePath(filePath.toString());
        resume.setFileType(file.getContentType());
        resume.setFileSize(file.getSize());
        resume.setExtractedText(extractedText);
        resume.setAiSummary(aiSummary);
        resume.setExtractedSkills(skills);

        return resumeRepository.save(resume);
    }

    public Resume getMyResume() {
        User user = getCurrentUser();
        return resumeRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("No resume uploaded yet"));
    }

    private String extractTextFromPdf(File file) {
        try (PDDocument document = Loader.loadPDF(file)) {
            return new PDFTextStripper().getText(document);
        } catch (IOException e) {
            log.error("PDF extraction failed: {}", e.getMessage());
            return "";
        }
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
