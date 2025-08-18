package com.catarina.devices.devices_api.controller;

import com.catarina.devices.devices_api.domain.DeviceState;
import com.catarina.devices.devices_api.entity.Device;
import com.catarina.devices.devices_api.exception.EntityNotFoundException;
import com.catarina.devices.devices_api.service.DeviceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService service;

    @PostMapping
    public ResponseEntity<Device> create(@RequestBody Device device) {
        try {
            return ResponseEntity.ok(service.create(device));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Device> update(@PathVariable String id, @RequestBody Device device) {
        try {
            Device updated = service.update(id, device);
            return ResponseEntity.ok(updated);
        } catch (Device.DeviceInUseException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
    @PatchMapping("/{id}")
    public Device partialUpdate(@PathVariable String id, @RequestBody Device device) {
        return service.update(id, device);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        try {
            service.delete(id);
            return ResponseEntity.noContent().build();
        } catch (Device.DeviceInUseException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public List<Device> getDevices(
        @RequestParam(required = false) String brand,
        @RequestParam(required = false) DeviceState state) {

        if (brand != null) {
            return service.findByBrand(brand);
        } else if (state != null) {
            return service.findByState(state);
        } else {
            return service.listAll();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Device> getById(@PathVariable String id) {
        Device device = service.getById(id);
        return ResponseEntity.ok(device);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleEntityNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleDeleteInUseDevice(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(Device.DeviceInUseException.class)
    public ResponseEntity<String> handleDeviceInUseException(Device.DeviceInUseException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }
}
