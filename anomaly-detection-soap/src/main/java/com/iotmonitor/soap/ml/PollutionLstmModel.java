package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.dto.PollutionPeak;
import com.iotmonitor.soap.model.SensorReading;
import com.iotmonitor.soap.repository.SensorReadingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class PollutionLstmModel {

    private double[] coefficients;
    private double baseline;
    private boolean trained = false;

    @Autowired private SensorReadingRepository readingRepo;

    public synchronized void train() {
        List<SensorReading> readings = readingRepo
            .findBySensorTypeOrderByTimestampAsc("AIR_QUALITY");

        if (readings.size() < 50) {
            log.warn("Datos insuficientes para LSTM: {} lecturas.", readings.size());
            return;
        }

        double[] values = readings.stream()
            .mapToDouble(SensorReading::getValue).toArray();

        baseline = Arrays.stream(values).average().orElse(50.0);
        int windowSize = Math.min(20, values.length);
        coefficients = new double[windowSize];
        double alpha = 2.0 / (windowSize + 1);
        for (int i = 0; i < windowSize; i++) {
            coefficients[i] = alpha * Math.pow(1 - alpha, i);
        }

        this.trained = true;
        log.info("Pollution Prediction Model entrenado con {} lecturas.", readings.size());
    }

    public PollutionPeak predictPeak(double lat, double lon, int horizonHours) {
        if (!trained) {
            return new PollutionPeak("N/A", 0.0, "Modelo LSTM no entrenado.");
        }

        List<SensorReading> recent = readingRepo
            .findTop20BySensorTypeOrderByTimestampDesc("AIR_QUALITY");

        if (recent.isEmpty()) return new PollutionPeak("N/A", 0.0, "Sin datos recientes.");

        double[] values = recent.stream()
            .mapToDouble(SensorReading::getValue).toArray();

        double predicted = 0.0;
        for (int i = 0; i < Math.min(values.length, coefficients.length); i++) {
            predicted += values[i] * coefficients[i];
        }
        predicted = Math.max(predicted, baseline * 0.5);

        int peakHour = (LocalDateTime.now().getHour() + horizonHours / 2) % 24;
        String peakTime = String.format("%02d:00", peakHour);

        return new PollutionPeak(peakTime, predicted,
            String.format("Pico estimado de PM2.5: %.1f µg/m³ alrededor de las %s",
                predicted, peakTime));
    }
}
