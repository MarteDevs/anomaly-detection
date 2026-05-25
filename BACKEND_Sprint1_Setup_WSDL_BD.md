# ⚙️ Backend — Sprint 1: Setup, WSDL, Base de Datos y APIs Externas
**Duración:** 4 semanas | Mes 1  
**Objetivo:** Tener el servicio SOAP corriendo, la base de datos configurada, las 3 APIs REST externas integradas y el simulador IoT enviando lecturas reales.

---

## 📦 Entregables del Sprint

- [ ] Proyecto Spring-WS inicializado e importado en IntelliJ
- [ ] `pom.xml` completo con todas las dependencias
- [ ] WSDL contract-first con las 7 operaciones definidas
- [ ] Schema XSD con todos los tipos de datos
- [ ] Base de datos PostgreSQL con schema completo
- [ ] Operación `sendReading()` funcional
- [ ] Operación `getDeviceStatus()` funcional
- [ ] Cliente REST Open-Meteo (clima + calidad de aire)
- [ ] Cliente REST OpenAQ (estaciones reales)
- [ ] Cliente REST USGS (sismos Perú)
- [ ] Simulador IoT enviando datos cada 5 segundos
- [ ] CORS habilitado para Vue.js
- [ ] Pruebas exitosas desde SoapUI

---

## 🗂️ Semana 1 — Setup del proyecto

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 1.1 | Crear proyecto en [start.spring.io](https://start.spring.io) | 🔴 Alta |
| 1.2 | Configurar `pom.xml` con dependencias manuales | 🔴 Alta |
| 1.3 | Configurar `application.yml` | 🔴 Alta |
| 1.4 | Instalar PostgreSQL y crear BD `iot_monitor_db` | 🔴 Alta |
| 1.5 | Crear estructura de carpetas del proyecto | 🟡 Media |
| 1.6 | Habilitar CORS para el frontend Vue.js | 🔴 Alta |

### Configuración en Spring Initializr

```
Project:      Maven
Language:     Java
Spring Boot:  3.3.x
Packaging:    JAR
Java:         17

Group:        com.iotmonitor
Artifact:     anomaly-detection-soap
Package:      com.iotmonitor.soap

Dependencias a seleccionar:
  - Spring Web Services
  - Spring Web
  - Spring Data JPA
  - PostgreSQL Driver
  - Lombok
  - Spring Boot DevTools
  - Validation
```

### `pom.xml` — dependencias manuales a agregar

```xml
<!-- SOAP -->
<dependency>
    <groupId>wsdl4j</groupId>
    <artifactId>wsdl4j</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.ws</groupId>
    <artifactId>spring-ws-security</artifactId>
</dependency>

<!-- ML — Sprint 2 y 3, agregar ya para evitar problemas -->
<dependency>
    <groupId>com.github.haifengl</groupId>
    <artifactId>smile-core</artifactId>
    <version>3.0.1</version>
</dependency>
<dependency>
    <groupId>org.deeplearning4j</groupId>
    <artifactId>deeplearning4j-core</artifactId>
    <version>1.0.0-M2.1</version>
</dependency>
<dependency>
    <groupId>org.nd4j</groupId>
    <artifactId>nd4j-native-platform</artifactId>
    <version>1.0.0-M2.1</version>
</dependency>

<!-- PDF -->
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itextpdf</artifactId>
    <version>5.5.13.3</version>
</dependency>
```

### `application.yml`

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/iot_monitor_db
    username: postgres
    password: tu_password
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect

# CORS para Vue.js
cors:
  allowed-origins: http://localhost:5173
```

### Estructura de carpetas

```
src/main/java/com/iotmonitor/soap/
├── config/
│   ├── WebServiceConfig.java       ← configuración SOAP + WSDL
│   └── CorsConfig.java             ← CORS para Vue.js
├── endpoint/
│   └── IotMonitorEndpoint.java     ← @Endpoint con las 7 operaciones
├── service/
│   ├── SensorReadingService.java
│   ├── AlertService.java
│   └── ReportService.java
├── ml/                             ← vacío por ahora, se llena en Sprint 2
├── client/
│   ├── OpenMeteoClient.java
│   ├── OpenAQClient.java
│   └── UsgsClient.java
├── model/
│   ├── Device.java
│   ├── SensorReading.java
│   ├── Alert.java
│   └── Prediction.java
├── repository/
│   ├── DeviceRepository.java
│   ├── SensorReadingRepository.java
│   └── AlertRepository.java
└── simulator/
    └── IoTSimulator.java

src/main/resources/
├── wsdl/
│   ├── iot-monitor.wsdl
│   └── iot-monitor.xsd
└── application.yml
```

### `CorsConfig.java`

```java
@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/ws/**")
                    .allowedOrigins("http://localhost:5173") // Vue.js Vite
                    .allowedMethods("GET", "POST", "OPTIONS")
                    .allowedHeaders("*");
            }
        };
    }
}
```

---

## 🗂️ Semana 2 — WSDL contract-first y configuración SOAP

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 2.1 | Crear `iot-monitor.xsd` con todos los tipos | 🔴 Alta |
| 2.2 | Crear `iot-monitor.wsdl` con las 7 operaciones | 🔴 Alta |
| 2.3 | Crear `WebServiceConfig.java` | 🔴 Alta |
| 2.4 | Generar clases Java desde XSD con `xjc` | 🔴 Alta |
| 2.5 | Crear `IotMonitorEndpoint.java` con `@Endpoint` | 🔴 Alta |
| 2.6 | Verificar WSDL en `http://localhost:8080/ws/iot-monitor.wsdl` | 🔴 Alta |

### `iot-monitor.xsd` — tipos de datos

```xml
<?xml version="1.0" encoding="UTF-8"?>
<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
           targetNamespace="http://iotmonitor.com/soap"
           xmlns:tns="http://iotmonitor.com/soap"
           elementFormDefault="qualified">

  <!-- ── sendReading ─────────────────────────────────── -->
  <xs:element name="sendReadingRequest">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="deviceId"   type="xs:string"/>
        <xs:element name="sensorType" type="xs:string"/>
        <xs:element name="value"      type="xs:double"/>
        <xs:element name="unit"       type="xs:string"/>
        <xs:element name="city"       type="xs:string"/>
        <xs:element name="latitude"   type="xs:double"/>
        <xs:element name="longitude"  type="xs:double"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <xs:element name="sendReadingResponse">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="readingId"  type="xs:string"/>
        <xs:element name="status"     type="xs:string"/>
        <xs:element name="isAnomaly"  type="xs:boolean"/>
        <xs:element name="message"    type="xs:string"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <!-- ── getDeviceStatus ────────────────────────────── -->
  <xs:element name="getDeviceStatusRequest">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="deviceId" type="xs:string"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <xs:element name="getDeviceStatusResponse">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="deviceId"    type="xs:string"/>
        <xs:element name="lastValue"   type="xs:double"/>
        <xs:element name="unit"        type="xs:string"/>
        <xs:element name="sensorType"  type="xs:string"/>
        <xs:element name="trend"       type="xs:string"/>
        <xs:element name="lastUpdated" type="xs:string"/>
        <xs:element name="status"      type="xs:string"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <!-- ── detectAnomaly ──────────────────────────────── -->
  <xs:element name="detectAnomalyRequest">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="deviceId" type="xs:string"/>
        <xs:element name="lastN"    type="xs:int"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <xs:element name="detectAnomalyResponse">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="isAnomaly"    type="xs:boolean"/>
        <xs:element name="anomalyScore" type="xs:double"/>
        <xs:element name="severity"     type="xs:string"/>
        <xs:element name="message"      type="xs:string"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <!-- ── getAlerts ──────────────────────────────────── -->
  <xs:element name="getAlertsRequest">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="city"     type="xs:string"/>
        <xs:element name="fromDate" type="xs:string"/>
        <xs:element name="toDate"   type="xs:string"/>
        <xs:element name="severity" type="xs:string" minOccurs="0"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <xs:element name="getAlertsResponse">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="alerts" maxOccurs="unbounded">
          <xs:complexType>
            <xs:sequence>
              <xs:element name="alertId"      type="xs:string"/>
              <xs:element name="deviceId"     type="xs:string"/>
              <xs:element name="severity"     type="xs:string"/>
              <xs:element name="anomalyScore" type="xs:double"/>
              <xs:element name="message"      type="xs:string"/>
              <xs:element name="timestamp"    type="xs:string"/>
              <xs:element name="resolved"     type="xs:boolean"/>
            </xs:sequence>
          </xs:complexType>
        </xs:element>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <!-- ── compareDevices ─────────────────────────────── -->
  <xs:element name="compareDevicesRequest">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="deviceId1" type="xs:string"/>
        <xs:element name="deviceId2" type="xs:string"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <xs:element name="compareDevicesResponse">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="device1Mean"       type="xs:double"/>
        <xs:element name="device2Mean"       type="xs:double"/>
        <xs:element name="device1StdDev"     type="xs:double"/>
        <xs:element name="device2StdDev"     type="xs:double"/>
        <xs:element name="correlation"       type="xs:double"/>
        <xs:element name="moreStableDevice"  type="xs:string"/>
        <xs:element name="recommendation"    type="xs:string"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <!-- ── generateReport ─────────────────────────────── -->
  <xs:element name="generateReportRequest">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="city"       type="xs:string"/>
        <xs:element name="fromDate"   type="xs:string"/>
        <xs:element name="toDate"     type="xs:string"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <xs:element name="generateReportResponse">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="pdfBase64"    type="xs:string"/>
        <xs:element name="fileName"     type="xs:string"/>
        <xs:element name="generatedAt"  type="xs:string"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <!-- ── getPredictions ─────────────────────────────── -->
  <xs:element name="getPredictionsRequest">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="city"         type="xs:string"/>
        <xs:element name="latitude"     type="xs:double"/>
        <xs:element name="longitude"    type="xs:double"/>
        <xs:element name="horizonHours" type="xs:int"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

  <xs:element name="getPredictionsResponse">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="riskLevel"             type="xs:string"/>
        <xs:element name="riskScore"             type="xs:double"/>
        <xs:element name="pollutionPeakHour"     type="xs:string"/>
        <xs:element name="pollutionPeakValue"    type="xs:double"/>
        <xs:element name="anomalyProbability"    type="xs:double"/>
        <xs:element name="earthquakeProbability" type="xs:double"/>
        <xs:element name="forecastTemperature"   type="xs:double"/>
        <xs:element name="forecastCondition"     type="xs:string"/>
        <xs:element name="forecastHumidity"      type="xs:double"/>
        <xs:element name="generatedAt"           type="xs:string"/>
      </xs:sequence>
    </xs:complexType>
  </xs:element>

</xs:schema>
```

### `WebServiceConfig.java`

```java
@EnableWs
@Configuration
public class WebServiceConfig extends WsConfigurerAdapter {

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet>
            messageDispatcherServlet(ApplicationContext context) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(context);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    @Bean(name = "iot-monitor")
    public DefaultWsdl11Definition wsdl(XsdSchema iotSchema) {
        DefaultWsdl11Definition def = new DefaultWsdl11Definition();
        def.setPortTypeName("IotMonitorPort");
        def.setLocationUri("/ws");
        def.setTargetNamespace("http://iotmonitor.com/soap");
        def.setSchema(iotSchema);
        return def;
    }

    @Bean
    public XsdSchema iotSchema() {
        return new SimpleXsdSchema(
            new ClassPathResource("wsdl/iot-monitor.xsd"));
    }
}
```

### `IotMonitorEndpoint.java` — estructura base

```java
@Endpoint
public class IotMonitorEndpoint {

    private static final String NS = "http://iotmonitor.com/soap";

    @Autowired private SensorReadingService readingService;
    @Autowired private AlertService         alertService;
    @Autowired private DeviceService        deviceService;

    @PayloadRoot(namespace = NS, localPart = "sendReadingRequest")
    @ResponsePayload
    public SendReadingResponse sendReading(
            @RequestPayload SendReadingRequest req) {
        return readingService.processReading(req);
    }

    @PayloadRoot(namespace = NS, localPart = "getDeviceStatusRequest")
    @ResponsePayload
    public GetDeviceStatusResponse getDeviceStatus(
            @RequestPayload GetDeviceStatusRequest req) {
        return deviceService.getStatus(req.getDeviceId());
    }

    // detectAnomaly(), getAlerts(), compareDevices(),
    // generateReport(), getPredictions() — se implementan en Sprint 2 y 3
}
```

---

## 🗂️ Semana 3 — Entidades y repositorios JPA

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 3.1 | Crear entidad `Device` | 🔴 Alta |
| 3.2 | Crear entidad `SensorReading` | 🔴 Alta |
| 3.3 | Crear entidad `Alert` | 🔴 Alta |
| 3.4 | Crear entidad `Prediction` | 🟡 Media |
| 3.5 | Crear todos los repositorios JPA | 🔴 Alta |
| 3.6 | Implementar `SensorReadingService` | 🔴 Alta |
| 3.7 | Implementar `DeviceService` | 🔴 Alta |

### Entidades

```java
// Device.java
@Entity @Data @Table(name = "devices")
public class Device {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String name;
    private String city;
    private Double latitude;
    private Double longitude;
    private String type;           // TEMPERATURE, AIR_QUALITY, SEISMIC
    private LocalDateTime registeredAt;
}

// SensorReading.java
@Entity @Data @Table(name = "sensor_readings")
public class SensorReading {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String deviceId;
    private String sensorType;
    private Double value;
    private String unit;
    private String city;
    private Double latitude;
    private Double longitude;
    private LocalDateTime timestamp;
    private Boolean isAnomaly;
    private Double anomalyScore;
    private String severity;       // NORMAL, LOW, HIGH, CRITICAL
}

// Alert.java
@Entity @Data @Table(name = "alerts")
public class Alert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String deviceId;
    private String city;
    private String severity;
    private Double anomalyScore;
    private String message;
    private LocalDateTime timestamp;
    private Boolean resolved;
}

// Prediction.java
@Entity @Data @Table(name = "predictions")
public class Prediction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String city;
    private String riskLevel;
    private Double riskScore;
    private String pollutionPeakHour;
    private Double pollutionPeakValue;
    private Double anomalyProbability;
    private Double earthquakeProbability;
    private Double forecastTemperature;
    private String forecastCondition;
    private LocalDateTime generatedAt;
}
```

### Repositorios

```java
public interface SensorReadingRepository extends JpaRepository<SensorReading, Long> {
    List<SensorReading> findTop20ByDeviceIdOrderByTimestampDesc(String deviceId);
    List<SensorReading> findByCityAndTimestampBetween(
        String city, LocalDateTime from, LocalDateTime to);
    Optional<SensorReading> findTopByDeviceIdOrderByTimestampDesc(String deviceId);
}

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByCityAndTimestampBetween(
        String city, LocalDateTime from, LocalDateTime to);
    List<Alert> findByResolvedFalse();
    List<Alert> findByCityAndSeverityAndTimestampBetween(
        String city, String severity, LocalDateTime from, LocalDateTime to);
}

public interface DeviceRepository extends JpaRepository<Device, String> {
    List<Device> findByCity(String city);
    Optional<Device> findByName(String name);
}
```

---

## 🗂️ Semana 4 — Clientes REST y simulador IoT

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 4.1 | Crear `OpenMeteoClient.java` | 🔴 Alta |
| 4.2 | Crear `OpenAQClient.java` | 🔴 Alta |
| 4.3 | Crear `UsgsClient.java` | 🔴 Alta |
| 4.4 | Crear DTOs de respuesta para cada API | 🔴 Alta |
| 4.5 | Crear `IoTSimulator.java` | 🔴 Alta |
| 4.6 | Probar flujo completo en SoapUI | 🔴 Alta |

### `OpenMeteoClient.java`

```java
@Service
public class OpenMeteoClient {

    private final RestTemplate rest = new RestTemplate();

    private static final String WEATHER_URL =
        "https://api.open-meteo.com/v1/forecast" +
        "?latitude={lat}&longitude={lon}" +
        "&current=temperature_2m,relative_humidity_2m,wind_speed_10m,precipitation";

    private static final String AIR_URL =
        "https://air-quality-api.open-meteo.com/v1/air-quality" +
        "?latitude={lat}&longitude={lon}" +
        "&current=pm10,pm2_5,carbon_monoxide,nitrogen_dioxide,european_aqi";

    public WeatherData getCurrentWeather(double lat, double lon) {
        return rest.getForObject(WEATHER_URL, WeatherData.class, lat, lon);
    }

    public AirQualityData getAirQuality(double lat, double lon) {
        return rest.getForObject(AIR_URL, AirQualityData.class, lat, lon);
    }
}
```

### `UsgsClient.java`

```java
@Service
public class UsgsClient {

    private final RestTemplate rest = new RestTemplate();

    // Sismos en Perú últimas 24h, magnitud >= 2.0
    private static final String URL =
        "https://earthquake.usgs.gov/fdsnws/event/1/query" +
        "?format=geojson&minmagnitude=2.0" +
        "&minlatitude=-18&maxlatitude=-0.1" +
        "&minlongitude=-81&maxlongitude=-68" +
        "&orderby=time&limit=50";

    public UsgsResponse getLast24Hours() {
        return rest.getForObject(URL + "&starttime={start}",
            UsgsResponse.class,
            LocalDate.now().toString());
    }
}
```

### `IoTSimulator.java`

```java
@Component
public class IoTSimulator {

    @Autowired private SensorReadingService readingService;
    private final Random random = new Random();

    // Sensores simulados en Lima
    private static final List<String[]> SENSORS = List.of(
        new String[]{"SENSOR-MIRAFLORES-01", "TEMPERATURE",  "°C",  "Lima"},
        new String[]{"SENSOR-SURCO-01",      "AIR_QUALITY",  "AQI", "Lima"},
        new String[]{"SENSOR-CALLAO-01",     "HUMIDITY",     "%",   "Lima"},
        new String[]{"SENSOR-BARRANCO-01",   "TEMPERATURE",  "°C",  "Lima"}
    );

    @Scheduled(fixedRate = 5000)
    public void sendSimulatedReadings() {
        SENSORS.forEach(sensor -> {
            SensorReading reading = new SensorReading();
            reading.setDeviceId(sensor[0]);
            reading.setSensorType(sensor[1]);
            reading.setValue(generateValue(sensor[1]));
            reading.setUnit(sensor[2]);
            reading.setCity(sensor[3]);
            reading.setLatitude(-12.0464);
            reading.setLongitude(-77.0428);
            reading.setTimestamp(LocalDateTime.now());
            reading.setIsAnomaly(false);
            reading.setAnomalyScore(0.0);
            reading.setSeverity("NORMAL");
            readingService.save(reading);
        });
    }

    private double generateValue(String type) {
        return switch (type) {
            case "TEMPERATURE"  -> 18.0 + random.nextGaussian() * 3;
            case "AIR_QUALITY"  -> 45.0 + random.nextGaussian() * 20;
            case "HUMIDITY"     -> 75.0 + random.nextGaussian() * 10;
            default             -> random.nextDouble() * 100;
        };
    }
}
```

---

## ✅ Criterios de aceptación del Sprint 1

| Criterio | Cómo verificar |
|---|---|
| WSDL accesible | `http://localhost:8080/ws/iot-monitor.wsdl` abre en el navegador |
| `sendReading()` funciona | SoapUI envía lectura → aparece en tabla `sensor_readings` de PostgreSQL |
| `getDeviceStatus()` funciona | SoapUI consulta `SENSOR-MIRAFLORES-01` → retorna última lectura |
| Open-Meteo integrado | Log muestra temperatura actual de Lima al iniciar |
| USGS integrado | Log muestra sismos recientes de Perú al iniciar |
| Simulador activo | Tabla `sensor_readings` crece cada 5 segundos automáticamente |
| CORS habilitado | `curl -X OPTIONS http://localhost:8080/ws` retorna headers CORS |

---

## 🛠️ Herramientas necesarias

| Herramienta | Uso |
|---|---|
| IntelliJ IDEA Community | IDE principal |
| PostgreSQL 16 | Base de datos |
| SoapUI Open Source | Probar servicios SOAP |
| DBeaver | Visualizar tablas de la BD |
| Postman | Probar clientes REST antes de integrar |

---

> **Siguiente:** Backend Sprint 2 — Motor ML: detección de anomalías
