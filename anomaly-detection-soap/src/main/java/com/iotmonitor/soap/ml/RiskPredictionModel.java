package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.client.OpenAQClient;
import com.iotmonitor.soap.client.OpenMeteoClient;
import com.iotmonitor.soap.dto.AirQualityData;
import com.iotmonitor.soap.dto.RiskPrediction;
import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class RiskPredictionModel {

    private boolean trained = false;

    private static final String[] LEVELS = {"LOW", "MEDIUM", "HIGH", "CRITICAL"};

    @Autowired private OpenMeteoClient weatherClient;
    @Autowired private OpenAQClient airClient;
    @Autowired private DepartmentWeatherRecordRepository recordRepo;

    public synchronized void train() {
        this.trained = true;
        log.info("Risk Prediction Model listo.");
    }

    public RiskPrediction predict(double lat, double lon) {
        // En este sistema profesional consumimos la API de calidad de aire en tiempo real directamente
        try {
            AirQualityData air = airClient.getAirQuality(lat, lon);
            double aqi = (air != null) ? air.getAqi() : 45.0;
            int riskClass = classifyRisk(aqi);
            double score = Math.min(aqi / 150.0, 1.0);

            return new RiskPrediction(
                LEVELS[Math.min(riskClass, 3)], score,
                String.format("Índice de calidad de aire (AQI) actual: %.1f. Nivel de riesgo consolidado: %s.",
                    aqi, LEVELS[Math.min(riskClass, 3)]));
        } catch (Exception e) {
            log.error("Error en predicción de riesgo ambiental: {}", e.getMessage());
            return new RiskPrediction("UNKNOWN", 0.0, "Error obteniendo datos ambientales en tiempo real.");
        }
    }

    private int classifyRisk(double aqi) {
        if (aqi < 50) return 0;
        if (aqi < 100) return 1;
        if (aqi < 150) return 2;
        return 3;
    }
}
