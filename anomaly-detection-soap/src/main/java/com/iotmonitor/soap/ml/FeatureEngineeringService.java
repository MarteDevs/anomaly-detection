package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class FeatureEngineeringService {

    @Autowired private DepartmentWeatherRecordRepository recordRepo;

    public double[] extractFeatures(String deviceId, int lastN) {
        String deptCode = "LIMA";
        boolean isTemp = true;
        if (deviceId != null && deviceId.startsWith("METEO-")) {
            String[] parts = deviceId.split("-");
            if (parts.length >= 3) {
                deptCode = parts[1];
                isTemp = parts[2].equalsIgnoreCase("TEMP");
            }
        }

        List<DepartmentWeatherRecord> records = recordRepo
            .findRecentByDepartmentCode(deptCode, 20);

        if (records.isEmpty()) return new double[8];

        final boolean isTempMetric = isTemp;
        double[] values = records.stream()
            .mapToDouble(r -> isTempMetric ? (r.getTemperature() != null ? r.getTemperature() : 0.0)
                                           : (r.getAirQualityAqi() != null ? r.getAirQualityAqi() : 0.0))
            .toArray();

        double mean = Arrays.stream(values).average().orElse(0.0);
        double std = calcStd(values, mean);
        double trend = values.length > 1 ? values[0] - values[values.length - 1] : 0;
        int hour = LocalDateTime.now().getHour();
        int day = LocalDateTime.now().getDayOfWeek().getValue();
        double lag1 = values.length > 1 ? values[1] : values[0];
        double lag3 = values.length > 3 ? values[3] : values[0];

        return new double[]{values[0], mean, std, trend, hour, day, lag1, lag3};
    }

    public double[][] buildTrainingMatrix(List<DepartmentWeatherRecord> records) {
        return records.stream()
            .map(r -> extractFeatures("METEO-" + r.getDepartmentCode() + "-TEMP", 20))
            .toArray(double[][]::new);
    }

    private double calcStd(double[] values, double mean) {
        return Math.sqrt(Arrays.stream(values)
            .map(v -> Math.pow(v - mean, 2))
            .average().orElse(0.0));
    }
}
