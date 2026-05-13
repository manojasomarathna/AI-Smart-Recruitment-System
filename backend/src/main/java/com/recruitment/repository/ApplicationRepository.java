package com.recruitment.repository;

import com.recruitment.model.Application;
import com.recruitment.model.Job;
import com.recruitment.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    Page<Application> findByCandidate(User candidate, Pageable pageable);

    Page<Application> findByJob(Job job, Pageable pageable);

    Optional<Application> findByCandidateAndJob(User candidate, Job job);

    boolean existsByCandidateAndJob(User candidate, Job job);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.postedBy = :recruiter")
    long countByRecruiter(User recruiter);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.postedBy = :recruiter AND a.status = 'PENDING'")
    long countPendingByRecruiter(User recruiter);
}
