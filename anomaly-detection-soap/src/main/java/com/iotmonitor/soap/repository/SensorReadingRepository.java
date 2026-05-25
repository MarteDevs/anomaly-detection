package com.iotmonitor.soap.repository;

import com.iotmonitor.soap.model.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {
    List<SensorReading> findTop20ByDeviceIdOrderByTimestampDesc(String deviceId);
    List<SensorReading> findTop100ByDeviceIdOrderByTimestampDesc(String deviceId);
    List<SensorReading> findByCityAndTimestampBetween(String city, LocalDateTime from, LocalDateTime to);
    Optional<SensorReading> findTopByDeviceIdOrderByTimestampDesc(String deviceId);
    List<SensorReading> findBySensorType(String sensorType);
    List<SensorReading> findBySensorTypeOrderByTimestampAsc(String sensorType);
    List<SensorReading> findTop20BySensorTypeOrderByTimestampDesc(String sensorType);
}
