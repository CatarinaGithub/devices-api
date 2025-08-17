package com.catarina.devices.devices_api.entity;

import com.catarina.devices.devices_api.domain.DeviceState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DeviceTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
        // Teste criação válida
    void shouldCreateDeviceWithValidData() {
        // Arrange & Act
        Device device = Device.builder()
                              .id("507f1f77bcf86cd799439011")
                              .name("iPhone 15")
                              .brand("Apple")
                              .state(DeviceState.AVAILABLE)
                              .build();
        // Assert
        assertNotNull(device);
        assertEquals("507f1f77bcf86cd799439011", device.getId());
        assertEquals("iPhone 15", device.getName());
        assertEquals("Apple", device.getBrand());
        assertEquals(DeviceState.AVAILABLE, device.getState());
        assertNotNull(device.getCreationTime());
        // Validate with Bean Validation
        Set<ConstraintViolation<Device>> violations = validator.validate(device);
        assertTrue(violations.isEmpty(), "Device with valid data should have no validation errors");
    }

    @Test
        // Teste se creationTime é definido automaticamente
    void shouldSetCreationTimeOnConstruction() {
        // Arrange
        LocalDateTime beforeCreation = LocalDateTime.now();
        // Act
        Device device = Device.builder()
                              .name("Samsung Galaxy")
                              .brand("Samsung")
                              .state(DeviceState.MAINTENANCE)
                              .build();
        LocalDateTime afterCreation = LocalDateTime.now();
        // Assert
        assertNotNull(device.getCreationTime(), "Creation time should be automatically set");
        // Verify creation time is within reasonable range (within 1 second)
        assertTrue(
            device.getCreationTime().isAfter(beforeCreation.minus(1, ChronoUnit.SECONDS)) &&
                device.getCreationTime().isBefore(afterCreation.plus(1, ChronoUnit.SECONDS)),
            "Creation time should be set to current time during construction"
        );
    }

    @Test
    void shouldSetCreationTimeOnConstructionWithNoArgsConstructor() {
        // Arrange
        LocalDateTime beforeCreation = LocalDateTime.now();
        // Act
        Device device = new Device();
        device.setName("MacBook Pro");
        device.setBrand("Apple");
        device.setState(DeviceState.IN_USE);
        LocalDateTime afterCreation = LocalDateTime.now();
        // Assert
        assertNotNull(device.getCreationTime(), "Creation time should be automatically set with no-args constructor");
        // Verify creation time is within reasonable range
        assertTrue(
            device.getCreationTime().isAfter(beforeCreation.minus(1, ChronoUnit.SECONDS)) &&
                device.getCreationTime().isBefore(afterCreation.plus(1, ChronoUnit.SECONDS)),
            "Creation time should be set to current time during construction"
        );
    }

    @Test
        // Teste validações @NotNull, @NotBlank
    void shouldValidateRequiredFields() {
        // Test validation for name
        Device deviceWithoutName = Device.builder()
                                         .brand("Apple")
                                         .state(DeviceState.AVAILABLE)
                                         .build();
        Set<ConstraintViolation<Device>> violations = validator.validate(deviceWithoutName);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")),
                   "Should have validation error for missing name");
        // Test validation for empty name
        Device deviceWithEmptyName = Device.builder()
                                           .name("")
                                           .brand("Apple")
                                           .state(DeviceState.AVAILABLE)
                                           .build();
        violations = validator.validate(deviceWithEmptyName);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")),
                   "Should have validation error for empty name");
        // Test validation for blank name
        Device deviceWithBlankName = Device.builder()
                                           .name("   ")
                                           .brand("Apple")
                                           .state(DeviceState.AVAILABLE)
                                           .build();
        violations = validator.validate(deviceWithBlankName);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("name")),
                   "Should have validation error for blank name");
        // Test validation for brand
        Device deviceWithoutBrand = Device.builder()
                                          .name("iPhone 15")
                                          .state(DeviceState.AVAILABLE)
                                          .build();
        violations = validator.validate(deviceWithoutBrand);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("brand")),
                   "Should have validation error for missing brand");
        // Test validation for empty brand
        Device deviceWithEmptyBrand = Device.builder()
                                            .name("iPhone 15")
                                            .brand("")
                                            .state(DeviceState.AVAILABLE)
                                            .build();
        violations = validator.validate(deviceWithEmptyBrand);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("brand")),
                   "Should have validation error for empty brand");
        // Test validation for state
        Device deviceWithoutState = Device.builder()
                                          .name("iPhone 15")
                                          .brand("Apple")
                                          .build();
        violations = validator.validate(deviceWithoutState);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("state")),
                   "Should have validation error for missing state");
    }

    @Test
        // Teste se aceita apenas estados válidos
    void shouldValidateDeviceState() {
        // Test all valid states
        for (DeviceState state : DeviceState.values()) {
            Device device = Device.builder()
                                  .name("Test Device")
                                  .brand("Test Brand")
                                  .state(state)
                                  .build();
            Set<ConstraintViolation<Device>> violations = validator.validate(device);
            assertTrue(violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("state")),
                       "Should accept valid state: " + state);
        }

        // Test that enum validation works (this test verifies the enum constraint)
        // Note: Direct invalid enum assignment would cause compilation error, but we can test that our enum only has the expected values
        DeviceState[] expectedStates = {DeviceState.AVAILABLE, DeviceState.IN_USE, DeviceState.MAINTENANCE, DeviceState.INACTIVE};
        DeviceState[] actualStates = DeviceState.values();
        assertEquals(expectedStates.length, actualStates.length, "DeviceState enum should have exactly the expected number of values");
        for (DeviceState expectedState : expectedStates) {
            assertTrue(java.util.Arrays.asList(actualStates).contains(expectedState),
                       "DeviceState should contain: " + expectedState);
        }
    }

    @Test
    void shouldCreateDeviceWithAllArgsConstructor() {
        // Arrange
        String id = "507f1f77bcf86cd799439011";
        String name = "iPad Pro";
        String brand = "Apple";
        DeviceState state = DeviceState.MAINTENANCE;
        // Act
        Device device = new Device(id, name, brand, state);
        // Assert
        assertNotNull(device);
        assertEquals(id, device.getId());
        assertEquals(name, device.getName());
        assertEquals(brand, device.getBrand());
        assertEquals(state, device.getState());
        assertNotNull(device.getCreationTime(), "Creation time should be set even with AllArgsConstructor");
    }

    @Test
    void shouldHaveWorkingEqualsAndHashCode() {
        // Arrange
        Device device1 = Device.builder()
                               .id("507f1f77bcf86cd799439011")
                               .name("iPhone 15")
                               .brand("Apple")
                               .state(DeviceState.AVAILABLE)
                               .build();
        Device device2 = Device.builder()
                               .id("507f1f77bcf86cd799439011")
                               .name("iPhone 15")
                               .brand("Apple")
                               .state(DeviceState.AVAILABLE)
                               .build();
        Device device3 = Device.builder()
                               .id("507f1f77bcf86cd799439012")
                               .name("iPhone 15 Pro")
                               .brand("Apple")
                               .state(DeviceState.IN_USE)
                               .build();
        // Act & Assert
        assertEquals(device1, device2, "Devices with same data should be equal");
        assertEquals(device1.hashCode(), device2.hashCode(), "Equal devices should have same hash code");
        assertNotEquals(device1, device3, "Devices with different data should not be equal");
    }

    @Test
    void shouldHaveWorkingToString() {
        // Arrange
        Device device = Device.builder()
                              .id("507f1f77bcf86cd799439011")
                              .name("iPhone 15")
                              .brand("Apple")
                              .state(DeviceState.AVAILABLE)
                              .build();

        // Act
        String toString = device.toString();

        // Assert
        assertNotNull(toString);
        assertTrue(toString.contains("iPhone 15"), "toString should contain name");
        assertTrue(toString.contains("Apple"), "toString should contain brand");
        assertTrue(toString.contains("AVAILABLE"), "toString should contain state");
    }
}