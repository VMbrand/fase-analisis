package com.maximo.device;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Device Service Application
 * 
 * Responsabilidades:
 * - Registro de dispositivos (ESP32, relays, sensores)
 * - Health checks y status updates
 * - Tracking de versiones de firmware
 * - Metadata de dispositivos
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.maximo.device", "com.maximo.shared"})
@EnableJpaRepositories(basePackages = {"com.maximo.device.repository"})
public class DeviceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeviceServiceApplication.class, args);
    }
}
