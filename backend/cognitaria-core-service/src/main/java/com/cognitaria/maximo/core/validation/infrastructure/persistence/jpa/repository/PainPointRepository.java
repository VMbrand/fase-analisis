package com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.validation.domain.model.PainPoint;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PainPointRepository extends JpaRepository<PainPoint, Long> {
    List<PainPoint> findByCustomerId(Long customerId);
    List<PainPoint> findByInterviewId(Long interviewId);
}
