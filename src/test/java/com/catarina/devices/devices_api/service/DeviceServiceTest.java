package com.catarina.devices.devices_api.service;


import com.catarina.devices.devices_api.entity.Device;
import com.catarina.devices.devices_api.domain.DeviceState;
import com.catarina.devices.devices_api.repository.DevicesRepository;
import com.catarina.devices.devices_api.exception.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Example;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceServiceTest {

    @Mock
    private DevicesRepository repository;

    @InjectMocks
    private DeviceService service;

    private Device availableDevice;
    private Device inUseDevice;
    private Device maintenanceDevice;
    private String deviceId;

    @BeforeEach
    void setUp() {
        deviceId = "507f1f77bcf86cd799439011";

        availableDevice = Device.builder()
                                .id(deviceId)
                                .name("iPhone 15")
                                .brand("Apple")
                                .state(DeviceState.AVAILABLE)
                                .build();
        ReflectionTestUtils.setField(availableDevice, "creationTime", LocalDateTime.of(2025, 1, 1, 10, 0, 0));

        inUseDevice = Device.builder()
                            .id("507f1f77bcf86cd799439012")
                            .name("Samsung Galaxy")
                            .brand("Samsung")
                            .state(DeviceState.IN_USE)
                            .build();
        ReflectionTestUtils.setField(inUseDevice, "creationTime", LocalDateTime.of(2025, 1, 2, 11, 0, 0));

        maintenanceDevice = Device.builder()
                                  .id("507f1f77bcf86cd799439013")
                                  .name("MacBook Pro")
                                  .brand("Apple")
                                  .state(DeviceState.MAINTENANCE)
                                  .build();
        ReflectionTestUtils.setField(maintenanceDevice, "creationTime", LocalDateTime.of(2025, 1, 3, 12, 0, 0));
    }

    // CRUD BÁSICO
    @Test
    void shouldCreateDevice() {
        // Arrange
        Device newDevice = Device.builder()
                                 .name("iPad Pro")
                                 .brand("Apple")
                                 .state(DeviceState.AVAILABLE)
                                 .build();

        Device savedDevice = Device.builder()
                                   .id("507f1f77bcf86cd799439014")
                                   .name("iPad Pro")
                                   .brand("Apple")
                                   .state(DeviceState.AVAILABLE)
                                   .build();

        when(repository.save(any(Device.class))).thenReturn(savedDevice);

        // Act
        Device result = service.create(newDevice);

        // Assert
        assertNotNull(result);
        assertEquals("507f1f77bcf86cd799439014", result.getId());
        assertEquals("iPad Pro", result.getName());
        assertEquals("Apple", result.getBrand());
        assertEquals(DeviceState.AVAILABLE, result.getState());

        verify(repository).save(newDevice);
    }

    @Test
    void shouldFindDeviceById() {
        // Arrange
        when(repository.findById(deviceId)).thenReturn(Optional.of(availableDevice));

        // Act
        Device result = service.findById(deviceId);

        // Assert
        assertNotNull(result);
        assertEquals(deviceId, result.getId());
        assertEquals("iPhone 15", result.getName());
        assertEquals("Apple", result.getBrand());
        assertEquals(DeviceState.AVAILABLE, result.getState());

        verify(repository).findById(deviceId);
    }

    @Test
    void shouldFindAllDevices() {
        // Arrange
        List<Device> devices = Arrays.asList(availableDevice, inUseDevice, maintenanceDevice);
        when(repository.findAll()).thenReturn(devices);

        // Act
        List<Device> result = service.listAll();

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains(availableDevice));
        assertTrue(result.contains(inUseDevice));
        assertTrue(result.contains(maintenanceDevice));

        verify(repository).findAll();
    }

    @Test
    void shouldThrowExceptionWhenDeviceNotFound() {
        // Arrange
        String nonExistentId = "507f1f77bcf86cd799439999";
        when(repository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                                                         () -> service.findById(nonExistentId));

        assertEquals("Device not found with id: " + nonExistentId, exception.getMessage());
        verify(repository).findById(nonExistentId);
    }

    // VALIDAÇÕES OBRIGATÓRIAS
    @Test
    void shouldNotUpdateCreationTime() {
        // Arrange
        LocalDateTime originalCreationTime = availableDevice.getCreationTime();
        LocalDateTime newCreationTime = LocalDateTime.of(2025, 8, 16, 15, 0, 0);

        Device updateRequest = Device.builder()
                                     .name("iPhone 15 Pro")
                                     .brand("Apple")
                                     .state(DeviceState.AVAILABLE)
                                     .build();

        ReflectionTestUtils.setField(updateRequest, "creationTime", newCreationTime);

        when(repository.findById(deviceId)).thenReturn(Optional.of(availableDevice));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                                                       () -> service.update(deviceId, updateRequest));

        assertEquals("Creation time cannot be updated.", exception.getMessage());
        verify(repository).findById(deviceId);
        verify(repository, never()).save(any(Device.class));
    }

    @Test
    void shouldNotUpdateNameWhenDeviceInUse() {
        // Arrange
        Device updateRequest = Device.builder()
                                     .name("Samsung Galaxy Ultra") // Tentativa de alterar name
                                     .brand("Samsung")
                                     .state(DeviceState.IN_USE)
                                     .build();

        ReflectionTestUtils.setField(updateRequest, "creationTime", inUseDevice.getCreationTime());

        when(repository.findById(inUseDevice.getId())).thenReturn(Optional.of(inUseDevice));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                                                       () -> service.update(inUseDevice.getId(), updateRequest));

        assertEquals("Name and brand cannot be updated while device is in use.", exception.getMessage());
        verify(repository).findById(inUseDevice.getId());
        verify(repository, never()).save(any(Device.class));
    }

    @Test
    void shouldNotUpdateBrandWhenDeviceInUse() {
        // Arrange
        Device updateRequest = Device.builder()
                                     .name("Samsung Galaxy")
                                     .brand("Samsung Electronics") // Tentativa de alterar brand
                                     .state(DeviceState.IN_USE)
                                     .build();

        ReflectionTestUtils.setField(updateRequest, "creationTime", inUseDevice.getCreationTime());

        when(repository.findById(inUseDevice.getId())).thenReturn(Optional.of(inUseDevice));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                                                       () -> service.update(inUseDevice.getId(), updateRequest));

        assertEquals("Name and brand cannot be updated while device is in use.", exception.getMessage());
        verify(repository).findById(inUseDevice.getId());
        verify(repository, never()).save(any(Device.class));
    }

    @Test
    void shouldNotDeleteDeviceInUse() {
        // Arrange
        when(repository.findById(inUseDevice.getId())).thenReturn(Optional.of(inUseDevice));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                                                       () -> service.delete(inUseDevice.getId()));

        assertEquals("Devices in use cannot be deleted.", exception.getMessage());
        verify(repository).findById(inUseDevice.getId());
        verify(repository, never()).deleteById(any(String.class));
    }

    @Test
    void shouldAllowUpdateStateWhenDeviceInUse() {
        // Arrange
        Device updateRequest = Device.builder()
                                     .name("Samsung Galaxy") // Mesmo name
                                     .brand("Samsung")       // Mesmo brand
                                     .state(DeviceState.MAINTENANCE) // Apenas alterar state
                                     .build();

        ReflectionTestUtils.setField(updateRequest, "creationTime", inUseDevice.getCreationTime());

        Device updatedDevice = Device.builder()
                                     .id(inUseDevice.getId())
                                     .name("Samsung Galaxy")
                                     .brand("Samsung")
                                     .state(DeviceState.MAINTENANCE)
                                     .build();

        when(repository.findById(inUseDevice.getId())).thenReturn(Optional.of(inUseDevice));
        when(repository.save(any(Device.class))).thenReturn(updatedDevice);

        // Act
        Device result = service.update(inUseDevice.getId(), updateRequest);

        // Assert
        assertNotNull(result);
        assertEquals(DeviceState.MAINTENANCE, result.getState());
        assertEquals("Samsung Galaxy", result.getName()); // Name inalterado
        assertEquals("Samsung", result.getBrand());       // Brand inalterado

        verify(repository).findById(inUseDevice.getId());
        verify(repository).save(any(Device.class));
    }

    @Test
    void shouldFindDevicesByState() {
        // Arrange
        List<Device> availableDevices = Arrays.asList(availableDevice);
        when(repository.findAll(any(Example.class))).thenReturn(availableDevices);

        // Act
        List<Device> result = service.findByState(DeviceState.AVAILABLE);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().allMatch(device -> DeviceState.AVAILABLE.equals(device.getState())));

        verify(repository).findAll(any(Example.class));
    }

    // UPDATES
    @Test
    void shouldUpdateDeviceCompletely() {
        // Arrange
        Device updateRequest = Device.builder()
                                     .name("iPhone 15 Pro")
                                     .brand("Apple")
                                     .state(DeviceState.MAINTENANCE)
                                     .build();

        ReflectionTestUtils.setField(updateRequest, "creationTime", availableDevice.getCreationTime());

        Device updatedDevice = Device.builder()
                                     .id(deviceId)
                                     .name("iPhone 15 Pro")
                                     .brand("Apple")
                                     .state(DeviceState.MAINTENANCE)
                                     .build();

        when(repository.findById(deviceId)).thenReturn(Optional.of(availableDevice));
        when(repository.save(any(Device.class))).thenReturn(updatedDevice);

        // Act
        Device result = service.update(deviceId, updateRequest);

        // Assert
        assertNotNull(result);
        assertEquals("iPhone 15 Pro", result.getName());
        assertEquals("Apple", result.getBrand());
        assertEquals(DeviceState.MAINTENANCE, result.getState());

        verify(repository).findById(deviceId);
        verify(repository).save(any(Device.class));
    }

    @Test
    void shouldUpdateDevicePartially() {
        // Arrange
        Device partialUpdateRequest = Device.builder()
                                            .state(DeviceState.MAINTENANCE) // Apenas alterar state
                                            .build();

        ReflectionTestUtils.setField(partialUpdateRequest, "creationTime", availableDevice.getCreationTime());

        Device updatedDevice = Device.builder()
                                     .id(deviceId)
                                     .name("iPhone 15") // Mantém original
                                     .brand("Apple")    // Mantém original
                                     .state(DeviceState.MAINTENANCE) // Atualizado
                                     .build();

        when(repository.findById(deviceId)).thenReturn(Optional.of(availableDevice));
        when(repository.save(any(Device.class))).thenReturn(updatedDevice);

        // Act
        Device result = service.update(deviceId, partialUpdateRequest);

        // Assert
        assertNotNull(result);
        assertEquals("iPhone 15", result.getName());    // Não alterado
        assertEquals("Apple", result.getBrand());       // Não alterado
        assertEquals(DeviceState.MAINTENANCE, result.getState()); // Alterado

        verify(repository).findById(deviceId);
        verify(repository).save(any(Device.class));
    }

    @Test
    void shouldDeleteAvailableDevice() {
        // Arrange
        String deviceId = "588f1f77bcf86cd799439011";
        Device device = Device.builder()
                              .id(deviceId)
                              .name("iPhone 16")
                              .brand("Apple")
                              .state(DeviceState.AVAILABLE)
                              .build();
        when(repository.findById(deviceId)).thenReturn(Optional.of(device));

        // Act
        service.delete(deviceId);

        // Assert
        verify(repository).findById(deviceId);
        verify(repository).delete(device);
    }

    @Test
    void shouldDeleteMaintenanceDevice() {
        // Arrange
        Device device = Device.builder()
                              .id("587f1f77bcf86cd799439011")
                              .name("iPhone 16")
                              .brand("Apple")
                              .state(DeviceState.MAINTENANCE)
                              .build();
        when(repository.findById(device.getId())).thenReturn(Optional.of(device));

        // Act
        service.delete(device.getId());

        // Assert
        verify(repository).findById(device.getId());
        verify(repository).delete(device);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentDevice() {
        // Arrange
        String nonExistentId = "507f1f77bcf86cd799439999a";
        when(repository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                                                         () -> service.delete(nonExistentId));

        assertEquals("Device not found", exception.getMessage());
        verify(repository).findById(nonExistentId);
        verify(repository, never()).deleteById(any(String.class));
    }

    @Test
    void shouldThrowException_WhenTryingToUpdateCreationTime() {
        // Arrange
        LocalDateTime originalCreationTime = availableDevice.getCreationTime();
        LocalDateTime newCreationTime = LocalDateTime.of(2025, 8, 16, 15, 0, 0);

        Device updateRequest = Device.builder()
                                     .name("iPhone 15 Pro")
                                     .brand("Apple")
                                     .state(DeviceState.AVAILABLE)
                                     .build();
        ReflectionTestUtils.setField(updateRequest, "creationTime", newCreationTime);

        when(repository.findById(deviceId)).thenReturn(Optional.of(availableDevice));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                                                       () -> service.update(deviceId, updateRequest),
                                                       "Should throw IllegalStateException when trying to update creation time");
        assertEquals("Creation time cannot be updated.", exception.getMessage());
        verify(repository).findById(deviceId);
        verify(repository, never()).save(any(Device.class));
    }

    @Test
    void shouldAllowUpdate_WhenCreationTimeIsNotChanged() {
        // Arrange
        LocalDateTime originalCreationTime = availableDevice.getCreationTime();
        Device updateRequest = Device.builder()
                                     .name("iPhone 15 Pro")
                                     .brand("Apple")
                                     .state(DeviceState.AVAILABLE)
                                     .build();
        ReflectionTestUtils.setField(updateRequest, "creationTime", originalCreationTime);

        when(repository.findById(deviceId)).thenReturn(Optional.of(availableDevice));
        when(repository.save(any(Device.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Device result = service.update(deviceId, updateRequest);

        // Assert
        assertNotNull(result);
        assertEquals("iPhone 15 Pro", result.getName());
        assertEquals("Apple", result.getBrand());
        assertEquals(DeviceState.AVAILABLE, result.getState());
        assertEquals(originalCreationTime, result.getCreationTime());
        // Verify repository interactions
        verify(repository).findById(deviceId);
        verify(repository).save(any(Device.class));
    }

    @Test
    void shouldThrowException_WhenTryingToUpdateCreationTimeInUpdate() {
        // Arrange
        LocalDateTime newCreationTime = LocalDateTime.of(2025, 8, 16, 15, 0, 0);

        Device partialUpdateRequest = Device.builder()
                                            .state(DeviceState.MAINTENANCE)
                                            .build();
        ReflectionTestUtils.setField(partialUpdateRequest, "creationTime", newCreationTime);

        when(repository.findById(deviceId)).thenReturn(Optional.of(maintenanceDevice));

        // Act & Assert
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                                                       () -> service.update(deviceId, partialUpdateRequest),
                                                       "Should throw IllegalStateException when trying to update creation time in update");
        assertEquals("Creation time cannot be updated.", exception.getMessage());

        // Verify repository interactions
        verify(repository).findById(deviceId);
        verify(repository, never()).save(any(Device.class));
    }

    @Test
    void shouldThrowException_WhenDeviceNotFound() {
        // Arrange
        String nonExistentId = "507f1f77bcf86cd799439999";
        Device updateRequest = Device.builder()
                                     .name("iPhone 15")
                                     .build();

        when(repository.findById(nonExistentId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EntityNotFoundException.class,
                     () -> service.update(nonExistentId, updateRequest));

        verify(repository).findById(nonExistentId);
        verify(repository, never()).save(any(Device.class));
    }
}