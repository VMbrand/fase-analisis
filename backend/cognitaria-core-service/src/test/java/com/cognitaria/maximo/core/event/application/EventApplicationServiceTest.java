package com.cognitaria.maximo.core.event.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.cognitaria.maximo.core.event.application.usecase.DeviceEventService;
import com.cognitaria.maximo.core.event.domain.model.DeviceEvent;
import com.cognitaria.maximo.core.event.domain.model.EventCategory;
import com.cognitaria.maximo.core.event.infrastructure.persistence.jpa.repository.DeviceEventRepository;
import com.cognitaria.maximo.core.learning.application.usecase.EventLearningRecorder;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class EventApplicationServiceTest {
    @Test
    void receivesEsp32ClapEvent() {
        DeviceEventRepository repository = Mockito.mock(DeviceEventRepository.class);
        when(repository.save(any(DeviceEvent.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DeviceEventService service = new DeviceEventService(
            repository, new ObjectMapper(), Mockito.mock(EventLearningRecorder.class));
        DeviceEvent event = service.receiveEvent(new DeviceEventService.ReceiveDeviceEvent(
            "esp32_01",
            "clap_detected",
            1.0,
            Instant.ofEpochSecond(1715000000L),
            Map.of("pin", 33),
            Map.of("firmwareVersion", "0.3.0"),
            "ESP32",
            "HUMAN_INTERACTION"
        ));

        assertThat(event.getDeviceId()).isEqualTo("esp32_01");
        assertThat(event.getEventType()).isEqualTo("clap_detected");
        assertThat(event.getCategory()).isEqualTo(EventCategory.HUMAN_INTERACTION);
        assertThat(event.getPayloadJson()).contains("\"value\":1.0");
    }
}
