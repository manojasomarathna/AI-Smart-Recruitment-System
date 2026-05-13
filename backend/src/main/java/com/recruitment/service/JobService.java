package com.recruitment.service;

import com.recruitment.dto.JobDto;
import com.recruitment.model.Job;
import com.recruitment.model.User;
import com.recruitment.repository.ApplicationRepository;
import com.recruitment.repository.JobRepository;
import com.recruitment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;

    public Page<JobDto.Response> getActiveJobs(String keyword, Pageable pageable) {
        Page<Job> jobs = (keyword != null && !keyword.isBlank())
                ? jobRepository.searchJobs(keyword, pageable)
                : jobRepository.findByStatus(Job.JobStatus.ACTIVE, pageable);
        return jobs.map(this::toResponse);
    }

    public JobDto.Response getJobById(Long id) {
        Job job = findJobById(id);
        return toResponse(job);
    }

    public JobDto.Response createJob(JobDto.Request request) {
        User recruiter = getCurrentUser();
        Job job = Job.builder()
                .title(request.getTitle())
                .company(request.getCompany())
                .location(request.getLocation())
                .jobType(request.getJobType())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .salaryRange(request.getSalaryRange())
                .deadline(request.getDeadline())
                .postedBy(recruiter)
                .build();
        return toResponse(jobRepository.save(job));
    }

    public JobDto.Response updateJob(Long id, JobDto.Request request) {
        Job job = findJobById(id);
        User currentUser = getCurrentUser();

        if (!job.getPostedBy().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Not authorized to update this job");
        }

        job.setTitle(request.getTitle());
        job.setCompany(request.getCompany());
        job.setLocation(request.getLocation());
        job.setJobType(request.getJobType());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setSalaryRange(request.getSalaryRange());
        job.setDeadline(request.getDeadline());

        return toResponse(jobRepository.save(job));
    }

    public void deleteJob(Long id) {
        Job job = findJobById(id);
        User currentUser = getCurrentUser();
        if (!job.getPostedBy().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("Not authorized to delete this job");
        }
        jobRepository.delete(job);
    }

    public Page<JobDto.Response> getMyJobs(Pageable pageable) {
        User recruiter = getCurrentUser();
        return jobRepository.findByPostedBy(recruiter, pageable).map(this::toResponse);
    }

    private Job findJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found: " + id));
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private JobDto.Response toResponse(Job job) {
        long appCount = applicationRepository.findByJob(job, Pageable.unpaged()).getTotalElements();
        return JobDto.Response.builder()
                .id(job.getId())
                .title(job.getTitle())
                .company(job.getCompany())
                .location(job.getLocation())
                .jobType(job.getJobType() != null ? job.getJobType().name() : null)
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .salaryRange(job.getSalaryRange())
                .status(job.getStatus().name())
                .postedBy(job.getPostedBy() != null ? job.getPostedBy().getFullName() : null)
                .createdAt(job.getCreatedAt())
                .deadline(job.getDeadline())
                .applicationCount(appCount)
                .build();
    }
}
