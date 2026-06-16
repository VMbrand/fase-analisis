package com.cognitaria.maximo.core.validation.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.cognitaria.maximo.core.validation.domain.model.PotentialCustomer;
import com.cognitaria.maximo.core.learning.application.usecase.PilotLearningRecorder;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.InterviewRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.LetterOfIntentRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.OpportunityRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.PainPointRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.PilotMetricRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.PilotRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.PotentialCustomerRepository;
import com.cognitaria.maximo.core.validation.infrastructure.persistence.jpa.repository.ValidationEvidenceRepository;
import org.junit.jupiter.api.Test;

class ValidationServiceTest {

    @Test
    void createsPotentialCustomer() {
        PotentialCustomerRepository customers = mock(PotentialCustomerRepository.class);
        when(customers.save(any(PotentialCustomer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ValidationService service = new ValidationService(
                customers,
                mock(InterviewRepository.class),
                mock(PainPointRepository.class),
                mock(OpportunityRepository.class),
                mock(LetterOfIntentRepository.class),
                mock(PilotRepository.class),
                mock(PilotMetricRepository.class),
                mock(ValidationEvidenceRepository.class),
                mock(PilotLearningRecorder.class));

        PotentialCustomer customer = service.createPotentialCustomer(new ValidationService.CreatePotentialCustomer(
                "Clinica Horizonte", "Laura Mesa", "laura@example.com", "3000000000", "Salud", "Bogota"));

        assertThat(customer.getName()).isEqualTo("Clinica Horizonte");
        assertThat(customer.getSegment()).isEqualTo("Salud");
        assertThat(customer.getStatus()).isEqualTo("DISCOVERY");
    }
}
