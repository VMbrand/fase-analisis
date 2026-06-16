package com.cognitaria.maximo.core.knowledge.infrastructure.persistence.jpa.repository;

import com.cognitaria.maximo.core.knowledge.domain.model.LessonLearned;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonLearnedRepository extends JpaRepository<LessonLearned, Long> {
}
