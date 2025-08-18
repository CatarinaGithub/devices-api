package com.catarina.devices.devices_api.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.catarina.devices.devices_api.domain.DeviceState;
import com.catarina.devices.devices_api.entity.Device;
import com.catarina.devices.devices_api.exception.EntityNotFoundException;
import com.catarina.devices.devices_api.service.DeviceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Map;
import java.util.List;

@WebMvcTest(value = DeviceController.class,
    excludeAutoConfiguration = SecurityAutoConfiguration.class)
@AutoConfigureMockMvc(addFilters = false)
class DeviceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DeviceService service;

    @Autowired
    private ObjectMapper objectMapper;

    private Device availableDevice;
    private Device inUseDevice;

    @BeforeEach
    void setUp() {
        availableDevice = Device.builder()
                                .id("588f1f77bcf86cd799439011")
                                .name("iPhone 16")
                                .brand("Apple")
                                .state(DeviceState.AVAILABLE)
                                .build();

        inUseDevice = Device.builder()
                            .id("588f1f77bcf86cd799439012")
                            .name("MacBook Pro")
                            .brand("Apple")
                            .state(DeviceState.IN_USE)
                            .build();
    }

    // POST /devices
    @Test
    void shouldCreateDevice() throws Exception {
        // Arrange
        Device request = Device.builder()
                               .name("iPhone 16")
                               .brand("Apple")
                               .build();

        when(service.create(any(Device.class))).thenReturn(availableDevice);

        // Act & Assert
        mockMvc.perform(post("/api/devices")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value("588f1f77bcf86cd799439011"))
               .andExpect(jsonPath("$.name").value("iPhone 16"))
               .andExpect(jsonPath("$.brand").value("Apple"))
               .andExpect(jsonPath("$.state").value("AVAILABLE"));

        verify(service).create(any(Device.class));
    }

    // GET /devices
    @Test
    void shouldGetAllDevices() throws Exception {
        // Arrange
        List<Device> devices = Arrays.asList(availableDevice, inUseDevice);
        when(service.listAll()).thenReturn(devices);

        // Act & Assert
        mockMvc.perform(get("/api/devices"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$").isArray())
               .andExpect(jsonPath("$.length()").value(2))
               .andExpect(jsonPath("$[0].id").value("588f1f77bcf86cd799439011"))
               .andExpect(jsonPath("$[1].id").value("588f1f77bcf86cd799439012"));

        verify(service).listAll();
    }

    @Test
    void shouldFilterDevicesByBrand() throws Exception {
        // Arrange
        Device testDevice = new Device();
        testDevice.setBrand("Apple");

        List<Device> appleDevices = List.of(testDevice);
        when(service.findByBrand("Apple")).thenReturn(appleDevices);

        // Act & Assert
        mockMvc.perform(get("/api/devices")
                            .param("brand", "Apple")
                            .contentType(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$").isArray())
               .andExpect(jsonPath("$.length()").value(1))
               .andExpect(jsonPath("$[0].brand").value("Apple"));

        verify(service).findByBrand("Apple");
        verify(service, never()).listAll();
    }

    @Test
    void shouldFilterDevicesByState() throws Exception {
        // Arrange
        List<Device> availableDevices = Arrays.asList(availableDevice);
        when(service.findByState(DeviceState.AVAILABLE)).thenReturn(availableDevices);

        // Act & Assert
        mockMvc.perform(get("/api/devices")
                            .param("state", "AVAILABLE"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$").isArray())
               .andExpect(jsonPath("$.length()").value(1))
               .andExpect(jsonPath("$[0].state").value("AVAILABLE"));

        verify(service).findByState(DeviceState.AVAILABLE);
        verify(service, never()).listAll();
    }

    // GET /devices/{id}
    @Test
    void shouldGetDeviceById() throws Exception {
        // Arrange
        String deviceId = "588f1f77bcf86cd799439011";
        when(service.getById(deviceId)).thenReturn(availableDevice);

        // Act & Assert
        mockMvc.perform(get("/api/devices/{id}", deviceId))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(deviceId))
               .andExpect(jsonPath("$.name").value("iPhone 16"))
               .andExpect(jsonPath("$.brand").value("Apple"));

        verify(service).getById(deviceId);
    }

    @Test
    void shouldReturnNotFoundForInvalidId() throws Exception {
        // Arrange
        String deviceId = "invalid-id";
        when(service.getById(deviceId)).thenThrow(new EntityNotFoundException("Device not found with id: " + deviceId));

        // Act & Assert
        mockMvc.perform(get("/api/devices/{id}", deviceId))
               .andExpect(status().isNotFound());

        verify(service).getById(deviceId);
    }

        @Test
    void shouldGetDeviceByIdModule() throws Exception {
        // Arrange
        String deviceId = "588f1f77bcf86cd799439011";
        when(service.getById(deviceId)).thenReturn(availableDevice);

        // Act & Assert
        mockMvc.perform(get("/api/devices/{id}", deviceId))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(deviceId))
               .andExpect(jsonPath("$.name").value("iPhone 16"))
               .andExpect(jsonPath("$.brand").value("Apple"));

        verify(service).getById(deviceId);
    }


    // PUT/PATCH /devices/{id}
    @Test
    void shouldUpdateDevice() throws Exception {
        // Arrange
        String deviceId = "588f1f77bcf86cd799439011";
        Device request = Device.builder()
                               .name("iPhone 16 Pro")
                               .brand("Apple")
                               .state(DeviceState.AVAILABLE)
                               .build();

        Device updatedDevice = Device.builder()
                                     .id(deviceId)
                                     .name("iPhone 16 Pro")
                                     .brand("Apple")
                                     .state(DeviceState.AVAILABLE)
                                     .build();

        when(service.update(eq(deviceId), any(Device.class))).thenReturn(updatedDevice);

        // Act & Assert
        mockMvc.perform(put("/api/devices/{id}", deviceId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(deviceId))
               .andExpect(jsonPath("$.name").value("iPhone 16 Pro"));

        verify(service).update(eq(deviceId), any(Device.class));
    }

    @Test
    void shouldPartiallyUpdateDevice() throws Exception {
        // Arrange
        String deviceId = "588f1f77bcf86cd799439011";
        Map<String, Object> partialUpdate = Map.of("name", "iPhone 16 Plus");
        Device updatedDevice = Device.builder()
                                     .id(deviceId)
                                     .name("iPhone 16 Plus")
                                     .brand("Apple")
                                     .state(DeviceState.AVAILABLE)
                                     .build();

        when(service.update(eq(deviceId), any())).thenReturn(updatedDevice);

        // Act & Assert
        mockMvc.perform(patch("/api/devices/{id}", deviceId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(partialUpdate)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.id").value(deviceId))
               .andExpect(jsonPath("$.name").value("iPhone 16 Plus"));

        verify(service).update(eq(deviceId), any());
    }

    // DELETE /devices/{id}
    @Test
    void shouldDeleteDevice() throws Exception {
        // Arrange
        String deviceId = "588f1f77bcf86cd799439011";
        doNothing().when(service).delete(deviceId);

        // Act & Assert
        mockMvc.perform(delete("/api/devices/{id}", deviceId))
               .andExpect(status().isNoContent());

        verify(service).delete(deviceId);
    }

    @Test
    void shouldReturnForbiddenWhenDeletingInUseDevice() throws Exception {
        // Arrange
        String deviceId = "588f1f77bcf86cd799439012";
        doThrow(new Device.DeviceInUseException("Devices in use cannot be deleted"))
            .when(service).delete(deviceId);

        // Act & Assert
        mockMvc.perform(delete("/api/devices/{id}", deviceId))
               .andExpect(status().isForbidden());

        verify(service).delete(deviceId);
    }

    @Test
    void shouldReturnForbiddenWhenUpdatingInUseDevice() throws Exception {
        // Arrange
        String deviceId = "588f1f77bcf86cd799439012";
        Device request = Device.builder()
                               .name("MacBook Pro Updated")
                               .brand("Apple")
                               .state(DeviceState.IN_USE)
                               .build();

        when(service.update(eq(deviceId), any(Device.class)))
            .thenThrow(new Device.DeviceInUseException("Cannot update device in use"));

        // Act & Assert
        mockMvc.perform(put("/api/devices/{id}", deviceId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isForbidden());

        verify(service).update(eq(deviceId), any(Device.class));
    }
}