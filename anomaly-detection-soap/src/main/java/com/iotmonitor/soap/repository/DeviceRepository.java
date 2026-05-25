package com.iotmonitor.soap.repository;

import com.iotmonitor.soap.model.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, String> {
    List<Device> findByCity(String city);
    Optional<Device> findByName(String name);
}
