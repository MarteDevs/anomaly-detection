# ⚙️ Backend — Sprint 2: Motor ML — Detección de Anomalías
**Duración:** 4 semanas | Mes 2  
**Prerequisito:** Sprint 1 completado — SOAP corriendo, BD poblándose con lecturas del simulador  
**Objetivo:** Implementar el motor de ML que detecta anomalías en tiempo real usando Isolation Forest, el motor de alertas por severidad, y las operaciones `detectAnomaly()`, `getAlerts()` y `compareDevices()`.

---

## 📦 Entregables del Sprint

- [ ] Pipeline de Feature Engineering funcionando
- [ ] Carga histórica inicial de 30 días desde APIs externas
- [ ] Modelo Isolation Forest entrenado y detectando anomalías
- [ ] `sendReading()` actualizado — clasifica anomalía al guardar
- [ ] Operación `detectAnomaly()` funcional en SOAP
- [ ] Motor de alertas con niveles LOW / HIGH / CRITICAL
- [ ] Operación `getAlerts()` funcional en SOAP
- [ ] Operación `compareDevices()` funcional en SOAP
- [ ] Entidad `ModelMetadata` con métricas de cada modelo
- [ ] Pruebas de detección con valores extremos desde SoapUI

---

## 🗂️ Semana 5 — Feature Engineering y carga histórica

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 5.1 | Crear `FeatureEngineeringService.java` | 🔴 Alta |
| 5.2 | Crear `HistoricalDataLoader.java` | 🔴 Alta |
| 5.3 | Crear entidad y repositorio `ModelMetadata` | 🟡 Media |
| 5.4 | Crear paquete `ml/` con las clases base | 🔴 Alta |
| 5.5 | Poblar BD con 30 días de lecturas históricas al arrancar | 🔴 Alta |

### `FeatureEngineeringService.java`

```java
@Service
public class FeatureEngineeringService {

    @Autowired
    private SensorReadingRepository readingRepo;

    /**
     * Extrae vector de 8 features para ML a partir de las últimas N lecturas.
     *
     * Features:
     *   [0] valor actual
     *   [1] media móvil de las últimas N lecturas
     *   [2] desviación estándar
     *   [3] tendencia (diferencia entre primer y último valor)
     *   [4] hora del día (0-23)
     *   [5] día de la semana (1-7)
     *   [6] lag-1 (lectura anterior)
     *   [7] lag-3 (lectura hace 3 pasos)
     */
    public double[] extractFeatures(String deviceId, int lastN) {
        List<SensorReading> readings = readingRepo
            .findTopNByDeviceIdOrderByTimestampDesc(deviceId, lastN);

        if (readings.isEmpty()) return new double[8];

        double[] values = readings.stream()
            .mapToDouble(SensorReading::getValue)
            .toArray();

        double mean   = Arrays.stream(values).average().orElse(0.0);
        double std    = calcStd(values, mean);
        double trend  = values.length > 1 ? values[0] - values[values.length - 1] : 0;
        int hour      = LocalDateTime.now().getHour();
        int day       = LocalDateTime.now().getDayOfWeek().getValue();
        double lag1   = values.length > 1 ? values[1] : values[0];
        double lag3   = values.length > 3 ? values[3] : values[0];

        return new double[]{ values[0], mean, std, trend, hour, day, lag1, lag3 };
    }

    /**
     * Construye la matriz X completa con todas las lecturas de BD.
     * Se usa para entrenar los modelos ML.
     */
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
```

### `HistoricalDataLoader.java`

```java
@Component
public class HistoricalDataLoader implements ApplicationListener<ApplicationReadyEvent> {

    @Autowired private OpenMeteoClient    weatherClient;
    @Autowired private OpenAQClient       airClient;
    @Autowired private SensorReadingRepository readingRepo;
    @Autowired private AnomalyDetectionModel   anomalyModel;

    private static final double LIMA_LAT = -12.0464;
    private static final double LIMA_LON = -77.0428;
    private static final int    DAYS     = 30;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        long existing = readingRepo.count();
        if (existing >= 500) {
            log.info("BD ya tiene {} lecturas. Saltando carga histórica.", existing);
            anomalyModel.train(); // entrena con los datos existentes
            return;
        }

        log.info("Cargando {} días de datos históricos...", DAYS);
        loadHistoricalWeather();
        loadHistoricalAirQuality();
        log.info("Carga histórica completada. Entrenando modelo ML...");
        anomalyModel.train();
    }

    private void loadHistoricalWeather() {
        // Open-Meteo provee histórico con el param &start_date &end_date
        String startDate = LocalDate.now().minusDays(DAYS).toString();
        String endDate   = LocalDate.now().toString();

        WeatherHistoricalData data = weatherClient
            .getHistoricalWeather(LIMA_LAT, LIMA_LON, startDate, endDate);

        // Convierte cada punto histórico en un SensorReading
        if (data != null && data.getHourly() != null) {
            List<SensorReading> readings = new ArrayList<>();
            List<Double> temps = data.getHourly().getTemperature2m();

            for (int i = 0; i < temps.size(); i++) {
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
        // Similar para PM2.5 histórico
        AirQualityData air = airClient.getAirQuality(LIMA_LAT, LIMA_LON);
        if (air == null) return;

        SensorReading r = new SensorReading();
        r.setDeviceId("SENSOR-AIRE-LIMA-HIST");
        r.setSensorType("AIR_QUALITY");
        r.setValue(air.getPm25());
        r.setUnit("µg/m³");
        r.setCity("Lima");
        r.setTimestamp(LocalDateTime.now());
        r.setIsAnomaly(false);
        r.setAnomalyScore(0.0);
        r.setSeverity("NORMAL");
        readingRepo.save(r);
    }
}
```

### `ModelMetadata.java`

```java
@Entity @Data @Table(name = "model_metadata")
public class ModelMetadata {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String modelName;      // ISOLATION_FOREST, RANDOM_FOREST, etc.
    private String version;
    private Integer trainingSamples;
    private Double f1Score;
    private Double accuracy;
    private LocalDateTime trainedAt;
    private Boolean isActive;
}
```

---

## 🗂️ Semana 6 — Isolation Forest: detección en tiempo real

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 6.1 | Crear `AnomalyDetectionModel.java` | 🔴 Alta |
| 6.2 | Crear `AnomalyResult.java` (DTO) | 🔴 Alta |
| 6.3 | Actualizar `sendReading()` — clasifica al guardar | 🔴 Alta |
| 6.4 | Implementar `detectAnomaly()` en el endpoint | 🔴 Alta |
| 6.5 | Verificar con valores extremos desde SoapUI | 🔴 Alta |

### `AnomalyDetectionModel.java`

```java
@Service
@Slf4j
public class AnomalyDetectionModel {

    private IsolationForest model;
    private boolean trained = false;

    @Autowired private FeatureEngineeringService featureService;
    @Autowired private SensorReadingRepository   readingRepo;
    @Autowired private ModelMetadataRepository   metadataRepo;

    /**
     * Entrena el modelo con todas las lecturas históricas disponibles.
     * Mínimo 100 muestras requeridas.
     */
    public synchronized void train() {
        List<SensorReading> all = readingRepo.findAll();

        if (all.size() < 100) {
            log.warn("Datos insuficientes para entrenar: {} lecturas. Mínimo 100.", all.size());
            return;
        }

        double[][] X = featureService.buildTrainingMatrix(all);

        // Isolation Forest: 100 árboles, sub-muestra de 256
        this.model   = IsolationForest.fit(X, 100, 256);
        this.trained = true;

        // Guardar metadata del modelo
        ModelMetadata meta = new ModelMetadata();
        meta.setModelName("ISOLATION_FOREST");
        meta.setVersion("v" + LocalDate.now());
        meta.setTrainingSamples(all.size());
        meta.setTrainedAt(LocalDateTime.now());
        meta.setIsActive(true);
        metadataRepo.save(meta);

        log.info("Isolation Forest entrenado con {} muestras.", all.size());
    }

    /**
     * Predice si una lectura es anómala.
     * Retorna score 0-1: cuanto más alto, más anómalo.
     */
    public AnomalyResult predict(String deviceId) {
        if (!trained) {
            return new AnomalyResult(false, 0.0, "NORMAL",
                "Modelo no entrenado aún — acumulando datos.");
        }

        double[] features = featureService.extractFeatures(deviceId, 20);
        double score      = model.score(features);

        String severity;
        if      (score > 0.95) severity = "CRITICAL";
        else if (score > 0.85) severity = "HIGH";
        else if (score > 0.70) severity = "LOW";
        else                   severity = "NORMAL";

        boolean isAnomaly = score > 0.70;
        String message = isAnomaly
            ? String.format("Anomalía %s detectada. Score: %.3f", severity, score)
            : "Comportamiento normal del sensor.";

        return new AnomalyResult(isAnomaly, score, severity, message);
    }

    public boolean isTrained() { return trained; }
}
```

### `AnomalyResult.java`

```java
@Data
@AllArgsConstructor
public class AnomalyResult {
    private boolean isAnomaly;
    private double  score;
    private String  severity;   // NORMAL, LOW, HIGH, CRITICAL
    private String  message;
}
```

### `SensorReadingService.java` — actualizado con detección

```java
@Service
public class SensorReadingService {

    @Autowired private SensorReadingRepository readingRepo;
    @Autowired private AnomalyDetectionModel   anomalyModel;
    @Autowired private AlertService            alertService;

    public SendReadingResponse processReading(SendReadingRequest req) {
        // 1. Guardar la lectura
        SensorReading reading = new SensorReading();
        reading.setDeviceId(req.getDeviceId());
        reading.setSensorType(req.getSensorType());
        reading.setValue(req.getValue());
        reading.setUnit(req.getUnit());
        reading.setCity(req.getCity());
        reading.setLatitude(req.getLatitude());
        reading.setLongitude(req.getLongitude());
        reading.setTimestamp(LocalDateTime.now());

        // 2. Detectar anomalía inmediatamente
        AnomalyResult result = anomalyModel.predict(req.getDeviceId());
        reading.setIsAnomaly(result.isAnomaly());
        reading.setAnomalyScore(result.getScore());
        reading.setSeverity(result.getSeverity());
        readingRepo.save(reading);

        // 3. Generar alerta si es anómalo
        if (result.isAnomaly()) {
            alertService.createAlert(reading, result);
        }

        // 4. Respuesta SOAP
        SendReadingResponse response = new SendReadingResponse();
        response.setReadingId(String.valueOf(reading.getId()));
        response.setStatus("OK");
        response.setIsAnomaly(result.isAnomaly());
        response.setMessage(result.getMessage());
        return response;
    }
}
```

---

## 🗂️ Semana 7 — Motor de alertas y operación `getAlerts()`

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 7.1 | Crear `AlertService.java` completo | 🔴 Alta |
| 7.2 | Implementar `getAlerts()` en el endpoint | 🔴 Alta |
| 7.3 | Crear reglas de escalado por severidad | 🟡 Media |
| 7.4 | Probar getAlerts() filtrando por severidad | 🔴 Alta |

### `AlertService.java`

```java
@Service
public class AlertService {

    @Autowired private AlertRepository alertRepo;

    public void createAlert(SensorReading reading, AnomalyResult result) {
        Alert alert = new Alert();
        alert.setDeviceId(reading.getDeviceId());
        alert.setCity(reading.getCity());
        alert.setSeverity(result.getSeverity());
        alert.setAnomalyScore(result.getScore());
        alert.setMessage(buildMessage(reading, result));
        alert.setTimestamp(LocalDateTime.now());
        alert.setResolved(false);
        alertRepo.save(alert);
    }

    public GetAlertsResponse getAlerts(GetAlertsRequest req) {
        LocalDateTime from = LocalDate.parse(req.getFromDate()).atStartOfDay();
        LocalDateTime to   = LocalDate.parse(req.getToDate()).atTime(23, 59, 59);

        List<Alert> alerts = req.getSeverity() != null && !req.getSeverity().isEmpty()
            ? alertRepo.findByCityAndSeverityAndTimestampBetween(
                req.getCity(), req.getSeverity(), from, to)
            : alertRepo.findByCityAndTimestampBetween(
                req.getCity(), from, to);

        GetAlertsResponse response = new GetAlertsResponse();
        alerts.forEach(a -> {
            AlertDto dto = new AlertDto();
            dto.setAlertId(String.valueOf(a.getId()));
            dto.setDeviceId(a.getDeviceId());
            dto.setSeverity(a.getSeverity());
            dto.setAnomalyScore(a.getAnomalyScore());
            dto.setMessage(a.getMessage());
            dto.setTimestamp(a.getTimestamp().toString());
            dto.setResolved(a.getResolved());
            response.getAlerts().add(dto);
        });
        return response;
    }

    private String buildMessage(SensorReading r, AnomalyResult result) {
        return String.format(
            "Anomalía %s en sensor %s — Valor: %.2f %s — Score: %.3f",
            result.getSeverity(), r.getDeviceId(),
            r.getValue(), r.getUnit(), result.getScore());
    }
}
```

---

## 🗂️ Semana 8 — `compareDevices()` y reentrenamiento

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 8.1 | Implementar `compareDevices()` en el endpoint | 🔴 Alta |
| 8.2 | Crear `ComparisonService.java` | 🔴 Alta |
| 8.3 | Crear `ModelTrainingScheduler.java` | 🔴 Alta |
| 8.4 | Prueba de regresión: todas las operaciones del Sprint 1 siguen funcionando | 🔴 Alta |

### `ComparisonService.java`

```java
@Service
public class ComparisonService {

    @Autowired private SensorReadingRepository readingRepo;

    public CompareDevicesResponse compare(String id1, String id2) {
        List<SensorReading> r1 = readingRepo
            .findTop100ByDeviceIdOrderByTimestampDesc(id1);
        List<SensorReading> r2 = readingRepo
            .findTop100ByDeviceIdOrderByTimestampDesc(id2);

        double mean1 = calcMean(r1);
        double mean2 = calcMean(r2);
        double std1  = calcStd(r1, mean1);
        double std2  = calcStd(r2, mean2);
        double corr  = calcCorrelation(r1, r2);

        CompareDevicesResponse resp = new CompareDevicesResponse();
        resp.setDevice1Mean(mean1);
        resp.setDevice2Mean(mean2);
        resp.setDevice1StdDev(std1);
        resp.setDevice2StdDev(std2);
        resp.setCorrelation(corr);
        resp.setMoreStableDevice(std1 < std2 ? id1 : id2);
        resp.setRecommendation(buildRecommendation(std1, std2, id1, id2));
        return resp;
    }

    private double calcMean(List<SensorReading> readings) {
        return readings.stream()
            .mapToDouble(SensorReading::getValue)
            .average().orElse(0.0);
    }

    private double calcStd(List<SensorReading> readings, double mean) {
        return Math.sqrt(readings.stream()
            .mapToDouble(r -> Math.pow(r.getValue() - mean, 2))
            .average().orElse(0.0));
    }

    private double calcCorrelation(List<SensorReading> r1, List<SensorReading> r2) {
        int n = Math.min(r1.size(), r2.size());
        if (n == 0) return 0.0;
        double m1 = calcMean(r1.subList(0, n));
        double m2 = calcMean(r2.subList(0, n));
        double num = 0, d1 = 0, d2 = 0;
        for (int i = 0; i < n; i++) {
            double a = r1.get(i).getValue() - m1;
            double b = r2.get(i).getValue() - m2;
            num += a * b; d1 += a * a; d2 += b * b;
        }
        return (d1 == 0 || d2 == 0) ? 0 : num / Math.sqrt(d1 * d2);
    }

    private String buildRecommendation(double std1, double std2,
                                        String id1, String id2) {
        if (Math.abs(std1 - std2) < 0.5) return "Ambos sensores tienen comportamiento similar.";
        String stable   = std1 < std2 ? id1 : id2;
        String unstable = std1 < std2 ? id2 : id1;
        return String.format(
            "%s es más estable (std=%.2f). Revisar calibración de %s.",
            stable, Math.min(std1, std2), unstable);
    }
}
```

### `ModelTrainingScheduler.java`

```java
@Component
@Slf4j
public class ModelTrainingScheduler {

    @Autowired private AnomalyDetectionModel anomalyModel;

    // Cada noche a las 2:00 AM
    @Scheduled(cron = "0 0 2 * * *")
    public void retrainModels() {
        log.info("Iniciando reentrenamiento nocturno — Isolation Forest...");
        anomalyModel.train();
        log.info("Reentrenamiento completado.");
    }
}
```

---

## ✅ Criterios de aceptación del Sprint 2

| Criterio | Cómo verificar |
|---|---|
| Carga histórica ejecuta al arrancar | Log muestra "Carga histórica completada" |
| Isolation Forest entrena correctamente | Log muestra número de muestras usadas |
| `sendReading()` con valor extremo (temp=200°C) → CRITICAL | Campo `severity=CRITICAL` en BD |
| `detectAnomaly("SENSOR-MIRAFLORES-01", 20)` retorna score | SoapUI muestra score y severidad en XML |
| `getAlerts("Lima", "2024-01-01", "2024-12-31")` retorna lista | SoapUI muestra alertas en XML |
| `compareDevices()` retorna estadísticas | SoapUI muestra mean, std, correlation |
| Reentrenamiento nocturno está configurado | `@Scheduled` visible en logs al arrancar |

---

## 📊 Métricas del modelo Isolation Forest

Después de entrenar, guarda estas métricas en `ModelMetadata`:

| Métrica | Descripción | Umbral mínimo |
|---|---|---|
| Muestras de entrenamiento | Lecturas usadas | > 500 |
| Tasa de anomalías detectadas | % de lecturas marcadas anómalas | 5% — 15% |
| Score promedio en datos normales | Debe ser bajo | < 0.5 |
| Score en valores extremos | Debe ser alto | > 0.85 |

---

> **Anterior:** Backend Sprint 1 — Setup, WSDL y BD  
> **Siguiente:** Backend Sprint 3 — Predicciones ML, reportes PDF y WS-Security
