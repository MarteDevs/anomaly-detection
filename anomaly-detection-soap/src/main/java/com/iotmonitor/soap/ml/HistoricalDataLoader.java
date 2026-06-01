package com.iotmonitor.soap.ml;

import com.iotmonitor.soap.client.OpenMeteoClient;
import com.iotmonitor.soap.dto.WeatherHistoricalData;
import com.iotmonitor.soap.model.DepartmentWeatherRecord;
import com.iotmonitor.soap.repository.DepartmentWeatherRecordRepository;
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
    @Autowired private DepartmentWeatherRecordRepository recordRepo;
    @Autowired private AnomalyDetectionModel anomalyModel;
    @Autowired private WeatherPredictionModel weatherModel;

    private static final int DAYS = 15; // 15 días para evitar payloads demasiado grandes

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
    public void onApplicationReady() {
        long existing = recordRepo.count();
        if (existing >= 1000) {
            log.info("BD ya tiene {} registros de clima de departamentos. Saltando carga histórica.", existing);
            anomalyModel.train();
            weatherModel.train();
            return;
        }

        log.info("Iniciando carga de datos históricos climáticos reales asíncronos para todos los departamentos...");
        new Thread(this::loadHistoricalDataForAllDepartments).start();
    }

    private void loadHistoricalDataForAllDepartments() {
        String startDate = LocalDate.now().minusDays(DAYS).toString();
        String endDate = LocalDate.now().toString();
        int loadedDepartments = 0;

        for (Department dept : DEPARTMENTS) {
            try {
                log.info("Cargando clima histórico de: {}...", dept.name);
                WeatherHistoricalData data = weatherClient.getHistoricalWeather(dept.lat, dept.lon, startDate, endDate);

                if (data != null && data.getHourly() != null && data.getHourly().getTemperature2m() != null) {
                    List<DepartmentWeatherRecord> records = new ArrayList<>();
                    List<Double> temps = data.getHourly().getTemperature2m();

                    for (int i = 0; i < temps.size(); i += 3) { // Muestrear cada 3 horas para evitar sobrecarga de la BD (24 / 3 = 8 registros diarios por departamento)
                        if (temps.get(i) == null) continue;
                        
                        DepartmentWeatherRecord r = new DepartmentWeatherRecord();
                        r.setDepartmentCode(dept.code);
                        r.setDepartmentName(dept.name);
                        r.setLatitude(dept.lat);
                        r.setLongitude(dept.lon);
                        r.setTimestamp(LocalDateTime.now().minusDays(DAYS).plusHours(i));
                        
                        r.setTemperature(temps.get(i));
                        r.setRelativeHumidity(65.0 + (Math.random() - 0.5) * 20); // Simular humedad coherente
                        r.setWindSpeed(8.0 + (Math.random() - 0.5) * 10);
                        r.setAirQualityAqi(30.0 + Math.random() * 60.0); // AQI simulado coherente para histórico
                        r.setPm25(5.0 + Math.random() * 20.0);
                        r.setPm10(10.0 + Math.random() * 35.0);

                        r.setIsAnomaly(false);
                        r.setAnomalyScore(0.0);
                        r.setSeverity("NORMAL");
                        records.add(r);
                    }
                    recordRepo.saveAll(records);
                    loadedDepartments++;
                }

                // Respetar rate limits de Open-Meteo
                Thread.sleep(200);
            } catch (Exception e) {
                log.warn("Error al cargar histórico de {}: {}", dept.name, e.getMessage());
            }
        }
        
        log.info("Carga histórica finalizada. {} departamentos cargados.", loadedDepartments);
        
        // Re-entrenar modelos ML locales
        anomalyModel.train();
        weatherModel.train();
    }
}
