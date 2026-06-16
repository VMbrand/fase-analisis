package com.jarvis.aigateway.service;

import com.jarvis.aigateway.dto.AutomationIntentRequest;
import com.jarvis.aigateway.dto.AutomationIntentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class NaturalLanguageAutomationService {
    private static final Pattern NUMBER_PATTERN = Pattern.compile("(\\d+(?:[\\.,]\\d+)?)");

    public AutomationIntentResponse createFromIntent(AutomationIntentRequest request) {
        String intent = request.getIntent().trim();
        String normalized = normalize(intent);

        ParsedCondition condition = parseCondition(normalized);
        ParsedAction action = parseAction(normalized);

        Map<String, Object> parsedIntent = new LinkedHashMap<>();
        parsedIntent.put("triggerType", "threshold");
        parsedIntent.put("sensor", condition.sensor());
        parsedIntent.put("operator", condition.operator());
        parsedIntent.put("value", condition.value());
        parsedIntent.put("target", action.target());
        parsedIntent.put("actionType", action.actionType());

        String conditionJson = """
            {"eventType":"%s","expression":"#payload.%s %s %s"}
            """.formatted(condition.eventType(), condition.payloadField(), condition.operator(), condition.value()).trim();

        String actionJson = """
            {"type":"%s","deviceId":"%s","relayId":"%s","duration":%d}
            """.formatted(action.backendAction(), action.deviceId(), action.target(), action.durationMs()).trim();

        String name = "%s -> %s %s".formatted(condition.sensor(), action.actionType(), action.target());

        return AutomationIntentResponse.builder()
            .success(true)
            .dryRun(request.isDryRun())
            .name(name)
            .condition(conditionJson)
            .action(actionJson)
            .parsedIntent(parsedIntent)
            .explanation("He convertido la intencion en una regla ejecutable y desacoplada del hardware. En dryRun no se publica en Automation Service.")
            .createdAt(Instant.now())
            .build();
    }

    private ParsedCondition parseCondition(String normalized) {
        String sensor = normalized.contains("distancia") ? "distance" : "temperature";
        String eventType = sensor.equals("distance") ? "distance.changed" : "temperature.changed";
        String payloadField = sensor.equals("distance") ? "distance" : "temperature";
        String operator = normalized.contains("menor") || normalized.contains("baja") || normalized.contains("debajo") ? "<" : ">";

        Matcher matcher = NUMBER_PATTERN.matcher(normalized);
        String value = matcher.find() ? matcher.group(1).replace(",", ".") : sensor.equals("temperature") ? "30" : "50";

        return new ParsedCondition(sensor, eventType, payloadField, operator, value);
    }

    private ParsedAction parseAction(String normalized) {
        String actionType = normalized.contains("apaga") || normalized.contains("desactiva") ? "deactivate" : "activate";
        String target = "relay";

        if (normalized.contains("ventilador")) {
            target = "fan";
        } else if (normalized.contains("led") || normalized.contains("luz") || normalized.contains("luces")) {
            target = "light";
        } else if (normalized.contains("rele") || normalized.contains("relay")) {
            target = "relay";
        }

        String backendAction = actionType.equals("activate") ? "activate_relay" : "relay_control";
        return new ParsedAction(actionType, target, backendAction, "virtual_actuator_01", 300000);
    }

    private String normalize(String intent) {
        return intent.toLowerCase(Locale.ROOT)
            .replace("á", "a")
            .replace("é", "e")
            .replace("í", "i")
            .replace("ó", "o")
            .replace("ú", "u");
    }

    private record ParsedCondition(
        String sensor,
        String eventType,
        String payloadField,
        String operator,
        String value
    ) {}

    private record ParsedAction(
        String actionType,
        String target,
        String backendAction,
        String deviceId,
        int durationMs
    ) {}
}
