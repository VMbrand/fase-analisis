package com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.validation.domain.model.ValidationEvidence;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ValidationEvidenceRepository extends JpaRepository<ValidationEvidence, Long> {
    List<ValidationEvidence> findByCustomerId(Long customerId);
    List<ValidationEvidence> findByPilotId(Long pilotId);
}
