package com.cognitaria.maximo.core.knowledge.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.knowledge.domain.model.Insight;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InsightRepository extends JpaRepository<Insight, Long> {
}
