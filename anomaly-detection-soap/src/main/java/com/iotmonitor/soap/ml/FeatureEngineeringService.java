package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.model.SensorReading;
import com.iotmonitor.soap.repository.SensorReadingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class FeatureEngineeringService {

    @Autowired private SensorReadingRepository readingRepo;

    public double[] extractFeatures(String deviceId, int lastN) {
        List<SensorReading> readings = readingRepo
            .findTop20ByDeviceIdOrderByTimestampDesc(deviceId);

        if (readings.isEmpty()) return new double[8];

        double[] values = readings.stream()
            .mapToDouble(SensorReading::getValue).toArray();

        double mean = Arrays.stream(values).average().orElse(0.0);
        double std = calcStd(values, mean);
        double trend = values.length > 1 ? values[0] - values[values.length - 1] : 0;
        int hour = LocalDateTime.now().getHour();
        int day = LocalDateTime.now().getDayOfWeek().getValue();
        double lag1 = values.length > 1 ? values[1] : values[0];
        double lag3 = values.length > 3 ? values[3] : values[0];

        return new double[]{values[0], mean, std, trend, hour, day, lag1, lag3};
    }

    public double[][] buildTrainingMatrix(List<SensorReading> readings) {
        return readings.stream()
            .map(r -> extractFeatures(r.getDeviceId(), 20))
            .toArray(double[][]::new);
    }

    private double calcStd(double[] values, double mean) {
        return Math.sqrt(Arrays.stream(values)
            .map(v -> Math.pow(v - mean, 2))
            .average().orElse(0.0));
    }
}
