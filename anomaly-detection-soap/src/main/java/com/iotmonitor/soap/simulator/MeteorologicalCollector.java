package com.iotmonitor.soap.simulator;

import com.iotmonitor.soap.client.OpenMeteoClient;
import com.iotmonitor.soap.dto.AirQualityData;
import com.iotmonitor.soap.dto.WeatherData;
import com.iotmonitor.soap.ml.AnomalyDetectionModel;
import com.iotmonitor.soap.ml.AnomalyResult;
import com.iotmonitor.soap.model.Alert;
import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import com.iotmonitor.soap.repository.AlertRepository;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class MeteorologicalCollector {

    @Autowired private DepartmentWeatherRecordRepository recordRepo;
    @Autowired private AlertRepository alertRepo;
    @Autowired private OpenMeteoClient weatherClient;
    @Autowired private AnomalyDetectionModel anomalyModel;

    private static class Department {
        String name;
        String code;
        double lat;
        double lon;

        Department(String name, String code, double lat, double lon) {
            this.name = name;
            this.code = code;
            this.lat = lat;
            this.lon = lon;
        }
    }

    private static final List<Department> DEPARTMENTS = List.of(
        new Department("Amazonas", "AMAZONAS", -6.2294, -77.8690),
        new Department("Ancash", "ANCASH", -9.5278, -77.5278),
        new Department("Apurímac", "APURIMAC", -13.6339, -72.8814),
        new Department("Arequipa", "AREQUIPA", -16.4090, -71.5375),
        new Department("Ayacucho", "AYACUCHO", -13.1588, -74.2239),
        new Department("Cajamarca", "CAJAMARCA", -7.1638, -78.5003),
        new Department("Callao", "CALLAO", -12.0566, -77.1981),
        new Department("Cusco", "CUSCO", -13.5320, -71.9675),
        new Department("Huancavelica", "HUANCAVELICA", -12.7826, -74.9727),
        new Department("Huánuco", "HUANUCO", -9.9306, -76.2406),
        new Department("Ica", "ICA", -14.0678, -75.7286),
        new Department("Junín", "JUNIN", -12.0651, -75.2049),
        new Department("La Libertad", "LALIBERTAD", -8.1118, -79.0287),
        new Department("Lambayeque", "LAMBAYEQUE", -6.7719, -79.8441),
        new Department("Lima", "LIMA", -12.0464, -77.0428),
        new Department("Loreto", "LORETO", -3.7491, -73.2539),
        new Department("Madre de Dios", "MADREDEDIOS", -12.5933, -69.1833),
        new Department("Moquegua", "MOQUEGUA", -17.1983, -70.9356),
        new Department("Pasco", "PASCO", -10.6675, -76.2567),
        new Department("Piura", "PIURA", -5.1945, -80.6328),
        new Department("Puno", "PUNO", -15.8422, -70.0219),
        new Department("San Martín", "SANMARTIN", -6.0342, -76.9717),
        new Department("Tacna", "TACNA", -18.0169, -70.2502),
        new Department("Tumbes", "TUMBES", -3.5669, -80.4517),
        new Department("Ucayali", "UCAYALI", -8.3791, -74.5539)
    );

    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        log.info("Startup: Iniciando recolección de datos climatológicos para los 25 departamentos...");
        new Thread(this::fetchRealReadings).start();
    }

    @Scheduled(fixedRate = 300000, initialDelay = 300000) // Cada 5 minutos
    public void scheduledFetch() {
        fetchRealReadings();
    }

    public synchronized void fetchRealReadings() {
        log.info("Iniciando consulta de Open-Meteo para actualización de departamentos...");
        int successCount = 0;

        for (Department dept : DEPARTMENTS) {
            try {
                WeatherData weather = weatherClient.getCurrentWeather(dept.lat, dept.lon);
                AirQualityData air = weatherClient.getAirQuality(dept.lat, dept.lon);

                if (weather != null && weather.getCurrent() != null) {
                    DepartmentWeatherRecord record = new DepartmentWeatherRecord();
                    record.setDepartmentCode(dept.code);
                    record.setDepartmentName(dept.name);
                    record.setLatitude(dept.lat);
                    record.setLongitude(dept.lon);
                    record.setTimestamp(LocalDateTime.now());
                    
                    record.setTemperature(weather.getTemperature());
                    record.setRelativeHumidity(weather.getHumidity());
                    record.setWindSpeed(weather.getWindSpeed());
                    
                    if (air != null && air.getCurrent() != null) {
                        record.setAirQualityAqi(air.getAqi());
                        record.setPm25(air.getPm25());
                        record.setPm10(air.getPm10());
                    } else {
                        record.setAirQualityAqi(45.0); // Fallback
                    }

                    record.setIsAnomaly(false);
                    record.setAnomalyScore(0.0);
                    record.setSeverity("NORMAL");

                    checkAnomalyAndSave(record);
                    successCount++;
                }

                // Rate limit
                Thread.sleep(150);
            } catch (Exception e) {
                log.warn("No se pudo obtener datos para el departamento {}: {}", dept.name, e.getMessage());
            }
        }
        log.info("Actualización finalizada. Guardados {} registros de departamentos.", successCount);

        // Entrenar el modelo de anomalías locales
        try {
            if (recordRepo.count() >= 100 && !anomalyModel.isTrained()) {
                anomalyModel.train();
            }
        } catch (Exception e) {
            log.error("Error al entrenar modelo de anomalías: {}", e.getMessage());
        }
    }

    private void checkAnomalyAndSave(DepartmentWeatherRecord record) {
        AnomalyResult tempAnomaly = anomalyModel.predict("METEO-" + record.getDepartmentCode() + "-TEMP");
        AnomalyResult aqiAnomaly = anomalyModel.predict("METEO-" + record.getDepartmentCode() + "-AQI");

        boolean isAnomaly = tempAnomaly.isAnomaly() || aqiAnomaly.isAnomaly();
        double score = Math.max(tempAnomaly.getScore(), aqiAnomaly.getScore());
        String severity = "NORMAL";

        if (tempAnomaly.isAnomaly()) severity = tempAnomaly.getSeverity();
        else if (aqiAnomaly.isAnomaly()) severity = aqiAnomaly.getSeverity();

        if (isAnomaly) {
            record.setIsAnomaly(true);
            record.setAnomalyScore(score);
            record.setSeverity(severity);

            Alert alert = new Alert();
            alert.setDeviceId("METEO-" + record.getDepartmentCode());
            alert.setCity(record.getDepartmentName());
            alert.setSeverity(severity);
            alert.setAnomalyScore(score);
            alert.setMessage(tempAnomaly.isAnomaly() ? tempAnomaly.getMessage() : aqiAnomaly.getMessage());
            alert.setTimestamp(LocalDateTime.now());
            alert.setResolved(false);
            alertRepo.save(alert);

            log.warn("¡ANOMALÍA DETECTADA! Departamento: {}, Score: {}", record.getDepartmentName(), score);
        }

        recordRepo.save(record);
    }
}
