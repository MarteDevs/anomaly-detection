package com.iotmonitor.soap.simulator;

import com.iotmonitor.soap.client.OpenMeteoClient;
import com.iotmonitor.soap.dto.AirQualityData;
import com.iotmonitor.soap.dto.WeatherData;
import com.iotmonitor.soap.ml.AnomalyDetectionModel;
import com.iotmonitor.soap.ml.AnomalyResult;
import com.iotmonitor.soap.model.Alert;
import com.iotmonitor.soap.model.Device;
import com.iotmonitor.soap.model.SensorReading;
import com.iotmonitor.soap.repository.AlertRepository;
import com.iotmonitor.soap.repository.DeviceRepository;
import com.iotmonitor.soap.repository.SensorReadingRepository;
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
public class IoTSimulator {

    @Autowired private SensorReadingRepository readingRepo;
    @Autowired private DeviceRepository deviceRepo;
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
        log.info("Startup: Cargando lecturas iniciales reales desde APIs para los 25 departamentos...");
        new Thread(this::fetchRealReadings).start();
    }

    @Scheduled(fixedRate = 300000, initialDelay = 300000) // Cada 5 minutos (300,000 ms)
    public void scheduledFetch() {
        fetchRealReadings();
    }

    public synchronized void fetchRealReadings() {
        log.info("Iniciando consulta de datos meteorológicos y calidad de aire en tiempo real...");
        int successCount = 0;

        for (Department dept : DEPARTMENTS) {
            try {
                // 1. Obtener y guardar temperatura
                WeatherData weather = weatherClient.getCurrentWeather(dept.lat, dept.lon);
                if (weather != null && weather.getCurrent() != null) {
                    SensorReading tempReading = new SensorReading();
                    tempReading.setDeviceId("METEO-" + dept.code + "-TEMP");
                    tempReading.setSensorType("TEMPERATURE");
                    tempReading.setValue(weather.getTemperature());
                    tempReading.setUnit("°C");
                    tempReading.setCity(dept.name);
                    tempReading.setLatitude(dept.lat);
                    tempReading.setLongitude(dept.lon);
                    tempReading.setTimestamp(LocalDateTime.now());
                    tempReading.setIsAnomaly(false);
                    tempReading.setAnomalyScore(0.0);
                    tempReading.setSeverity("NORMAL");
 
                    checkAnomalyAndSave(tempReading);
                    successCount++;
                }
 
                // 2. Obtener y guardar calidad de aire (AQI)
                AirQualityData air = weatherClient.getAirQuality(dept.lat, dept.lon);
                if (air != null && air.getCurrent() != null) {
                    SensorReading aqiReading = new SensorReading();
                    aqiReading.setDeviceId("METEO-" + dept.code + "-AQI");
                    aqiReading.setSensorType("AIR_QUALITY");
                    aqiReading.setValue(air.getAqi());
                    aqiReading.setUnit("AQI");
                    aqiReading.setCity(dept.name);
                    aqiReading.setLatitude(dept.lat);
                    aqiReading.setLongitude(dept.lon);
                    aqiReading.setTimestamp(LocalDateTime.now());
                    aqiReading.setIsAnomaly(false);
                    aqiReading.setAnomalyScore(0.0);
                    aqiReading.setSeverity("NORMAL");
 
                    checkAnomalyAndSave(aqiReading);
                    successCount++;
                }

                // Respetar rate limits de la API
                Thread.sleep(150);
            } catch (Exception e) {
                log.warn("No se pudo obtener datos para el departamento {}: {}", dept.name, e.getMessage());
            }
        }
        log.info("Lectura en tiempo real finalizada. Guardadas {} nuevas lecturas.", successCount);
        
        // Entrenar el modelo si ya acumulamos suficientes datos reales
        try {
            if (readingRepo.count() >= 100 && !anomalyModel.isTrained()) {
                anomalyModel.train();
            }
        } catch (Exception e) {
            log.error("Error al re-entrenar modelo en recolección: {}", e.getMessage());
        }
    }

    private void checkAnomalyAndSave(SensorReading reading) {
        // Auto-registro del dispositivo
        deviceRepo.findByName(reading.getDeviceId()).orElseGet(() -> {
            Device d = new Device();
            d.setName(reading.getDeviceId());
            d.setCity(reading.getCity());
            d.setLatitude(reading.getLatitude());
            d.setLongitude(reading.getLongitude());
            d.setType(reading.getSensorType());
            d.setRegisteredAt(LocalDateTime.now());
            return deviceRepo.save(d);
        });

        // Correr detección de anomalías
        AnomalyResult anomaly = anomalyModel.predict(reading.getDeviceId());
        if (anomaly.isAnomaly()) {
            reading.setIsAnomaly(true);
            reading.setAnomalyScore(anomaly.getScore());
            reading.setSeverity(anomaly.getSeverity());

            Alert alert = new Alert();
            alert.setDeviceId(reading.getDeviceId());
            alert.setCity(reading.getCity());
            alert.setSeverity(anomaly.getSeverity());
            alert.setAnomalyScore(anomaly.getScore());
            alert.setMessage(anomaly.getMessage());
            alert.setTimestamp(LocalDateTime.now());
            alert.setResolved(false);
            alertRepo.save(alert);
            log.warn("¡ANOMALÍA DETECTADA REAL! Dispositivo: {}, Valor: {}{}, Score: {}", 
                reading.getDeviceId(), reading.getValue(), reading.getUnit(), anomaly.getScore());
        }

        readingRepo.save(reading);
    }
}
