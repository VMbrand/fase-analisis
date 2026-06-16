package com.jarvis.aigateway.security;

import com.jarvis.aigateway.tool.ToolDefinition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AiActionValidator {
    private final boolean requireConfirmationForDangerousTools;

    public AiActionValidator(
        @Value("${jarvis.security.require-confirmation-for-dangerous-tools:true}") boolean requireConfirmationForDangerousTools
    ) {
        this.requireConfirmationForDangerousTools = requireConfirmationForDangerousTools;
    }

    public void validate(ToolDefinition tool, String roleName, boolean confirmed) {
        AiRole role = parseRole(roleName);

        for (ActionPermission permission : tool.permissions()) {
            if (!role.allows(permission)) {
                throw new SecurityException("Role " + role + " lacks permission " + permission + " for tool " + tool.name());
            }
        }

        if (tool.dangerous() && requireConfirmationForDangerousTools && !confirmed) {
            throw new SecurityException("Tool " + tool.name() + " requires explicit confirmation");
        }
    }

    private AiRole parseRole(String roleName) {
        try {
            return AiRole.valueOf(roleName == null ? "OPERATOR" : roleName.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return AiRole.OPERATOR;
        }
    }
}
