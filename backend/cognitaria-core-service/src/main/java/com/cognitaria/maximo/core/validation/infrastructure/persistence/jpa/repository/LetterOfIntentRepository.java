package com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.validation.domain.model.LetterOfIntent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LetterOfIntentRepository extends JpaRepository<LetterOfIntent, Long> {
    List<LetterOfIntent> findByCustomerId(Long customerId);
}
