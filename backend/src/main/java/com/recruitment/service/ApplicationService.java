package com.recruitment.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.ai.OpenAiIntegrationService;
import com.recruitment.dto.ApplicationDto;
import com.recruitment.model.*;
import com.recruitment.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final AiFeedbackRepository aiFeedbackRepository;
    private final OpenAiIntegrationService aiService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ApplicationDto.Response applyForJob(Long jobId, ApplicationDto.Request request) {
        User candidate = getCurrentUser();
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (applicationRepository.existsByCandidateAndJob(candidate, job)) {
            throw new RuntimeException("Already applied for this job");
        }

        Application application = Application.builder()
                .job(job)
                .candidate(candidate)
                .coverLetter(request.getCoverLetter())
                .build();

        application = applicationRepository.save(application);
        AiFeedback feedback = generateAiFeedback(application, candidate, job);

        return toResponse(application, feedback);
    }

    public Page<ApplicationDto.Response> getMyApplications(Pageable pageable) {
        User candidate = getCurrentUser();
        return applicationRepository.findByCandidate(candidate, pageable)
                .map(app -> toResponse(app, aiFeedbackRepository.findByApplication(app).orElse(null)));
    }

    public Page<ApplicationDto.Response> getJobApplications(Long jobId, Pageable pageable) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        return applicationRepository.findByJob(job, pageable)
                .map(app -> toResponse(app, aiFeedbackRepository.findByApplication(app).orElse(null)));
    }

    public ApplicationDto.Response updateStatus(Long applicationId, String status) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        application.setStatus(Application.ApplicationStatus.valueOf(status));
        applicationRepository.save(application);
        return toResponse(application, aiFeedbackRepository.findByApplication(application).orElse(null));
    }

    private AiFeedback generateAiFeedback(Application application, User candidate, Job job) {
        Resume resume = resumeRepository.findByUser(candidate).orElse(null);
        if (resume == null || resume.getExtractedText() == null) return null;

        try {
            String matchJson = aiService.analyzeJobMatch(
                    resume.getExtractedText(), job.getDescription(), job.getRequirements());

            JsonNode node = objectMapper.readTree(matchJson);
            double score = node.path("matchScore").asDouble(0);
            String matched = node.path("skillsMatched").asText("");
            String missing = node.path("skillsMissing").asText("");
            String summary = node.path("summary").asText("");

            String questions = aiService.generateInterviewQuestions(
                    job.getTitle(), job.getDescription(), resume.getExtractedSkills());

            String coverLetter = aiService.generateCoverLetter(
                    candidate.getFullName(), job.getTitle(), job.getCompany(),
                    resume.getAiSummary(), job.getDescription());

            AiFeedback feedback = AiFeedback.builder()
                    .application(application)
                    .matchScore(score)
                    .skillsMatched(matched)
                    .skillsMissing(missing)
                    .summary(summary)
                    .interviewQuestions(questions)
                    .aiCoverLetter(coverLetter)
                    .build();

            return aiFeedbackRepository.save(feedback);
        } catch (Exception e) {
            log.error("AI feedback generation failed: {}", e.getMessage());
            return null;
        }
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private ApplicationDto.Response toResponse(Application app, AiFeedback feedback) {
        ApplicationDto.Response.ResponseBuilder builder = ApplicationDto.Response.builder()
                .id(app.getId())
                .jobId(app.getJob().getId())
                .jobTitle(app.getJob().getTitle())
                .company(app.getJob().getCompany())
                .candidateName(app.getCandidate().getFullName())
                .candidateEmail(app.getCandidate().getEmail())
                .status(app.getStatus().name())
                .coverLetter(app.getCoverLetter())
                .appliedAt(app.getAppliedAt());

        if (feedback != null) {
            builder.aiFeedback(ApplicationDto.AiFeedbackDto.builder()
                    .matchScore(feedback.getMatchScore())
                    .skillsMatched(feedback.getSkillsMatched())
                    .skillsMissing(feedback.getSkillsMissing())
                    .summary(feedback.getSummary())
                    .interviewQuestions(feedback.getInterviewQuestions())
                    .aiCoverLetter(feedback.getAiCoverLetter())
                    .build());
        }

        return builder.build();
    }
}
