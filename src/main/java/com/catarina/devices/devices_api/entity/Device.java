package com.catarina.devices.devices_api.entity;

import com.catarina.devices.devices_api.domain.DeviceState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "devices")
public class Device {

    private String id;
    @NotBlank
    private String name;
    @NotBlank
    private String brand;
    @NotNull
    private DeviceState state;
    private final LocalDateTime creationTime = LocalDateTime.now();

    public void update(Device updated) {
        if (this.state == DeviceState.IN_USE) {
            throw DeviceInUseException.cannotUpdate();
        }

        if (!this.creationTime.equals(updated.creationTime)) {
            throw new IllegalStateException("Creation time cannot be updated.");
        }

        this.name = updated.name != null ? updated.name : this.name;
        this.brand = updated.brand != null ? updated.brand : this.brand;
        this.state = updated.state != null ? updated.state : this.state;
    }

    public void validateDeletion() {
        if (this.state == DeviceState.IN_USE) {
            throw DeviceInUseException.cannotDelete();
        }
    }

    public static class DeviceInUseException extends RuntimeException {

        public DeviceInUseException(String message) {
            super(message);
        }

        public DeviceInUseException(String message, Throwable cause) {
            super(message, cause);
        }

        public static DeviceInUseException cannotDelete() {
            return new DeviceInUseException("Devices in use cannot be deleted");
        }

        public static DeviceInUseException cannotUpdate() {
            return new DeviceInUseException("Devices in use cannot be update");
        }
    }
}
