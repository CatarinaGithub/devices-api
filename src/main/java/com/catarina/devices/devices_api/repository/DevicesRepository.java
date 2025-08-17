package com.catarina.devices.devices_api.repository;

import com.catarina.devices.devices_api.entity.Device;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DevicesRepository extends MongoRepository<Device, String> {
}
