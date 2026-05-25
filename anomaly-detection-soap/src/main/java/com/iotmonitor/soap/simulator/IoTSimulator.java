package com.iotmonitor.soap.simulator;

import com.iotmonitor.soap.model.SensorReading;
import com.iotmonitor.soap.repository.SensorReadingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Component
@Slf4j
public class IoTSimulator {

    @Autowired
    private SensorReadingRepository readingRepo;

    private final Random random = new Random();

    private static final List<String[]> SENSORS = List.of(
        new String[]{"SENSOR-MIRAFLORES-01", "TEMPERATURE",  "°C",  "Lima"},
        new String[]{"SENSOR-SURCO-01",      "AIR_QUALITY",  "AQI", "Lima"},
        new String[]{"SENSOR-CALLAO-01",     "HUMIDITY",     "%",   "Lima"},
        new String[]{"SENSOR-BARRANCO-01",   "TEMPERATURE",  "°C",  "Lima"}
    );

    @Scheduled(fixedRate = 5000)
    public void sendSimulatedReadings() {
        SENSORS.forEach(sensor -> {
            SensorReading reading = new SensorReading();
            reading.setDeviceId(sensor[0]);
            reading.setSensorType(sensor[1]);
            reading.setValue(generateValue(sensor[1]));
            reading.setUnit(sensor[2]);
            reading.setCity(sensor[3]);
            reading.setLatitude(-12.0464);
            reading.setLongitude(-77.0428);
            reading.setTimestamp(LocalDateTime.now());
            reading.setIsAnomaly(false);
            reading.setAnomalyScore(0.0);
            reading.setSeverity("NORMAL");
            readingRepo.save(reading);
        });
        log.debug("Simulador: {} lecturas enviadas", SENSORS.size());
    }

    private double generateValue(String type) {
        return switch (type) {
            case "TEMPERATURE"  -> 18.0 + random.nextGaussian() * 3;
            case "AIR_QUALITY"  -> 45.0 + random.nextGaussian() * 20;
            case "HUMIDITY"     -> 75.0 + random.nextGaussian() * 10;
            default             -> random.nextDouble() * 100;
        };
    }
}
