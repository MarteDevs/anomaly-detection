package com.iotmonitor.soap.service;

import com.iotmonitor.soap.model.SensorReading;
import com.iotmonitor.soap.repository.SensorReadingRepository;
import com.iotmonitor.soap.ws.GetDeviceStatusResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class DeviceService {

    @Autowired private SensorReadingRepository readingRepo;

    public GetDeviceStatusResponse getStatus(String deviceId) {
        GetDeviceStatusResponse resp = new GetDeviceStatusResponse();
        resp.setDeviceId(deviceId);

        var opt = readingRepo.findTopByDeviceIdOrderByTimestampDesc(deviceId);
        if (opt.isEmpty()) {
            resp.setStatus("NO_DATA");
            resp.setTrend("UNKNOWN");
            resp.setLastUpdated("NEVER");
            return resp;
        }

        SensorReading last = opt.get();
        resp.setLastValue(last.getValue());
        resp.setUnit(last.getUnit());
        resp.setSensorType(last.getSensorType());
        resp.setLastUpdated(last.getTimestamp()
            .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        resp.setStatus("ACTIVE");

        List<SensorReading> history = readingRepo
            .findTop20ByDeviceIdOrderByTimestampDesc(deviceId);
        resp.setTrend(calculateTrend(history));

        return resp;
    }

    private String calculateTrend(List<SensorReading> readings) {
        if (readings.size() < 3) return "STABLE";
        double recent = readings.subList(0, readings.size() / 2).stream()
            .mapToDouble(SensorReading::getValue).average().orElse(0);
        double older = readings.subList(readings.size() / 2, readings.size()).stream()
            .mapToDouble(SensorReading::getValue).average().orElse(0);
        double diff = recent - older;
        if (Math.abs(diff) < 1.0) return "STABLE";
        return diff > 0 ? "RISING" : "FALLING";
    }
}
