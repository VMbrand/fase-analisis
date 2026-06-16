package com.maximo.simulator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Event Simulator Application
 * 
 * Simula eventos desde diferentes fuentes sin depender del hardware físico
 * Permite desarrollar y testear el sistema completo localmente
 * 
 * Uso:
 * java -jar event-simulator.jar --simulate.type=clap --simulate.count=10
 * java -jar event-simulator.jar --simulate.type=motion --simulate.interval=5000
 * java -jar event-simulator.jar --simulate.type=interactive
 */
@SpringBootApplication(scanBasePackages = "com.maximo.simulator")
@Slf4j
public class EventSimulatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventSimulatorApplication.class, args);
    }

    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}
