package com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.validation.domain.model.Opportunity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OpportunityRepository extends JpaRepository<Opportunity, Long> {
    List<Opportunity> findByCustomerId(Long customerId);
}
