package com.cognitaria.maximo.core.device.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DeviceTest {
    @Test
    void newDeviceStartsInBootStateAndCanGoOnline() {
        Device device = new Device("esp32_01", "Maximo Node 01", "ESP32", "Lab", "0.3.0");

        assertThat(device.getStatus()).isEqualTo(DeviceStatus.BOOT);

        device.updateStatus(DeviceStatus.ONLINE);

        assertThat(device.getStatus()).isEqualTo(DeviceStatus.ONLINE);
        assertThat(device.getLastSeenAt()).isNotNull();
    }
}
