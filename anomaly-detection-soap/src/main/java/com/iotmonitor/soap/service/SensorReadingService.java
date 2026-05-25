package com.iotmonitor.soap.service;

import com.iotmonitor.soap.ml.AnomalyDetectionModel;
import com.iotmonitor.soap.ml.AnomalyResult;
import com.iotmonitor.soap.model.Alert;
import com.iotmonitor.soap.model.Device;
import com.iotmonitor.soap.model.SensorReading;
import com.iotmonitor.soap.repository.AlertRepository;
import com.iotmonitor.soap.repository.DeviceRepository;
import com.iotmonitor.soap.repository.SensorReadingRepository;
import com.iotmonitor.soap.ws.SendReadingRequest;
import com.iotmonitor.soap.ws.SendReadingResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
public class SensorReadingService {

    @Autowired private SensorReadingRepository readingRepo;
    @Autowired private DeviceRepository deviceRepo;
    @Autowired private AlertRepository alertRepo;
    @Autowired private AnomalyDetectionModel anomalyModel;

    public SendReadingResponse processReading(SendReadingRequest req) {
        // Auto-register device
        deviceRepo.findByName(req.getDeviceId()).orElseGet(() -> {
            Device d = new Device();
            d.setName(req.getDeviceId());
            d.setCity(req.getCity());
            d.setLatitude(req.getLatitude());
            d.setLongitude(req.getLongitude());
            d.setType(req.getSensorType());
            d.setRegisteredAt(LocalDateTime.now());
            return deviceRepo.save(d);
        });

        // Save reading
        SensorReading reading = new SensorReading();
        reading.setDeviceId(req.getDeviceId());
        reading.setSensorType(req.getSensorType());
        reading.setValue(req.getValue());
        reading.setUnit(req.getUnit());
        reading.setCity(req.getCity());
        reading.setLatitude(req.getLatitude());
        reading.setLongitude(req.getLongitude());
        reading.setTimestamp(LocalDateTime.now());
        reading.setIsAnomaly(false);
        reading.setAnomalyScore(0.0);
        reading.setSeverity("NORMAL");

        // Run anomaly detection
        AnomalyResult anomaly = anomalyModel.predict(req.getDeviceId());
        if (anomaly.isAnomaly()) {
            reading.setIsAnomaly(true);
            reading.setAnomalyScore(anomaly.getScore());
            reading.setSeverity(anomaly.getSeverity());

            Alert alert = new Alert();
            alert.setDeviceId(req.getDeviceId());
            alert.setCity(req.getCity());
            alert.setSeverity(anomaly.getSeverity());
            alert.setAnomalyScore(anomaly.getScore());
            alert.setMessage(anomaly.getMessage());
            alert.setTimestamp(LocalDateTime.now());
            alert.setResolved(false);
            alertRepo.save(alert);
        }

        SensorReading saved = readingRepo.save(reading);

        SendReadingResponse resp = new SendReadingResponse();
        resp.setReadingId(saved.getId().toString());
        resp.setStatus("OK");
        resp.setAnomaly(anomaly.isAnomaly());
        resp.setMessage(anomaly.getMessage());
        return resp;
    }
}
