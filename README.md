# Sismoclima Perú 🌐🌋⛈️

**Sismoclima Perú** es una plataforma tecnológica avanzada y centro inteligente de prevención que consolida el monitoreo climático, la detección de anomalías ambientales en tiempo real y la predicción de actividad sismológica e índices de riesgo en todo el territorio nacional mediante modelos de Machine Learning.

La arquitectura del sistema consta de un **Backend SOAP desarrollado con Spring Boot** y un **Frontend interactivo basado en Vue 3 y Vite** que utiliza un diseño moderno con estética *Dark Glassmorphism* (vidrio esmerilado oscuro), libre de emojis planos y con iconografía vectorial de alta fidelidad.

---

## 🏗️ Arquitectura General

```mermaid
graph TD
    A[USGS Earthquake API] -->|Datos de Sismos| B(Spring Boot SOAP Backend)
    C[Open-Meteo & OpenAQ] -->|Clima y Calidad de Aire| B
    B -->|Modelos ML: Isolation Forest / Regresiones| B
    B -->|Servicios SOAP - XML| D[Vue 3 + Vite Frontend]
    D -->|Visualización Interactiva| E[Usuario Final]
    D -->|Descarga de PDF| E
```

### Componentes de la Solución:
1. **`anomaly-detection-soap`**: Servidor SOAP robusto que expone operaciones para la ingesta de lecturas, análisis de anomalías en tiempo real, predicciones multivariables y consultas de sismicidad (reciente e histórica).
2. **`iot-monitor-frontend`**: Panel interactivo con diseño responsivo premium, mapas dinámicos en formato oscuro (Leaflet), analíticas de sismos interactivos y generación de reportes meteorológicos en PDF.

---

## 🛠️ Stack Tecnológico

### Backend (`anomaly-detection-soap`):
*   **Core**: Java 21, Spring Boot 4.0.6 (Spring Web Services, Spring Data JPA).
*   **Base de Datos**: MySQL (Persistencia de datos meteorológicos y de calidad de aire de departamentos, alertas y predicciones).
*   **Machine Learning**:
    *   *Desviación Estándar y Z-Score Departamental*: Detección de anomalías en lecturas segmentadas por departamento para evitar falsos positivos climatológicos.
    *   *LSTM (DeepLearning4J)*: Pronóstico y predicción de picos de contaminación.
    *   *Regresiones y Análisis de Proximidad Sísmica (USGS)*: Cálculo de sismicidad geográfica regional mediante decaimiento por distancia (Haversine) y tiempo.
*   **Generación de Reportes**: iTextPDF para exportar resúmenes climáticos consolidados en formato PDF estructurado en Base64.
*   **Seguridad**: WS-Security (WSS4J) con token de usuario/contraseña para asegurar llamadas SOAP sensibles.

### Frontend (`iot-monitor-frontend`):
*   **Framework**: Vue 3 (Composition API, `<script setup>`).
*   **Empaquetador**: Vite 8.
*   **Estilos**: CSS nativo con variables personalizadas para soporte de *Dark Glassmorphism*, desenfoque por hardware (`backdrop-filter`) y efectos hover interactivos de brillo neón.
*   **Mapas**: Leaflet 1.9 con tiles oscuros CartoDB Dark Matter.
*   **Gráficos**: Chart.js 4 para tendencias de lecturas meteorológicas en tiempo real y histogramas de sismos mensuales.
*   **Iconos**: `@lucide/vue` (Lucide Icons) vectoriales nativos.

---

## 🚀 Instalación y Despliegue

### Requisitos Previos:
*   Java JDK 21+ instalado.
*   Node.js 18+ y npm instalados.
*   MySQL 8.0+ corriendo localmente en el puerto 3306.

---

### Paso 1: Configurar la Base de Datos
1. El backend creará automáticamente la base de datos `iot_monitor_db` al arrancar si no existe, gracias a los parámetros de conexión.
2. Si requieres cambiar las credenciales, edita el archivo de configuración del backend:
   📂 `anomaly-detection-soap/src/main/resources/application.yml`
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/iot_monitor_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
       username: root
       password: marte
   ```

### Paso 2: Ejecutar el Backend (SOAP)
1. Navega a la carpeta del backend:
   ```bash
   cd anomaly-detection-soap
   ```
2. Compila el proyecto con Maven (usando límites de memoria si se requiere en el host):
   ```bash
   ./mvnw.cmd compile
   ```
3. Ejecuta la aplicación de Spring Boot:
   ```bash
   ./mvnw.cmd spring-boot:run
   ```
   *El servidor SOAP estará disponible en: `http://localhost:8080/ws/iot-monitor.wsdl`*

### Paso 3: Ejecutar el Frontend (Vue/Vite)
1. Navega a la carpeta del frontend:
   ```bash
   cd iot-monitor-frontend
   ```
2. Instala las dependencias del proyecto:
   ```bash
   npm install
   ```
3. Configura el archivo de variables de entorno `.env` (si deseas desactivar los datos simulados e interactuar directo con el backend real):
   ```env
   VITE_USE_MOCK=false
   VITE_SOAP_URL=http://localhost:8080/ws
   VITE_SOAP_NAMESPACE=http://iotmonitor.com/soap
   ```
4. Ejecuta el servidor de desarrollo:
   ```bash
   npm run dev
   ```
   *Accede a la interfaz web en: `http://localhost:5173`*

---

## 📈 Funcionalidades Principales

### 1. Panel de Control de Estaciones Meteorológicas (Home/Estaciones)
*   Visualización de lecturas en tiempo real (Temperatura, Humedad, Calidad de Aire AQI) enviadas por las estaciones distribuidas en Perú (con nomenclatura profesional `METEO-[DEPT]-TEMP` y `METEO-[DEPT]-AQI`).
*   Indicadores de tendencia y estatus dinámicos mediante luces intermitentes neón.

### 2. Dashboard de Monitoreo General
*   Feed lateral e interactivo de **Sismos Recientes** detectados por el Servicio Geológico de EE. UU. (USGS) en territorio peruano durante las últimas 24 horas.
*   Gráficos climáticos en tiempo real y listado de alertas de anomalías del sistema.

### 3. Predicciones Científicas
*   Análisis interactivo del **Nivel de Riesgo Ambiental** consolidado (Bajo, Medio, Alto, Crítico) estimado en base a regresión multivariable de calidad del aire y clima locales.
*   Predicción de picos de contaminación del aire mediante redes recurrentes LSTM.
*   **Probabilidad de Sismo Localizada**: Estimación de probabilidad de sismos por departamento basada en la proximidad (distancia Haversine) de eventos históricos y recientes ponderados por su magnitud y recencia (decaimiento temporal).
*   **Pronóstico Sísmico Nacional**: Identificación en tiempo real del epicentro probable y la magnitud del próximo sismo perceptible a nivel país, justificado por la concentración de micro-sismos en fallas activas registradas por la USGS.

### 4. Análisis Sismológico Histórico (Sección Sismicidad)
*   **Filtro por Años (2020 a 2026)** y magnitudes mínimas configurables.
*   **Resúmenes Estadísticos**: Máxima magnitud registrada en el año, profundidad promedio y conteo total de eventos sísmicos perceptibles (magnitud $\ge 4.0$).
*   **Frecuencia Mensual**: Histograma de barras interactivo con Chart.js.
*   **Mapa de Calor Geográfico**: Círculos de impacto translúcidos en Leaflet con radios proporcionales a la liberación de energía sísmica.
*   **Paneo Interactivo**: Al hacer clic en cualquier sismo del listado derecho, el mapa vuela y centra suavemente la cámara sobre el epicentro.

### 5. Reportes Corporativos
*   Generación interactiva de resúmenes consolidados de mediciones por departamento.
*   Descarga directa de documentos PDF profesionales estructurados y firmados digitalmente.
