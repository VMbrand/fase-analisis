package com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.validation.domain.model.Interview;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
