package com.iotmonitor.soap.service;

import com.iotmonitor.soap.ml.AnomalyDetectionModel;
import com.iotmonitor.soap.ml.AnomalyResult;
import com.iotmonitor.soap.model.Alert;
import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import com.iotmonitor.soap.repository.AlertRepository;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
import com.iotmonitor.soap.ws.SendReadingRequest;
import com.iotmonitor.soap.ws.SendReadingResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
public class SensorReadingService {

    @Autowired private DepartmentWeatherRecordRepository recordRepo;
    @Autowired private AlertRepository alertRepo;
    @Autowired private AnomalyDetectionModel anomalyModel;

    public SendReadingResponse processReading(SendReadingRequest req) {
        // Parse departmentCode
        String deptCode = "LIMA";
        boolean isTemp = true;
        if (req.getDeviceId() != null && req.getDeviceId().startsWith("METEO-")) {
            String[] parts = req.getDeviceId().split("-");
            if (parts.length >= 3) {
                deptCode = parts[1];
                isTemp = parts[2].equalsIgnoreCase("TEMP");
            }
        }

        DepartmentWeatherRecord record = new DepartmentWeatherRecord();
        record.setDepartmentCode(deptCode);
        record.setDepartmentName(req.getCity());
        record.setLatitude(req.getLatitude());
        record.setLongitude(req.getLongitude());
        record.setTimestamp(LocalDateTime.now());
        record.setIsAnomaly(false);
        record.setAnomalyScore(0.0);
        record.setSeverity("NORMAL");

        if (isTemp) {
            record.setTemperature(req.getValue());
        } else {
            record.setAirQualityAqi(req.getValue());
        }

        // Run anomaly detection
        AnomalyResult anomaly = anomalyModel.predict(req.getDeviceId());
        if (anomaly.isAnomaly()) {
            record.setIsAnomaly(true);
            record.setAnomalyScore(anomaly.getScore());
            record.setSeverity(anomaly.getSeverity());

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

        DepartmentWeatherRecord saved = recordRepo.save(record);

        SendReadingResponse resp = new SendReadingResponse();
        resp.setReadingId(saved.getId().toString());
        resp.setStatus("OK");
        resp.setAnomaly(anomaly.isAnomaly());
        resp.setMessage(anomaly.getMessage());
        return resp;
    }
}
