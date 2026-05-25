package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.client.OpenAQClient;
import com.iotmonitor.soap.client.OpenMeteoClient;
import com.iotmonitor.soap.dto.AirQualityData;
import com.iotmonitor.soap.dto.RiskPrediction;
import com.iotmonitor.soap.dto.WeatherData;
import com.iotmonitor.soap.model.SensorReading;
import com.iotmonitor.soap.repository.SensorReadingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class RiskPredictionModel {

    private double meanAqi;
    private double stdAqi;
    private boolean trained = false;

    private static final String[] LEVELS = {"LOW", "MEDIUM", "HIGH", "CRITICAL"};

    @Autowired private OpenMeteoClient weatherClient;
    @Autowired private OpenAQClient airClient;
    @Autowired private SensorReadingRepository readingRepo;

    public synchronized void train() {
        List<SensorReading> readings = readingRepo.findBySensorType("AIR_QUALITY");

        if (readings.size() < 50) {
            log.warn("Datos insuficientes para Risk Model: {} lecturas.", readings.size());
            return;
        }

        double[] values = readings.stream().mapToDouble(SensorReading::getValue).toArray();
        meanAqi = Arrays.stream(values).average().orElse(50.0);
        stdAqi = Math.sqrt(Arrays.stream(values)
            .map(v -> Math.pow(v - meanAqi, 2)).average().orElse(1.0));

        this.trained = true;
        log.info("Risk Prediction Model entrenado con {} muestras.", readings.size());
    }

    public RiskPrediction predict(double lat, double lon) {
        if (!trained) return new RiskPrediction("UNKNOWN", 0.0, "Modelo no entrenado.");

        try {
            AirQualityData air = airClient.getAirQuality(lat, lon);
            double aqi = (air != null) ? air.getAqi() : 50.0;
            int riskClass = classifyRisk(aqi);
            double score = Math.min(aqi / 200.0, 1.0);

            return new RiskPrediction(
                LEVELS[Math.min(riskClass, 3)], score,
                String.format("Nivel de riesgo %s — AQI actual: %.1f",
                    LEVELS[Math.min(riskClass, 3)], aqi));
        } catch (Exception e) {
            log.error("Error en predicción de riesgo: {}", e.getMessage());
            return new RiskPrediction("UNKNOWN", 0.0, "Error obteniendo datos.");
        }
    }

    private int classifyRisk(double aqi) {
        if (aqi < 50) return 0;
        if (aqi < 100) return 1;
        if (aqi < 150) return 2;
        return 3;
    }
}
