package com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.validation.domain.model.PilotMetric;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PilotMetricRepository extends JpaRepository<PilotMetric, Long> {
    List<PilotMetric> findByPilotId(Long pilotId);
}
