package com.jarvis.aigateway.security;

import java.util.Set;

public enum AiRole {
    VIEWER(Set.of(
        ActionPermission.SENSOR_READ,
        ActionPermission.EVENT_READ,
        ActionPermission.DEVICE_READ,
        ActionPermission.SYSTEM_READ,
        ActionPermission.MEMORY_READ
    )),
    OPERATOR(Set.of(
        ActionPermission.SENSOR_READ,
        ActionPermission.EVENT_READ,
        ActionPermission.DEVICE_READ,
        ActionPermission.SYSTEM_READ,
        ActionPermission.MEMORY_READ,
        ActionPermission.MEMORY_WRITE,
        ActionPermission.AUTOMATION_CREATE
    )),
    ADMIN(Set.of(ActionPermission.values()));

    private final Set<ActionPermission> permissions;

    AiRole(Set<ActionPermission> permissions) {
        this.permissions = permissions;
    }

    public boolean allows(ActionPermission permission) {
        return permissions.contains(permission);
    }
}
