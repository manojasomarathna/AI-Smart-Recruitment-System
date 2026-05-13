package com.recruitment.repository;

import com.recruitment.model.AiFeedback;
import com.recruitment.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AiFeedbackRepository extends JpaRepository<AiFeedback, Long> {
    Optional<AiFeedback> findByApplication(Application application);
}
