package com.recruitment.dto;

import com.recruitment.model.Job;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.time.LocalDateTime;

public class JobDto {

    @Data
    public static class Request {
        @NotBlank private String title;
        @NotBlank private String company;
        private String location;
        private Job.JobType jobType;
        @NotBlank private String description;
        private String requirements;
        private String salaryRange;
        private LocalDateTime deadline;
    }

    @Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class Response {
        private Long id;
        private String title;
        private String company;
        private String location;
        private String jobType;
        private String description;
        private String requirements;
        private String salaryRange;
        private String status;
        private String postedBy;
        private LocalDateTime createdAt;
        private LocalDateTime deadline;
        private long applicationCount;
    }
}
