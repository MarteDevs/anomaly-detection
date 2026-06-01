package com.iotmonitor.soap.service;

import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
import com.iotmonitor.soap.ws.GetDeviceStatusResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class DeviceService {

    @Autowired private DepartmentWeatherRecordRepository recordRepo;

    public GetDeviceStatusResponse getStatus(String deviceId) {
        GetDeviceStatusResponse resp = new GetDeviceStatusResponse();
        resp.setDeviceId(deviceId);

        // Parse departmentCode and metric type from deviceId
        // Format: METEO-{DEPT_CODE}-{METRIC} (e.g. METEO-LIMA-TEMP or METEO-LIMA-AQI)
        String deptCode = "LIMA";
        boolean isTemp = true;

        if (deviceId != null && deviceId.startsWith("METEO-")) {
            String[] parts = deviceId.split("-");
            if (parts.length >= 3) {
                deptCode = parts[1];
                isTemp = parts[2].equalsIgnoreCase("TEMP");
            }
        }

        var opt = recordRepo.findTopByDepartmentCodeOrderByTimestampDesc(deptCode);
        if (opt.isEmpty()) {
            resp.setStatus("NO_DATA");
            resp.setTrend("UNKNOWN");
            resp.setLastUpdated("NEVER");
            resp.setLastValue(0.0);
            resp.setUnit(isTemp ? "°C" : "AQI");
            resp.setSensorType(isTemp ? "TEMPERATURE" : "AIR_QUALITY");
            return resp;
        }

        DepartmentWeatherRecord last = opt.get();
        double value = isTemp ? (last.getTemperature() != null ? last.getTemperature() : 0.0)
                              : (last.getAirQualityAqi() != null ? last.getAirQualityAqi() : 0.0);
        resp.setLastValue(value);
        resp.setUnit(isTemp ? "°C" : "AQI");
        resp.setSensorType(isTemp ? "TEMPERATURE" : "AIR_QUALITY");
        resp.setLastUpdated(last.getTimestamp() != null 
            ? last.getTimestamp().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            : "UNKNOWN");
        resp.setStatus("ACTIVE");

        // Calculate trend based on last 20 records of this department
        List<DepartmentWeatherRecord> history = recordRepo.findRecentByDepartmentCode(deptCode, 20);
        resp.setTrend(calculateTrend(history, isTemp));

        return resp;
    }

    private String calculateTrend(List<DepartmentWeatherRecord> readings, boolean isTemp) {
        if (readings.size() < 3) return "STABLE";
        double recent = readings.subList(0, readings.size() / 2).stream()
            .mapToDouble(r -> isTemp ? (r.getTemperature() != null ? r.getTemperature() : 0.0)
                                     : (r.getAirQualityAqi() != null ? r.getAirQualityAqi() : 0.0))
            .average().orElse(0);
        double older = readings.subList(readings.size() / 2, readings.size()).stream()
            .mapToDouble(r -> isTemp ? (r.getTemperature() != null ? r.getTemperature() : 0.0)
                                     : (r.getAirQualityAqi() != null ? r.getAirQualityAqi() : 0.0))
            .average().orElse(0);
        double diff = recent - older;
        if (Math.abs(diff) < 0.5) return "STABLE";
        return diff > 0 ? "RISING" : "FALLING";
    }
}
