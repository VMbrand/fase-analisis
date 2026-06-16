package com.cognitaria.maximo.core.knowledge.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.knowledge.domain.model.DecisionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DecisionRecordRepository extends JpaRepository<DecisionRecord, Long> {
}
