package com.jarvis.aigateway.tool;

import com.jarvis.aigateway.security.ActionPermission;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ToolRegistry {
    private final Map<String, ToolDefinition> tools = new LinkedHashMap<>();

    public ToolRegistry() {
        registerDefaults();
    }

    public List<ToolDefinition> list() {
        return List.copyOf(tools.values());
    }

    public ToolDefinition get(String name) {
        ToolDefinition tool = tools.get(name);
        if (tool == null) {
            throw new IllegalArgumentException("Unknown tool: " + name);
        }
        return tool;
    }

    private void register(ToolDefinition tool) {
        tools.put(tool.name(), tool);
    }

    private void registerDefaults() {
        register(ToolDefinition.builder()
            .name("get_system_status")
            .description("Read current JARVIS service and project status")
            .parameters(Map.of())
            .permissions(List.of(ActionPermission.SYSTEM_READ))
            .dangerous(false)
            .requiresConfirmation(false)
            .build());

        register(ToolDefinition.builder()
            .name("get_last_events")
            .description("Read recent events from the event system")
            .parameters(Map.of("deviceId", "optional string", "limit", "optional integer"))
            .permissions(List.of(ActionPermission.EVENT_READ))
            .dangerous(false)
            .requiresConfirmation(false)
            .build());

        register(ToolDefinition.builder()
            .name("read_temperature")
            .description("Read latest temperature event for a device through the backend")
            .parameters(Map.of("deviceId", "required string", "unit", "optional celsius|fahrenheit"))
            .permissions(List.of(ActionPermission.SENSOR_READ))
            .dangerous(false)
            .requiresConfirmation(false)
            .build());

        register(ToolDefinition.builder()
            .name("read_distance")
            .description("Read latest distance event for a device through the backend")
            .parameters(Map.of("deviceId", "required string", "unit", "optional cm|m"))
            .permissions(List.of(ActionPermission.SENSOR_READ))
            .dangerous(false)
            .requiresConfirmation(false)
            .build());

        register(ToolDefinition.builder()
            .name("turn_on_led")
            .description("Request LED activation through an actuator abstraction")
            .parameters(Map.of("deviceId", "required string", "color", "optional string"))
            .permissions(List.of(ActionPermission.ACTUATOR_CONTROL))
            .dangerous(true)
            .requiresConfirmation(true)
            .build());

        register(ToolDefinition.builder()
            .name("turn_off_led")
            .description("Request LED deactivation through an actuator abstraction")
            .parameters(Map.of("deviceId", "required string"))
            .permissions(List.of(ActionPermission.ACTUATOR_CONTROL))
            .dangerous(true)
            .requiresConfirmation(true)
            .build());

        register(ToolDefinition.builder()
            .name("activate_relay")
            .description("Request relay activation through Automation Service")
            .parameters(Map.of("deviceId", "required string", "relayId", "required string", "durationMs", "optional integer"))
            .permissions(List.of(ActionPermission.ACTUATOR_CONTROL))
            .dangerous(true)
            .requiresConfirmation(true)
            .build());

        register(ToolDefinition.builder()
            .name("display_oled")
            .description("Display a short message on an OLED-capable device")
            .parameters(Map.of("deviceId", "required string", "message", "required string"))
            .permissions(List.of(ActionPermission.ACTUATOR_CONTROL))
            .dangerous(false)
            .requiresConfirmation(false)
            .build());

        register(ToolDefinition.builder()
            .name("create_automation")
            .description("Create a backend automation rule from a validated intent")
            .parameters(Map.of("name", "required string", "condition", "required JSON", "action", "required JSON"))
            .permissions(List.of(ActionPermission.AUTOMATION_CREATE))
            .dangerous(false)
            .requiresConfirmation(false)
            .build());
    }
}
