package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.client.OpenMeteoClient;
import com.iotmonitor.soap.dto.WeatherData;
import com.iotmonitor.soap.dto.WeatherForecast;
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
public class WeatherPredictionModel {

    private double meanTemp;
    private double[] hourlyBias;
    private boolean trained = false;

    @Autowired private SensorReadingRepository readingRepo;
    @Autowired private OpenMeteoClient weatherClient;

    public synchronized void train() {
        List<SensorReading> readings = readingRepo
            .findBySensorTypeOrderByTimestampAsc("TEMPERATURE");

        if (readings.size() < 100) {
            log.warn("Datos insuficientes para Weather Model: {} lecturas.", readings.size());
            return;
        }

        double[] temps = readings.stream()
            .mapToDouble(SensorReading::getValue).toArray();

        meanTemp = Arrays.stream(temps).average().orElse(20.0);

        hourlyBias = new double[24];
        int[] hourCounts = new int[24];
        for (SensorReading r : readings) {
            int hour = r.getTimestamp().getHour();
            hourlyBias[hour] += r.getValue() - meanTemp;
            hourCounts[hour]++;
        }
        for (int h = 0; h < 24; h++) {
            if (hourCounts[h] > 0) hourlyBias[h] /= hourCounts[h];
        }

        this.trained = true;
        log.info("Weather Prediction Model entrenado con {} lecturas.", readings.size());
    }

    public WeatherForecast predict(double lat, double lon, int horizonHours) {
        if (!trained) {
            return new WeatherForecast(0.0, "UNKNOWN", 0.0, "Modelo no entrenado.");
        }

        LocalDateTime future = LocalDateTime.now().plusHours(horizonHours);
        int futureHour = future.getHour();
        double predictedTemp = meanTemp + hourlyBias[futureHour];

        String condition;
        if (predictedTemp > 25) condition = "SUNNY";
        else if (predictedTemp > 20) condition = "PARTLY_CLOUDY";
        else if (predictedTemp > 15) condition = "CLOUDY";
        else condition = "COLD";

        double humidity = 75.0;
        try {
            WeatherData current = weatherClient.getCurrentWeather(lat, lon);
            if (current != null) humidity = current.getHumidity();
        } catch (Exception e) {
            log.warn("Could not fetch current humidity: {}", e.getMessage());
        }

        return new WeatherForecast(
            predictedTemp, condition, humidity,
            String.format("Temperatura estimada +%dh: %.1f°C — %s",
                horizonHours, predictedTemp, condition));
    }
}
