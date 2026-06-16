package com.maximo.simulator.cli;

import com.maximo.simulator.client.EventClient;
import com.maximo.simulator.event.EventGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * SimulatorCLI
 * 
 * Interfaz de línea de comandos para simular eventos
 * Permite crear eventos manualmente o en modo automático
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class SimulatorCLI implements CommandLineRunner {

    private final EventClient eventClient;
    private boolean isRunning = true;

    @Override
    public void run(String... args) throws Exception {
        log.info("🚀 Event Simulator CLI started");
        log.info("Type 'help' for commands");

        Scanner scanner = new Scanner(System.in);

        while (isRunning) {
            System.out.print("\n📡 simulator> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) continue;

            processCommand(input);
        }

        scanner.close();
    }

    /**
     * Procesar comando del usuario
     */
    private void processCommand(String input) {
        String[] parts = input.split("\\s+");
        String command = parts[0].toLowerCase();

        switch (command) {
            case "help" -> showHelp();
            case "clap" -> sendClapEvent(parts);
            case "motion" -> sendMotionEvent(parts);
            case "temp" -> sendTemperatureEvent(parts);
            case "button" -> sendButtonEvent(parts);
            case "custom" -> sendCustomEvent(parts);
            case "register" -> registerDevice(parts);
            case "heartbeat" -> recordHeartbeat(parts);
            case "batch" -> sendBatchEvents(parts);
            case "flood" -> floodEvents(parts);
            case "exit" -> exit();
            default -> System.out.println("❌ Unknown command. Type 'help' for commands.");
        }
    }

    /**
     * Mostrar ayuda
     */
    private void showHelp() {
        System.out.println("""
            
            📖 Available Commands:
            
            SINGLE EVENTS:
            ├─ clap <deviceId> [count]
            │  └─ Send clap detection event(s)
            │     Example: clap esp32_01
            │     Example: clap esp32_01 5
            │
            ├─ motion <deviceId> [count]
            │  └─ Send motion detection event(s)
            │
            ├─ temp <deviceId> [count]
            │  └─ Send temperature event(s)
            │
            ├─ button <deviceId> [count]
            │  └─ Send button press event(s)
            │
            └─ custom <deviceId> <eventType> <payload_json>
               └─ Send custom event
               Example: custom esp32_01 sensor.alert '{"level":"high"}'
            
            DEVICE MANAGEMENT:
            ├─ register <deviceId> <type> <location>
            │  └─ Register a new device
            │     Example: register esp32_01 clap_detector living_room
            │
            └─ heartbeat <deviceId>
               └─ Send heartbeat for device
            
            BATCH OPERATIONS:
            ├─ batch <type> <count>
            │  └─ Send multiple events in batch
            │     Example: batch clap 10
            │
            └─ flood <type> <count> <interval_ms>
               └─ Send events in rapid succession
               Example: flood motion 20 500
            
            UTILITY:
            ├─ help
            │  └─ Show this help message
            │
            └─ exit
               └─ Exit simulator
            
            🎯 Examples:
            
            # Simulate a single clap
            clap esp32_01
            
            # Simulate 5 claps in sequence
            clap esp32_01 5
            
            # Register device and send events
            register esp32_01 clap_detector living_room
            clap esp32_01 3
            
            # Simulate motion burst
            flood motion 10 1000
            
            # Custom event
            custom sensor_01 battery.low '{"percentage":15}'
            """);
    }

    /**
     * Enviar evento de clap
     */
    private void sendClapEvent(String[] parts) {
        if (parts.length < 2) {
            System.out.println("❌ Usage: clap <deviceId> [count]");
            return;
        }

        String deviceId = parts[1];
        int count = parts.length > 2 ? Integer.parseInt(parts[2]) : 1;

        System.out.println("🎯 Sending " + count + " clap event(s) from " + deviceId);

        for (int i = 0; i < count; i++) {
            EventGenerator.SimulatedEvent event = EventGenerator.generateClapEvent(deviceId);
            eventClient.sendEvent(event);
            System.out.println("  ✓ Event " + (i + 1) + ": " + event.getEventId());

            if (i < count - 1) {
                try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }
    }

    /**
     * Enviar evento de movimiento
     */
    private void sendMotionEvent(String[] parts) {
        if (parts.length < 2) {
            System.out.println("❌ Usage: motion <deviceId> [count]");
            return;
        }

        String deviceId = parts[1];
        int count = parts.length > 2 ? Integer.parseInt(parts[2]) : 1;

        System.out.println("🎯 Sending " + count + " motion event(s) from " + deviceId);

        for (int i = 0; i < count; i++) {
            EventGenerator.SimulatedEvent event = EventGenerator.generateMotionEvent(deviceId);
            eventClient.sendEvent(event);
            System.out.println("  ✓ Event " + (i + 1) + ": " + event.getEventId());

            if (i < count - 1) {
                try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }
    }

    /**
     * Enviar evento de temperatura
     */
    private void sendTemperatureEvent(String[] parts) {
        if (parts.length < 2) {
            System.out.println("❌ Usage: temp <deviceId> [count]");
            return;
        }

        String deviceId = parts[1];
        int count = parts.length > 2 ? Integer.parseInt(parts[2]) : 1;

        System.out.println("🎯 Sending " + count + " temperature event(s) from " + deviceId);

        for (int i = 0; i < count; i++) {
            EventGenerator.SimulatedEvent event = EventGenerator.generateTemperatureEvent(deviceId);
            eventClient.sendEvent(event);
            System.out.println("  ✓ Event " + (i + 1) + ": " + event.getEventId());

            if (i < count - 1) {
                try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }
    }

    /**
     * Enviar evento de botón
     */
    private void sendButtonEvent(String[] parts) {
        if (parts.length < 2) {
            System.out.println("❌ Usage: button <deviceId> [count]");
            return;
        }

        String deviceId = parts[1];
        int count = parts.length > 2 ? Integer.parseInt(parts[2]) : 1;

        System.out.println("🎯 Sending " + count + " button event(s) from " + deviceId);

        for (int i = 0; i < count; i++) {
            EventGenerator.SimulatedEvent event = EventGenerator.generateButtonEvent(deviceId);
            eventClient.sendEvent(event);
            System.out.println("  ✓ Event " + (i + 1) + ": " + event.getEventId());

            if (i < count - 1) {
                try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }
    }

    /**
     * Enviar evento personalizado
     */
    private void sendCustomEvent(String[] parts) {
        if (parts.length < 4) {
            System.out.println("❌ Usage: custom <deviceId> <eventType> <payload_json>");
            return;
        }

        String deviceId = parts[1];
        String eventType = parts[2];
        String payloadJson = parts[3];

        System.out.println("🎯 Sending custom event: " + eventType);

        try {
            Map<String, Object> payload = parseJson(payloadJson);
            EventGenerator.SimulatedEvent event = 
                EventGenerator.generateCustomEvent(deviceId, eventType, payload);
            eventClient.sendEvent(event);
            System.out.println("  ✓ Event sent: " + event.getEventId());
        } catch (Exception ex) {
            System.out.println("❌ Error parsing JSON: " + ex.getMessage());
        }
    }

    /**
     * Registrar dispositivo
     */
    private void registerDevice(String[] parts) {
        if (parts.length < 4) {
            System.out.println("❌ Usage: register <deviceId> <type> <location>");
            return;
        }

        String deviceId = parts[1];
        String type = parts[2];
        String location = parts[3];

        System.out.println("📝 Registering device: " + deviceId);

        eventClient.registerDevice(deviceId, type, location)
            .subscribe(
                response -> System.out.println("  ✓ Device registered successfully"),
                error -> System.out.println("  ❌ Error: " + error.getMessage())
            );
    }

    /**
     * Registrar heartbeat
     */
    private void recordHeartbeat(String[] parts) {
        if (parts.length < 2) {
            System.out.println("❌ Usage: heartbeat <deviceId>");
            return;
        }

        String deviceId = parts[1];
        System.out.println("💓 Recording heartbeat for: " + deviceId);

        eventClient.recordHeartbeat(deviceId);
        System.out.println("  ✓ Heartbeat recorded");
    }

    /**
     * Enviar batch de eventos
     */
    private void sendBatchEvents(String[] parts) {
        if (parts.length < 3) {
            System.out.println("❌ Usage: batch <type> <count>");
            System.out.println("   Types: clap, motion, temp, button");
            return;
        }

        String type = parts[1].toLowerCase();
        int count = Integer.parseInt(parts[2]);
        String deviceId = "sim_" + type + "_01";

        System.out.println("📦 Sending batch of " + count + " " + type + " events");

        for (int i = 0; i < count; i++) {
            EventGenerator.SimulatedEvent event = switch (type) {
                case "clap" -> EventGenerator.generateClapEvent(deviceId);
                case "motion" -> EventGenerator.generateMotionEvent(deviceId);
                case "temp" -> EventGenerator.generateTemperatureEvent(deviceId);
                case "button" -> EventGenerator.generateButtonEvent(deviceId);
                default -> null;
            };

            if (event != null) {
                eventClient.sendEvent(event);
                System.out.println("  " + (i + 1) + "/" + count + " ✓");
            }

            if (i < count - 1) {
                try { Thread.sleep(200); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }

        System.out.println("✅ Batch complete!");
    }

    /**
     * Flood: enviar eventos rápidamente
     */
    private void floodEvents(String[] parts) {
        if (parts.length < 4) {
            System.out.println("❌ Usage: flood <type> <count> <interval_ms>");
            System.out.println("   Example: flood clap 50 100");
            return;
        }

        String type = parts[1].toLowerCase();
        int count = Integer.parseInt(parts[2]);
        long interval = Long.parseLong(parts[3]);
        String deviceId = "flood_" + type;

        System.out.println("⚡ Flooding " + count + " " + type + " events every " + interval + "ms");

        for (int i = 0; i < count; i++) {
            EventGenerator.SimulatedEvent event = switch (type) {
                case "clap" -> EventGenerator.generateClapEvent(deviceId);
                case "motion" -> EventGenerator.generateMotionEvent(deviceId);
                case "temp" -> EventGenerator.generateTemperatureEvent(deviceId);
                case "button" -> EventGenerator.generateButtonEvent(deviceId);
                default -> null;
            };

            if (event != null) {
                eventClient.sendEvent(event);
                System.out.print("\r  Progress: " + (i + 1) + "/" + count);
            }

            if (i < count - 1) {
                try { Thread.sleep(interval); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        }

        System.out.println("\n✅ Flood complete!");
    }

    /**
     * Salir del simulador
     */
    private void exit() {
        System.out.println("👋 Exiting Event Simulator...");
        isRunning = false;
    }

    /**
     * Parser JSON simple
     */
    private Map<String, Object> parseJson(String json) throws Exception {
        // Implementación simple - en producción usar Jackson
        Map<String, Object> map = new HashMap<>();
        json = json.replaceAll("[{}'\"]", "");
        String[] pairs = json.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.split(":");
            if (keyValue.length == 2) {
                map.put(keyValue[0].trim(), keyValue[1].trim());
            }
        }
        return map;
    }
}
