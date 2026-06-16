package com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.validation.domain.model.PotentialCustomer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PotentialCustomerRepository extends JpaRepository<PotentialCustomer, Long> {
}
