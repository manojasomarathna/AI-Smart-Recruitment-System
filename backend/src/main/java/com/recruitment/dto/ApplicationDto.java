package com.recruitment.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

public class ApplicationDto {

    @Data
    public static class Request {
        private String coverLetter;
    }

    @Data
    @Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class Response {
        private Long id;
        private Long jobId;
        private String jobTitle;
        private String company;
        private String candidateName;
        private String candidateEmail;
        private String status;
        private String coverLetter;
        private LocalDateTime appliedAt;
        private AiFeedbackDto aiFeedback;
    }

    @Data
    @Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class AiFeedbackDto {
        private Double matchScore;
        private String skillsMatched;
        private String skillsMissing;
        private String summary;
        private String interviewQuestions;
        private String aiCoverLetter;
    }
}
