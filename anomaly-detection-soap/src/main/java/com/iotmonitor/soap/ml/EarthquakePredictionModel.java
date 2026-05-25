package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.client.UsgsClient;
import com.iotmonitor.soap.dto.EarthquakeData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class EarthquakePredictionModel {

    private double avgMagnitude;
    private double avgFrequency;
    private boolean trained = false;

    @Autowired private UsgsClient usgsClient;

    public synchronized void train() {
        List<EarthquakeData> history = usgsClient.getLast30Days();

        if (history.size() < 10) {
            log.warn("Datos sísmicos insuficientes: {} registros.", history.size());
            return;
        }

        avgMagnitude = history.stream()
            .mapToDouble(EarthquakeData::getMagnitude).average().orElse(3.0);
        avgFrequency = history.size() / 30.0;

        this.trained = true;
        log.info("Earthquake Prediction Model entrenado con {} eventos sísmicos.", history.size());
    }

    public double predictProbability(double lat, double lon) {
        if (!trained) return 0.0;

        List<EarthquakeData> recent = usgsClient.getLast24Hours();
        double recentFreq = recent.size();
        double recentAvgMag = recent.stream()
            .mapToDouble(EarthquakeData::getMagnitude).average().orElse(0.0);
        long significantCount = recent.stream()
            .filter(e -> e.getMagnitude() >= 4.0).count();

        double freqRatio = recentFreq / Math.max(avgFrequency, 1.0);
        double magRatio = recentAvgMag / Math.max(avgMagnitude, 1.0);
        double sigFactor = significantCount > 0 ? 0.3 : 0.0;

        return Math.min((freqRatio * 0.3 + magRatio * 0.3 + sigFactor) / 1.5, 1.0);
    }
}
