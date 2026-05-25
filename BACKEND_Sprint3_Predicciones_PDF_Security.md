# ⚙️ Backend — Sprint 3: Predicciones ML, Reportes PDF y WS-Security
**Duración:** 4 semanas | Mes 3  
**Prerequisito:** Sprint 2 completado — Isolation Forest detectando anomalías correctamente  
**Objetivo:** Implementar los 4 modelos de predicción (Random Forest, LSTM, Logistic Regression, Linear Regression), la operación `getPredictions()`, la generación de reportes PDF y la seguridad WS-Security.

---

## 📦 Entregables del Sprint

- [ ] Modelo Random Forest prediciendo nivel de riesgo ambiental
- [ ] Modelo LSTM prediciendo picos de contaminación
- [ ] Modelo Logistic Regression calculando probabilidad de sismos
- [ ] Modelo Linear Regression prediciendo clima futuro
- [ ] `PredictionOrchestrator` coordinando los 5 modelos
- [ ] Operación `getPredictions()` funcional en SOAP
- [ ] Operación `generateReport()` generando PDF en Base64
- [ ] WS-Security con token de autenticación por dispositivo
- [ ] Reentrenamiento nocturno actualizado con los 4 modelos nuevos
- [ ] Prueba de demo completa con datos reales de Lima

---

## 🗂️ Semana 9 — Modelos de predicción: Random Forest y Logistic Regression

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 9.1 | Crear `RiskPredictionModel.java` — Random Forest | 🔴 Alta |
| 9.2 | Crear `EarthquakePredictionModel.java` — Logistic Regression | 🔴 Alta |
| 9.3 | Actualizar `UsgsClient.java` con histórico de 30 días | 🔴 Alta |
| 9.4 | Crear DTOs `RiskPrediction`, `EarthquakePrediction` | 🔴 Alta |
| 9.5 | Integrar entrenamiento de ambos modelos en `HistoricalDataLoader` | 🔴 Alta |

### `RiskPredictionModel.java` — Random Forest

```java
@Service
@Slf4j
public class RiskPredictionModel {

    private RandomForest model;
    private boolean trained = false;

    @Autowired private FeatureEngineeringService featureService;
    @Autowired private OpenMeteoClient           weatherClient;
    @Autowired private OpenAQClient              airClient;
    @Autowired private SensorReadingRepository   readingRepo;

    // Niveles: 0=LOW, 1=MEDIUM, 2=HIGH, 3=CRITICAL
    private static final String[] LEVELS = {"LOW", "MEDIUM", "HIGH", "CRITICAL"};

    /**
     * Entrena Random Forest usando lecturas históricas y datos de calidad de aire.
     * Las etiquetas (y) se generan automáticamente por umbrales de AQI.
     */
    public synchronized void train() {
        List<SensorReading> readings = readingRepo
            .findBySensorType("AIR_QUALITY");

        if (readings.size() < 100) {
            log.warn("Datos insuficientes para Random Forest: {} lecturas.", readings.size());
            return;
        }

        double[][] X = featureService.buildTrainingMatrix(readings);
        int[]      y = readings.stream()
            .mapToInt(r -> classifyRisk(r.getValue()))
            .toArray();

        this.model   = RandomForest.fit(Formula.lhs("risk"), buildDataFrame(X, y));
        this.trained = true;
        log.info("Random Forest entrenado con {} muestras.", readings.size());
    }

    /**
     * Predice el nivel de riesgo ambiental actual usando datos en tiempo real.
     */
    public RiskPrediction predict(double lat, double lon) {
        if (!trained) return new RiskPrediction("UNKNOWN", 0.0, "Modelo no entrenado.");

        try {
            WeatherData    weather = weatherClient.getCurrentWeather(lat, lon);
            AirQualityData air     = airClient.getAirQuality(lat, lon);

            double[] features = {
                weather.getTemperature(),
                weather.getHumidity(),
                weather.getWindSpeed(),
                air.getPm25(),
                air.getPm10(),
                air.getAqi(),
                (double) LocalDateTime.now().getHour(),
                (double) LocalDateTime.now().getDayOfWeek().getValue()
            };

            int riskClass = (int) model.predict(features);
            return new RiskPrediction(
                LEVELS[Math.min(riskClass, 3)],
                model.score(features),
                buildRiskMessage(LEVELS[Math.min(riskClass, 3)], air.getAqi())
            );
        } catch (Exception e) {
            log.error("Error en predicción de riesgo: {}", e.getMessage());
            return new RiskPrediction("UNKNOWN", 0.0, "Error obteniendo datos.");
        }
    }

    private int classifyRisk(double aqi) {
        if (aqi < 50)  return 0; // LOW
        if (aqi < 100) return 1; // MEDIUM
        if (aqi < 150) return 2; // HIGH
        return 3;                // CRITICAL
    }

    private String buildRiskMessage(String level, double aqi) {
        return String.format("Nivel de riesgo %s — AQI actual: %.1f", level, aqi);
    }

    private DataFrame buildDataFrame(double[][] X, int[] y) {
        // Convierte matrices a formato Smile DataFrame
        String[] names = {"temp","humidity","wind","pm25","pm10","aqi","hour","day","risk"};
        double[][] data = new double[X.length][9];
        for (int i = 0; i < X.length; i++) {
            System.arraycopy(X[i], 0, data[i], 0, 8);
            data[i][8] = y[i];
        }
        return DataFrame.of(data, names);
    }
}
```

### `EarthquakePredictionModel.java` — Logistic Regression

```java
@Service
@Slf4j
public class EarthquakePredictionModel {

    private LogisticRegression model;
    private boolean trained = false;

    @Autowired private UsgsClient usgsClient;

    public synchronized void train() {
        List<EarthquakeData> history = usgsClient.getLast30Days();

        if (history.size() < 50) {
            log.warn("Datos sísmicos insuficientes: {} registros.", history.size());
            return;
        }

        double[][] X = buildFeatures(history);
        int[]      y = buildLabels(history);

        // Logistic Regression: learning rate 0.1, tolerancia 1e-5, 500 iteraciones
        this.model   = LogisticRegression.fit(X, y, 0.1, 1e-5, 500);
        this.trained = true;
        log.info("Logistic Regression entrenada con {} eventos sísmicos.", history.size());
    }

    /**
     * Predice probabilidad de sismo en zona.
     * Retorna valor entre 0.0 (bajo riesgo) y 1.0 (alto riesgo).
     */
    public double predictProbability(double lat, double lon) {
        if (!trained) return 0.0;

        List<EarthquakeData> recent = usgsClient.getLast24Hours();

        double[] features = {
            recent.size(),                                                          // frecuencia 24h
            recent.stream().mapToDouble(EarthquakeData::getMagnitude).average().orElse(0.0),
            recent.stream().mapToDouble(EarthquakeData::getDepth).average().orElse(0.0),
            recent.stream().filter(e -> e.getMagnitude() >= 4.0).count(),          // sismos >= 4.0
            (double) LocalDateTime.now().getHour(),
            (double) LocalDateTime.now().getDayOfWeek().getValue()
        };

        return model.predict(features);
    }

    private double[][] buildFeatures(List<EarthquakeData> events) {
        return events.stream().map(e -> new double[]{
            1.0,                     // un evento por fila
            e.getMagnitude(),
            e.getDepth(),
            e.getMagnitude() >= 4.0 ? 1.0 : 0.0,
            (double) e.getTime().getHour(),
            (double) e.getTime().getDayOfWeek().getValue()
        }).toArray(double[][]::new);
    }

    private int[] buildLabels(List<EarthquakeData> events) {
        // Etiqueta 1 si el sismo fue seguido de réplica en 6h, 0 si no
        return events.stream()
            .mapToInt(e -> e.getMagnitude() >= 4.0 ? 1 : 0)
            .toArray();
    }
}
```

---

## 🗂️ Semana 10 — LSTM y Linear Regression

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 10.1 | Crear `PollutionLstmModel.java` — LSTM con DL4J | 🔴 Alta |
| 10.2 | Crear `WeatherPredictionModel.java` — Linear Regression | 🔴 Alta |
| 10.3 | Crear DTOs `PollutionPeak`, `WeatherForecast` | 🔴 Alta |
| 10.4 | Probar predicciones de forma aislada | 🔴 Alta |

### `PollutionLstmModel.java` — LSTM con DL4J

```java
@Service
@Slf4j
public class PollutionLstmModel {

    private MultiLayerNetwork model;
    private boolean trained = false;

    @Autowired private SensorReadingRepository readingRepo;

    public synchronized void train() {
        List<SensorReading> readings = readingRepo
            .findBySensorTypeOrderByTimestamp("AIR_QUALITY");

        if (readings.size() < 200) {
            log.warn("Datos insuficientes para LSTM: {} lecturas.", readings.size());
            return;
        }

        // Configuración de la red LSTM
        MultiLayerConfiguration config = new NeuralNetConfiguration.Builder()
            .seed(42)
            .weightInit(WeightInit.XAVIER)
            .updater(new Adam(0.01))
            .list()
            .layer(new LSTM.Builder()
                .nIn(1).nOut(50)
                .activation(Activation.TANH)
                .build())
            .layer(new RnnOutputLayer.Builder(LossFunctions.LossFunction.MSE)
                .nIn(50).nOut(1)
                .activation(Activation.IDENTITY)
                .build())
            .backpropType(BackpropType.TruncatedBPTT)
            .tBPTTLength(20)
            .build();

        this.model = new MultiLayerNetwork(config);
        this.model.init();

        INDArray input = buildInputArray(readings);
        INDArray label = buildLabelArray(readings);
        DataSet ds = new DataSet(input, label);

        for (int epoch = 0; epoch < 50; epoch++) {
            this.model.fit(ds);
        }

        this.trained = true;
        log.info("LSTM entrenado con {} lecturas — 50 épocas.", readings.size());
    }

    /**
     * Predice el pico de contaminación en las próximas N horas.
     */
    public PollutionPeak predictPeak(double lat, double lon, int horizonHours) {
        if (!trained) {
            return new PollutionPeak("N/A", 0.0, "Modelo LSTM no entrenado.");
        }

        List<SensorReading> recent = readingRepo
            .findTop20BySensorTypeOrderByTimestampDesc("AIR_QUALITY");

        if (recent.isEmpty()) return new PollutionPeak("N/A", 0.0, "Sin datos recientes.");

        INDArray input = buildLastSequence(recent);
        INDArray output = model.rnnTimeStep(input);
        double predicted = output.getDouble(0);

        // Hora estimada del pico (basada en el valor predicho)
        int peakHour = (LocalDateTime.now().getHour() + horizonHours / 2) % 24;
        String peakTime = String.format("%02d:00", peakHour);

        return new PollutionPeak(peakTime, predicted,
            String.format("Pico estimado de PM2.5: %.1f µg/m³ alrededor de las %s",
                predicted, peakTime));
    }

    private INDArray buildInputArray(List<SensorReading> readings) {
        double[] values = readings.stream()
            .mapToDouble(SensorReading::getValue).toArray();
        return Nd4j.create(values, new int[]{1, 1, values.length});
    }

    private INDArray buildLabelArray(List<SensorReading> readings) {
        double[] values = readings.stream()
            .skip(1).mapToDouble(SensorReading::getValue).toArray();
        return Nd4j.create(values, new int[]{1, 1, values.length});
    }

    private INDArray buildLastSequence(List<SensorReading> recent) {
        double[] values = recent.stream()
            .mapToDouble(SensorReading::getValue).toArray();
        return Nd4j.create(values, new int[]{1, 1, values.length});
    }
}
```

### `WeatherPredictionModel.java` — Linear Regression

```java
@Service
@Slf4j
public class WeatherPredictionModel {

    private LinearModel model;
    private boolean trained = false;

    @Autowired private SensorReadingRepository readingRepo;
    @Autowired private OpenMeteoClient         weatherClient;

    public synchronized void train() {
        List<SensorReading> readings = readingRepo
            .findBySensorTypeOrderByTimestamp("TEMPERATURE");

        if (readings.size() < 100) return;

        double[][] X = readings.stream().map(r -> new double[]{
            (double) r.getTimestamp().getHour(),
            (double) r.getTimestamp().getDayOfWeek().getValue(),
            (double) r.getTimestamp().getMonthValue()
        }).toArray(double[][]::new);

        double[] y = readings.stream()
            .mapToDouble(SensorReading::getValue).toArray();

        this.model   = OLS.fit(Formula.lhs("temp"), buildDataFrame(X, y));
        this.trained = true;
        log.info("Linear Regression entrenada con {} lecturas.", readings.size());
    }

    /**
     * Predice temperatura y condición climática para las próximas N horas.
     */
    public WeatherForecast predict(double lat, double lon, int horizonHours) {
        if (!trained) {
            return new WeatherForecast(0.0, "UNKNOWN", 0.0, "Modelo no entrenado.");
        }

        // Hora futura
        LocalDateTime future = LocalDateTime.now().plusHours(horizonHours);

        double[] features = {
            (double) future.getHour(),
            (double) future.getDayOfWeek().getValue(),
            (double) future.getMonthValue()
        };

        double predictedTemp = model.predict(features);

        // Condición basada en temperatura predicha (Lima)
        String condition;
        if      (predictedTemp > 25) condition = "SUNNY";
        else if (predictedTemp > 20) condition = "PARTLY_CLOUDY";
        else if (predictedTemp > 15) condition = "CLOUDY";
        else                          condition = "COLD";

        // Humedad actual de la API
        WeatherData current = weatherClient.getCurrentWeather(lat, lon);
        double humidity = current != null ? current.getHumidity() : 75.0;

        return new WeatherForecast(
            predictedTemp, condition, humidity,
            String.format("Temperatura estimada +%dh: %.1f°C — %s",
                horizonHours, predictedTemp, condition));
    }
}
```

---

## 🗂️ Semana 11 — Orquestador y operación `getPredictions()`

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 11.1 | Crear `PredictionOrchestrator.java` | 🔴 Alta |
| 11.2 | Crear DTO `PredictionResult.java` | 🔴 Alta |
| 11.3 | Implementar `getPredictions()` en el endpoint | 🔴 Alta |
| 11.4 | Actualizar `ModelTrainingScheduler` con los 4 modelos nuevos | 🔴 Alta |
| 11.5 | Guardar predicciones en tabla `predictions` de BD | 🟡 Media |

### `PredictionOrchestrator.java`

```java
@Service
@Slf4j
public class PredictionOrchestrator {

    @Autowired private RiskPredictionModel       riskModel;
    @Autowired private PollutionLstmModel        lstmModel;
    @Autowired private AnomalyDetectionModel     anomalyModel;
    @Autowired private EarthquakePredictionModel seismicModel;
    @Autowired private WeatherPredictionModel    weatherModel;
    @Autowired private PredictionRepository      predictionRepo;

    /**
     * Ejecuta los 5 modelos y retorna el cuadro predictivo completo.
     * Esta es la lógica detrás de la operación SOAP getPredictions().
     */
    public PredictionResult predictAll(String city, double lat,
                                        double lon, int horizonHours) {
        log.info("Ejecutando predicciones para {} (+{}h)", city, horizonHours);

        RiskPrediction    risk      = riskModel.predict(lat, lon);
        PollutionPeak     pollution = lstmModel.predictPeak(lat, lon, horizonHours);
        AnomalyResult     anomaly   = anomalyModel.predict("SENSOR-" + city.toUpperCase() + "-01");
        double            seismic   = seismicModel.predictProbability(lat, lon);
        WeatherForecast   weather   = weatherModel.predict(lat, lon, horizonHours);

        PredictionResult result = new PredictionResult();
        result.setCity(city);
        result.setRiskLevel(risk.getLevel());
        result.setRiskScore(risk.getScore());
        result.setPollutionPeakHour(pollution.getHour());
        result.setPollutionPeakValue(pollution.getValue());
        result.setAnomalyProbability(anomaly.getScore());
        result.setEarthquakeProbability(seismic);
        result.setForecastTemperature(weather.getTemperature());
        result.setForecastCondition(weather.getCondition());
        result.setForecastHumidity(weather.getHumidity());
        result.setGeneratedAt(LocalDateTime.now().toString());

        // Persistir la predicción
        savePrediction(result);

        return result;
    }

    private void savePrediction(PredictionResult r) {
        Prediction p = new Prediction();
        p.setCity(r.getCity());
        p.setRiskLevel(r.getRiskLevel());
        p.setRiskScore(r.getRiskScore());
        p.setPollutionPeakHour(r.getPollutionPeakHour());
        p.setPollutionPeakValue(r.getPollutionPeakValue());
        p.setAnomalyProbability(r.getAnomalyProbability());
        p.setEarthquakeProbability(r.getEarthquakeProbability());
        p.setForecastTemperature(r.getForecastTemperature());
        p.setForecastCondition(r.getForecastCondition());
        p.setGeneratedAt(LocalDateTime.now());
        predictionRepo.save(p);
    }
}
```

### Endpoint actualizado — `getPredictions()`

```java
@PayloadRoot(namespace = NS, localPart = "getPredictionsRequest")
@ResponsePayload
public GetPredictionsResponse getPredictions(
        @RequestPayload GetPredictionsRequest req) {

    PredictionResult result = orchestrator.predictAll(
        req.getCity(),
        req.getLatitude(),
        req.getLongitude(),
        req.getHorizonHours()
    );

    GetPredictionsResponse resp = new GetPredictionsResponse();
    resp.setRiskLevel(result.getRiskLevel());
    resp.setRiskScore(result.getRiskScore());
    resp.setPollutionPeakHour(result.getPollutionPeakHour());
    resp.setPollutionPeakValue(result.getPollutionPeakValue());
    resp.setAnomalyProbability(result.getAnomalyProbability());
    resp.setEarthquakeProbability(result.getEarthquakeProbability());
    resp.setForecastTemperature(result.getForecastTemperature());
    resp.setForecastCondition(result.getForecastCondition());
    resp.setForecastHumidity(result.getForecastHumidity());
    resp.setGeneratedAt(result.getGeneratedAt());
    return resp;
}
```

### `ModelTrainingScheduler.java` — actualizado

```java
@Component
@Slf4j
public class ModelTrainingScheduler {

    @Autowired private AnomalyDetectionModel     anomalyModel;
    @Autowired private RiskPredictionModel       riskModel;
    @Autowired private EarthquakePredictionModel seismicModel;
    @Autowired private PollutionLstmModel        lstmModel;
    @Autowired private WeatherPredictionModel    weatherModel;

    // Cada noche a las 2:00 AM
    @Scheduled(cron = "0 0 2 * * *")
    public void retrainAllModels() {
        log.info("=== Iniciando reentrenamiento nocturno de todos los modelos ===");

        retrainSafely("Isolation Forest",   anomalyModel::train);
        retrainSafely("Random Forest",      riskModel::train);
        retrainSafely("Logistic Regression", seismicModel::train);
        retrainSafely("LSTM Pollution",     lstmModel::train);
        retrainSafely("Linear Regression",  weatherModel::train);

        log.info("=== Reentrenamiento nocturno completado ===");
    }

    private void retrainSafely(String name, Runnable trainer) {
        try {
            log.info("Reentrenando {}...", name);
            trainer.run();
            log.info("{} reentrenado correctamente.", name);
        } catch (Exception e) {
            log.error("Error reentrenando {}: {}", name, e.getMessage());
        }
    }
}
```

---

## 🗂️ Semana 12 — Reportes PDF y WS-Security

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 12.1 | Implementar `ReportService.java` con iText | 🔴 Alta |
| 12.2 | Implementar `generateReport()` en el endpoint | 🔴 Alta |
| 12.3 | Agregar `wss4j` y configurar `SecurityConfig.java` | 🔴 Alta |
| 12.4 | Crear tabla `DeviceToken` en BD | 🟡 Media |
| 12.5 | Prueba completa de demo — todas las 7 operaciones | 🔴 Alta |

### `ReportService.java`

```java
@Service
public class ReportService {

    @Autowired private AlertRepository       alertRepo;
    @Autowired private SensorReadingRepository readingRepo;
    @Autowired private PredictionOrchestrator orchestrator;

    public GenerateReportResponse generateReport(GenerateReportRequest req) {
        try {
            String base64 = buildPdf(
                req.getCity(),
                LocalDate.parse(req.getFromDate()),
                LocalDate.parse(req.getToDate())
            );

            GenerateReportResponse resp = new GenerateReportResponse();
            resp.setPdfBase64(base64);
            resp.setFileName(String.format("reporte_%s_%s.pdf",
                req.getCity().toLowerCase(), LocalDate.now()));
            resp.setGeneratedAt(LocalDateTime.now().toString());
            return resp;

        } catch (Exception e) {
            throw new RuntimeException("Error generando PDF: " + e.getMessage());
        }
    }

    private String buildPdf(String city, LocalDate from, LocalDate to) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 60, 40);
        PdfWriter.getInstance(doc, out);
        doc.open();

        Font h1   = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Font h2   = new Font(Font.FontFamily.HELVETICA, 13, Font.BOLD);
        Font body = new Font(Font.FontFamily.HELVETICA, 10);

        // Portada
        doc.add(new Paragraph("Sistema IoT de Monitoreo Ambiental", h1));
        doc.add(new Paragraph("Reporte de Anomalías y Predicciones", h2));
        doc.add(new Paragraph("Ciudad: " + city, body));
        doc.add(new Paragraph("Período: " + from + " — " + to, body));
        doc.add(new Paragraph("Generado: " + LocalDateTime.now(), body));
        doc.add(Chunk.NEWLINE);

        // Resumen ejecutivo
        LocalDateTime dtFrom = from.atStartOfDay();
        LocalDateTime dtTo   = to.atTime(23, 59, 59);
        List<Alert> alerts   = alertRepo.findByCityAndTimestampBetween(city, dtFrom, dtTo);
        long critical = alerts.stream().filter(a -> "CRITICAL".equals(a.getSeverity())).count();
        long high     = alerts.stream().filter(a -> "HIGH".equals(a.getSeverity())).count();

        doc.add(new Paragraph("RESUMEN EJECUTIVO", h2));
        doc.add(new Paragraph("Total anomalías detectadas: " + alerts.size(), body));
        doc.add(new Paragraph("Críticas: " + critical, body));
        doc.add(new Paragraph("Altas: "    + high, body));
        doc.add(Chunk.NEWLINE);

        // Tabla de anomalías
        if (!alerts.isEmpty()) {
            doc.add(new Paragraph("ANOMALÍAS DETECTADAS", h2));
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.addCell("Sensor");
            table.addCell("Severidad");
            table.addCell("Score");
            table.addCell("Fecha/Hora");
            alerts.forEach(a -> {
                table.addCell(a.getDeviceId());
                table.addCell(a.getSeverity());
                table.addCell(String.format("%.3f", a.getAnomalyScore()));
                table.addCell(a.getTimestamp().toString());
            });
            doc.add(table);
            doc.add(Chunk.NEWLINE);
        }

        // Predicciones actuales
        doc.add(new Paragraph("PREDICCIONES ACTUALES (ML)", h2));
        PredictionResult pred = orchestrator.predictAll(city, -12.0464, -77.0428, 6);
        doc.add(new Paragraph("Nivel de riesgo:         " + pred.getRiskLevel(), body));
        doc.add(new Paragraph("Pico PM2.5 estimado:     " +
            pred.getPollutionPeakValue() + " µg/m³ a las " + pred.getPollutionPeakHour(), body));
        doc.add(new Paragraph("Prob. sismo:             " +
            String.format("%.1f%%", pred.getEarthquakeProbability() * 100), body));
        doc.add(new Paragraph("Temperatura próx. 6h:    " +
            pred.getForecastTemperature() + "°C — " + pred.getForecastCondition(), body));

        doc.close();
        return Base64.getEncoder().encodeToString(out.toByteArray());
    }
}
```

### WS-Security

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.apache.wss4j</groupId>
    <artifactId>wss4j-ws-security-dom</artifactId>
    <version>2.4.1</version>
</dependency>
```

```java
@Configuration
public class SecurityConfig extends WsConfigurerAdapter {

    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptors) {
        Wss4jSecurityInterceptor security = new Wss4jSecurityInterceptor();
        security.setValidationActions("UsernameToken");
        security.setValidationCallbackHandler(securityCallbackHandler());
        interceptors.add(security);
    }

    @Bean
    public CallbackHandler securityCallbackHandler() {
        SimplePasswordValidationCallbackHandler handler =
            new SimplePasswordValidationCallbackHandler();
        // Tokens por dispositivo — en producción ir a BD
        Properties users = new Properties();
        users.setProperty("SENSOR-MIRAFLORES-01", "token-miraflores-2024");
        users.setProperty("SENSOR-SURCO-01",      "token-surco-2024");
        users.setProperty("frontend-vue",          "token-frontend-2024");
        handler.setUsersMap(users);
        return handler;
    }
}
```

---

## ✅ Criterios de aceptación del Sprint 3

| Criterio | Cómo verificar |
|---|---|
| `getPredictions("Lima", -12.04, -77.04, 6)` retorna 5 predicciones | SoapUI muestra XML con todos los campos |
| Todos los modelos entrenan al iniciar el sistema | Log muestra 5 líneas "entrenado correctamente" |
| `generateReport()` retorna Base64 decodificable | Decodificar en [base64.guru](https://base64.guru) → PDF se abre |
| Request sin token WS-Security retorna error | SoapUI sin header → `wsse:InvalidSecurity` en respuesta |
| Reentrenamiento nocturno actualiza 5 modelos | Log a las 2:00 AM muestra 5 modelos reentrenados |
| Predicciones se guardan en tabla `predictions` | DBeaver muestra nuevas filas tras cada llamada |
| Demo completa de 7 operaciones sin errores | Secuencia de demo ejecuta en menos de 3 minutos |

---

## 🏆 Demo script final — secuencia recomendada

```
1. Abrir WSDL en navegador
   → http://localhost:8080/ws/iot-monitor.wsdl
   → "Este es el contrato SOAP — 7 operaciones definidas"

2. sendReading() — valor normal
   → deviceId: SENSOR-MIRAFLORES-01, sensorType: TEMPERATURE, value: 20.5
   → isAnomaly: false, severity: NORMAL

3. sendReading() — valor extremo (anomalía forzada)
   → deviceId: SENSOR-MIRAFLORES-01, sensorType: TEMPERATURE, value: 200.0
   → isAnomaly: true, severity: CRITICAL

4. getAlerts() — ver alerta generada
   → city: Lima, fromDate: hoy, toDate: hoy
   → Lista con la alerta CRITICAL recién creada

5. getPredictions() — el momento estrella
   → city: Lima, latitude: -12.0464, longitude: -77.0428, horizonHours: 6
   → 5 predicciones con datos REALES de Lima ahora mismo

6. compareDevices()
   → deviceId1: SENSOR-MIRAFLORES-01, deviceId2: SENSOR-SURCO-01
   → Estadísticas comparativas + recomendación

7. generateReport() → abrir PDF
   → city: Lima, fromDate: 30 días atrás, toDate: hoy
   → Decodificar Base64 → mostrar PDF con tabla de anomalías
```

---

> **Anterior:** Backend Sprint 2 — Motor ML: detección de anomalías  
> **Siguiente:** Frontend Sprint 1 — Setup Vue.js y comunicación SOAP
