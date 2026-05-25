package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.client.OpenMeteoClient;
import com.iotmonitor.soap.client.OpenAQClient;
import com.iotmonitor.soap.dto.AirQualityData;
import com.iotmonitor.soap.dto.WeatherHistoricalData;
import com.iotmonitor.soap.model.SensorReading;
import com.iotmonitor.soap.repository.SensorReadingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class HistoricalDataLoader {

    @Autowired private OpenMeteoClient weatherClient;
    @Autowired private OpenAQClient airClient;
    @Autowired private SensorReadingRepository readingRepo;
    @Autowired private AnomalyDetectionModel anomalyModel;

    private static final double LIMA_LAT = -12.0464;
    private static final double LIMA_LON = -77.0428;
    private static final int DAYS = 30;

    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        long existing = readingRepo.count();
        if (existing >= 500) {
            log.info("BD ya tiene {} lecturas. Saltando carga histórica.", existing);
            anomalyModel.train();
            return;
        }

        log.info("Cargando {} días de datos históricos...", DAYS);
        loadHistoricalWeather();
        loadHistoricalAirQuality();
        log.info("Carga histórica completada. Entrenando modelo ML...");
        anomalyModel.train();
    }

    private void loadHistoricalWeather() {
        String startDate = LocalDate.now().minusDays(DAYS).toString();
        String endDate = LocalDate.now().toString();

        WeatherHistoricalData data = weatherClient
            .getHistoricalWeather(LIMA_LAT, LIMA_LON, startDate, endDate);

        if (data != null && data.getHourly() != null && data.getHourly().getTemperature2m() != null) {
            List<SensorReading> readings = new ArrayList<>();
            List<Double> temps = data.getHourly().getTemperature2m();

            for (int i = 0; i < temps.size(); i++) {
                if (temps.get(i) == null) continue;
                SensorReading r = new SensorReading();
                r.setDeviceId("SENSOR-HISTORICO-LIMA");
                r.setSensorType("TEMPERATURE");
                r.setValue(temps.get(i));
                r.setUnit("°C");
                r.setCity("Lima");
                r.setLatitude(LIMA_LAT);
                r.setLongitude(LIMA_LON);
                r.setTimestamp(LocalDateTime.now().minusDays(DAYS).plusHours(i));
                r.setIsAnomaly(false);
                r.setAnomalyScore(0.0);
                r.setSeverity("NORMAL");
                readings.add(r);
            }
            readingRepo.saveAll(readings);
            log.info("Guardadas {} lecturas históricas de temperatura.", readings.size());
        }
    }

    private void loadHistoricalAirQuality() {
        AirQualityData air = airClient.getAirQuality(LIMA_LAT, LIMA_LON);
        if (air == null) return;

        SensorReading r = new SensorReading();
        r.setDeviceId("SENSOR-AIRE-LIMA-HIST");
        r.setSensorType("AIR_QUALITY");
        r.setValue(air.getPm25());
        r.setUnit("µg/m³");
        r.setCity("Lima");
        r.setLatitude(LIMA_LAT);
        r.setLongitude(LIMA_LON);
        r.setTimestamp(LocalDateTime.now());
        r.setIsAnomaly(false);
        r.setAnomalyScore(0.0);
        r.setSeverity("NORMAL");
        readingRepo.save(r);
    }
}
