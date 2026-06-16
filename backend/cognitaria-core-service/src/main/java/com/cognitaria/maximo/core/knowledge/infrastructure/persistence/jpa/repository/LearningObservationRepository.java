package com.cognitaria.maximo.core.knowledge.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.knowledge.domain.model.LearningObservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningObservationRepository extends JpaRepository<LearningObservation, Long> {
}
