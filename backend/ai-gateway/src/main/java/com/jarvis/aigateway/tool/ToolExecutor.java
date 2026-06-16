package com.jarvis.aigateway.tool;

import com.jarvis.aigateway.dto.ToolExecutionResult;
import com.jarvis.aigateway.security.AiActionValidator;
import com.jarvis.aigateway.service.BackendHttpClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ToolExecutor {
    private final ToolRegistry toolRegistry;
    private final AiActionValidator actionValidator;
    private final BackendHttpClient backendHttpClient;

    public ToolExecutionResult execute(String name, Map<String, Object> arguments, String role, boolean confirmed) {
        ToolDefinition tool = toolRegistry.get(name);
        actionValidator.validate(tool, role, confirmed);

        Map<String, Object> safeArguments = arguments == null ? Map.of() : arguments;
        try {
            return switch (name) {
                case "get_system_status" -> result(name, "SUCCESS", "System status resolved through real health checks", backendHttpClient.systemStatus());
                case "get_last_events" -> result(name, "SUCCESS", "Recent events loaded from Event Service", backendHttpClient.getLastEvents(safeArguments));
                case "read_temperature" -> sensorResult(name, "temperature", "temperature.changed", "temperature", safeArguments);
                case "read_distance" -> sensorResult(name, "distance", "distance.changed", "distance", safeArguments);
                case "display_oled", "turn_on_led", "turn_off_led", "activate_relay" -> result(name, "QUEUED", "Actuator command accepted as abstraction only; hardware adapter is not connected yet", Map.of(
                    "mode", "simulated",
                    "arguments", safeArguments,
                    "requiresHardwareAdapter", true,
                    "hardwareCoupled", false
                ));
                case "create_automation" -> result(name, "SUCCESS", "Automation processed by dry-run or Automation Service", backendHttpClient.createAutomation(safeArguments));
                default -> result(name, "FAILED", "No executor branch for tool", Map.of("mode", "failed"));
            };
        } catch (Exception ex) {
            String friendlyError = ex.getMessage() == null ? "Error no especificado" : ex.getMessage();
            log.warn("Tool {} failed: {}", name, friendlyError);
            return result(name, "FAILED", "Tool failed in controlled mode; conversation can continue", Map.of(
                "mode", "failed",
                "arguments", safeArguments,
                "error", friendlyError,
                "errorType", ex.getClass().getSimpleName(),
                "hint", toolHint(name)
            ));
        }
    }

    private ToolExecutionResult sensorResult(
        String toolName,
        String sensorName,
        String eventType,
        String valueField,
        Map<String, Object> arguments
    ) {
        Map<String, Object> data = backendHttpClient.getLatestSensorEvent(eventType, valueField, arguments);
        String status = "OK".equals(data.get("status")) ? "SUCCESS" : "NO_DATA";
        return result(toolName, status, "Latest " + sensorName + " reading resolved from Event Service", data);
    }

    private ToolExecutionResult result(String tool, String status, String message, Map<String, Object> data) {
        return ToolExecutionResult.builder()
            .tool(tool)
            .status(status)
            .message(message)
            .data(data)
            .timestamp(Instant.now())
            .build();
    }

    private String toolHint(String name) {
        return switch (name) {
            case "get_last_events", "read_temperature", "read_distance" ->
                "Esta tool depende de event-service y MySQL. Levanta mysql + event-service para datos reales, o continua con AI Gateway en modo degradado si solo estas probando chat/ESP32.";
            case "create_automation" ->
                "Esta tool depende de automation-service si dryRun=false. Usa dryRun=true para validar sin persistir.";
            case "get_system_status" ->
                "El estado puede quedar DEGRADED si solo ai-gateway esta levantado.";
            default ->
                "Revisa que el servicio backend requerido este levantado y alcanzable desde ai-gateway.";
        };
    }
}
