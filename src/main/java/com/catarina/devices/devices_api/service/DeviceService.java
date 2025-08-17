package com.catarina.devices.devices_api.service;

import com.catarina.devices.devices_api.domain.DeviceState;
import com.catarina.devices.devices_api.entity.Device;
import com.catarina.devices.devices_api.exception.EntityNotFoundException;
import com.catarina.devices.devices_api.repository.DevicesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Example;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class DeviceService {

    private final DevicesRepository repository;

    public Device create(Device device) {
        return repository.save(device);
    }

    public Device update(String id, Device updated) {
        Device existing = repository.findById(id)
                                    .orElseThrow(() -> new EntityNotFoundException("Device not found"));

        existing.update(updated);
        return repository.save(existing);
    }

    public void delete(String id) {
        Device device = repository.findById(id)
                                  .orElseThrow(() -> new EntityNotFoundException("Device not found"));

        device.validateDeletion();
        repository.delete(device);
    }

    public List<Device> listAll() {
        return repository.findAll();
    }

    public Device findById(String deviceId) {
        return repository.findById(deviceId)
                         .orElseThrow(() -> new EntityNotFoundException("Device not found with id: " + deviceId));
    }

    public List<Device> findByBrand(String brand) {
        Device probe = new Device();
        probe.setBrand(brand);

        return repository.findAll(Example.of(probe));
    }

    public List<Device> findByState(DeviceState state) {
        Device probe = new Device();
        probe.setState(state);

        return repository.findAll(Example.of(probe));
    }

    public Device getById(String id) {
        return repository.findById(id)
                         .orElseThrow(() -> new EntityNotFoundException("Device not found"));
    }
}
