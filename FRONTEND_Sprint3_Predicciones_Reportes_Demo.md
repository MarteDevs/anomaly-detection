# 🖥️ Frontend — Sprint 3: Predicciones ML, Reportes PDF y Demo Final
**Duración:** 2 semanas | Mes 3 (paralelo a Backend Sprint 3)  
**Prerequisito:** Sprint 2 completado — Dashboard funcionando con datos reales  
**Objetivo:** Construir la vista de predicciones ML con las 5 tarjetas interactivas, la descarga de reportes PDF desde el SOAP, el diseño final responsive y el script de demo para la exposición.

---

## 📦 Entregables del Sprint

- [ ] `PredictionsView.vue` con las 5 tarjetas de predicción ML
- [ ] `PredictionCard.vue` — tarjeta individual por modelo
- [ ] `RiskGauge.vue` — indicador visual de nivel de riesgo
- [ ] `ReportView.vue` — formulario + descarga de PDF
- [ ] Descarga automática del PDF desde el SOAP (Base64 → blob)
- [ ] Navbar con navegación entre todas las vistas
- [ ] Diseño final responsive para móvil y desktop
- [ ] Demo script implementado paso a paso en la app
- [ ] Manejo de estados de carga para ML (puede tardar)
- [ ] Página de error 404

---

## 🗂️ Semana 7 — Vista de predicciones ML

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 7.1 | Crear `PredictionCard.vue` | 🔴 Alta |
| 7.2 | Crear `RiskGauge.vue` — indicador visual | 🔴 Alta |
| 7.3 | Crear `PredictionsView.vue` completo | 🔴 Alta |
| 7.4 | Integrar `getPredictions()` con el SOAP real | 🔴 Alta |
| 7.5 | Crear `usePredictions.js` composable | 🟡 Media |
| 7.6 | Auto-refresh de predicciones cada 10 minutos | 🟡 Media |

### `composables/usePredictions.js`

```js
import { ref, onMounted } from 'vue'
import { SoapService }    from '../services/SoapService'
import { mockPredictions } from '../mock/mockData'

export function usePredictions() {
  const predictions = ref(null)
  const loading     = ref(false)
  const error       = ref(null)
  const lastUpdated = ref(null)

  const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

  async function fetchPredictions() {
    loading.value = true
    error.value   = null
    try {
      if (USE_MOCK) {
        // Simular delay de ML
        await new Promise(r => setTimeout(r, 800))
        predictions.value = mockPredictions
      } else {
        predictions.value = await SoapService.getPredictions({
          city:         'Lima',
          latitude:     -12.0464,
          longitude:    -77.0428,
          horizonHours: 6
        })
      }
      lastUpdated.value = new Date().toLocaleTimeString('es-PE')
    } catch (err) {
      error.value = 'Error obteniendo predicciones: ' + err.message
    } finally {
      loading.value = false
    }
  }

  onMounted(() => {
    fetchPredictions()
    // Refrescar cada 10 minutos (los modelos ML no cambian tan rápido)
    setInterval(fetchPredictions, 10 * 60 * 1000)
  })

  return { predictions, loading, error, lastUpdated, fetchPredictions }
}
```

### `components/PredictionCard.vue`

```vue
<template>
  <div class="pred-card" :class="`pred-${color}`">
    <div class="pred-header">
      <span class="pred-icon">{{ icon }}</span>
      <span class="pred-label">{{ label }}</span>
    </div>

    <div class="pred-main">
      <span class="pred-value">{{ value }}</span>
      <span class="pred-unit">{{ unit }}</span>
    </div>

    <div class="pred-bar" v-if="showBar">
      <div class="pred-bar-fill" :style="{ width: barWidth + '%' }"></div>
    </div>

    <div class="pred-desc">{{ description }}</div>

    <div class="pred-badge" v-if="badge" :class="`badge-${badgeColor}`">
      {{ badge }}
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label:       { type: String,  required: true },
  value:       { type: [String, Number], required: true },
  unit:        { type: String,  default: '' },
  description: { type: String,  default: '' },
  icon:        { type: String,  default: '📊' },
  color:       { type: String,  default: 'blue' },
  badge:       { type: String,  default: '' },
  badgeColor:  { type: String,  default: 'gray' },
  showBar:     { type: Boolean, default: false },
  barPercent:  { type: Number,  default: 0 }
})

const barWidth = computed(() => Math.min(100, Math.max(0, props.barPercent)))
</script>

<style scoped>
.pred-card         { border-radius: 14px; padding: 22px; color: white;
                     display: flex; flex-direction: column; gap: 10px;
                     transition: transform 0.2s; }
.pred-card:hover   { transform: translateY(-3px); }
.pred-blue         { background: linear-gradient(135deg, #3b82f6, #1e40af); }
.pred-red          { background: linear-gradient(135deg, #ef4444, #991b1b); }
.pred-orange       { background: linear-gradient(135deg, #f97316, #c2410c); }
.pred-purple       { background: linear-gradient(135deg, #8b5cf6, #5b21b6); }
.pred-green        { background: linear-gradient(135deg, #22c55e, #15803d); }
.pred-header       { display: flex; align-items: center; gap: 10px; }
.pred-icon         { font-size: 22px; }
.pred-label        { font-size: 12px; font-weight: 500; opacity: 0.85;
                     text-transform: uppercase; letter-spacing: 0.05em; }
.pred-main         { display: flex; align-items: baseline; gap: 6px; }
.pred-value        { font-size: 36px; font-weight: 700; line-height: 1; }
.pred-unit         { font-size: 14px; opacity: 0.8; }
.pred-bar          { background: rgba(255,255,255,0.2); border-radius: 99px;
                     height: 6px; overflow: hidden; }
.pred-bar-fill     { height: 100%; background: white; border-radius: 99px;
                     transition: width 0.5s ease; }
.pred-desc         { font-size: 12px; opacity: 0.8; line-height: 1.5; }
.pred-badge        { display: inline-block; padding: 3px 10px;
                     border-radius: 20px; font-size: 11px; font-weight: 600;
                     background: rgba(255,255,255,0.2); }
</style>
```

### `components/RiskGauge.vue`

```vue
<template>
  <div class="gauge-wrap">
    <svg viewBox="0 0 200 120" class="gauge-svg">
      <!-- Arco de fondo -->
      <path d="M 20 100 A 80 80 0 0 1 180 100" fill="none" stroke="#e5e7eb" stroke-width="16"
            stroke-linecap="round"/>
      <!-- Arco de progreso -->
      <path :d="arcPath" fill="none" :stroke="arcColor" stroke-width="16"
            stroke-linecap="round" class="arc-progress"/>
      <!-- Texto central -->
      <text x="100" y="85" text-anchor="middle" class="gauge-level" :fill="arcColor">
        {{ level }}
      </text>
      <text x="100" y="105" text-anchor="middle" class="gauge-sub">
        Nivel de riesgo
      </text>
    </svg>
    <!-- Etiquetas -->
    <div class="gauge-labels">
      <span>LOW</span><span>MED</span><span>HIGH</span><span>CRIT</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  level: { type: String, default: 'LOW' },
  score: { type: Number, default: 0 }
})

const LEVELS = { LOW: 0.15, MEDIUM: 0.42, HIGH: 0.70, CRITICAL: 0.95 }
const COLORS  = { LOW: '#22c55e', MEDIUM: '#f59e0b', HIGH: '#f97316', CRITICAL: '#dc2626' }

const arcColor = computed(() => COLORS[props.level] || '#22c55e')

const arcPath = computed(() => {
  const percent = LEVELS[props.level] || 0.15
  const angle   = -180 + (percent * 180)
  const rad     = (angle * Math.PI) / 180
  const x       = 100 + 80 * Math.cos(rad)
  const y       = 100 + 80 * Math.sin(rad)
  return `M 20 100 A 80 80 0 0 1 ${x.toFixed(1)} ${y.toFixed(1)}`
})
</script>

<style scoped>
.gauge-wrap    { display: flex; flex-direction: column; align-items: center; }
.gauge-svg     { width: 200px; }
.arc-progress  { transition: stroke-dasharray 0.6s ease; }
.gauge-level   { font-size: 20px; font-weight: 700; }
.gauge-sub     { font-size: 10px; fill: #9ca3af; }
.gauge-labels  { display: flex; gap: 28px; font-size: 11px;
                 color: #9ca3af; margin-top: -10px; }
</style>
```

### `views/PredictionsView.vue`

```vue
<template>
  <div class="predictions">
    <div class="pred-header">
      <div>
        <h1>🔮 Predicciones ML</h1>
        <p v-if="lastUpdated">Actualizado: {{ lastUpdated }}</p>
      </div>
      <button class="refresh-btn" @click="fetchPredictions" :disabled="loading">
        {{ loading ? '⏳ Calculando...' : '🔄 Actualizar' }}
      </button>
    </div>

    <!-- Loading state -->
    <div v-if="loading" class="loading-ml">
      <div class="spinner"></div>
      <p>Los modelos ML están calculando predicciones...</p>
      <small>Este proceso puede tardar unos segundos</small>
    </div>

    <!-- Error state -->
    <ErrorMessage v-else-if="error" :message="error" />

    <!-- Predicciones -->
    <template v-else-if="predictions">

      <!-- Gauge de riesgo -->
      <div class="risk-section">
        <RiskGauge :level="predictions.riskLevel" :score="predictions.riskScore" />
        <div class="risk-info">
          <h2>Nivel de riesgo ambiental: {{ predictions.riskLevel }}</h2>
          <p>Score del modelo: {{ (predictions.riskScore * 100).toFixed(1) }}%</p>
          <p>Generado: {{ predictions.generatedAt }}</p>
        </div>
      </div>

      <!-- Las 5 tarjetas de predicción -->
      <div class="pred-grid">
        <PredictionCard
          label="Riesgo ambiental"
          :value="predictions.riskLevel"
          icon="🌍"
          color="red"
          :badge="predictions.riskLevel"
          :show-bar="true"
          :bar-percent="predictions.riskScore * 100"
          :description="`Score: ${(predictions.riskScore * 100).toFixed(1)}% — basado en AQI, temperatura y viento`"
        />

        <PredictionCard
          label="Pico de contaminación"
          :value="predictions.pollutionPeakValue?.toFixed(1)"
          unit="µg/m³"
          icon="💨"
          color="orange"
          :badge="'~' + predictions.pollutionPeakHour"
          :description="`Pico de PM2.5 estimado alrededor de las ${predictions.pollutionPeakHour} — Modelo LSTM`"
        />

        <PredictionCard
          label="Probabilidad de anomalía"
          :value="(predictions.anomalyProbability * 100).toFixed(0)"
          unit="%"
          icon="⚠️"
          color="purple"
          :show-bar="true"
          :bar-percent="predictions.anomalyProbability * 100"
          :description="`Isolation Forest detecta ${(predictions.anomalyProbability * 100).toFixed(0)}% de probabilidad de anomalía futura`"
        />

        <PredictionCard
          label="Probabilidad de sismo"
          :value="(predictions.earthquakeProbability * 100).toFixed(1)"
          unit="%"
          icon="🌋"
          color="red"
          :show-bar="true"
          :bar-percent="predictions.earthquakeProbability * 100"
          :description="`Regresión Logística basada en actividad sísmica reciente en Perú — USGS`"
        />

        <PredictionCard
          label="Clima próximas 6h"
          :value="predictions.forecastTemperature?.toFixed(1)"
          unit="°C"
          icon="⛅"
          color="green"
          :badge="predictions.forecastCondition"
          :description="`Humedad estimada: ${predictions.forecastHumidity?.toFixed(0)}% — Regresión Lineal + Open-Meteo`"
        />
      </div>

    </template>
  </div>
</template>

<script setup>
import { usePredictions } from '../composables/usePredictions'
import PredictionCard     from '../components/PredictionCard.vue'
import RiskGauge          from '../components/RiskGauge.vue'
import ErrorMessage       from '../components/ErrorMessage.vue'

const { predictions, loading, error, lastUpdated, fetchPredictions } = usePredictions()
</script>

<style scoped>
.predictions     { max-width: 1200px; margin: 0 auto; padding: 24px; }
.pred-header     { display: flex; justify-content: space-between;
                   align-items: flex-start; margin-bottom: 28px; }
.pred-header h1  { font-size: 22px; font-weight: 700; }
.pred-header p   { font-size: 13px; color: #6b7280; margin-top: 4px; }
.refresh-btn     { padding: 10px 20px; background: #111827; color: white;
                   border: none; border-radius: 8px; cursor: pointer; font-size: 14px; }
.refresh-btn:disabled { opacity: 0.5; cursor: not-allowed; }
.loading-ml      { text-align: center; padding: 60px; color: #6b7280; }
.spinner         { width: 40px; height: 40px; border: 3px solid #e5e7eb;
                   border-top-color: #3b82f6; border-radius: 50%;
                   animation: spin 0.8s linear infinite; margin: 0 auto 16px; }
@keyframes spin  { to { transform: rotate(360deg); } }
.risk-section    { display: flex; align-items: center; gap: 32px;
                   background: white; border-radius: 14px; padding: 24px;
                   border: 1px solid #e5e7eb; margin-bottom: 24px; }
.risk-info h2    { font-size: 18px; font-weight: 600; }
.risk-info p     { color: #6b7280; font-size: 14px; margin-top: 6px; }
.pred-grid       { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
@media (max-width: 900px) { .pred-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 600px) { .pred-grid { grid-template-columns: 1fr; } }
</style>
```

---

## 🗂️ Semana 8 — Reportes PDF, Navbar y Demo Final

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 8.1 | Crear `ReportView.vue` con formulario | 🔴 Alta |
| 8.2 | Implementar descarga PDF desde Base64 | 🔴 Alta |
| 8.3 | Crear `NavBar.vue` con navegación global | 🔴 Alta |
| 8.4 | Integrar NavBar en `App.vue` | 🔴 Alta |
| 8.5 | Diseño responsive completo | 🟡 Media |
| 8.6 | Crear `NotFoundView.vue` (404) | 🟡 Media |
| 8.7 | Prueba final: demo completa de todas las vistas | 🔴 Alta |

### `views/ReportView.vue`

```vue
<template>
  <div class="report">
    <h1>📄 Generar Reporte PDF</h1>
    <p>El reporte incluye anomalías detectadas, alertas y predicciones ML del período.</p>

    <div class="report-form">
      <div class="form-group">
        <label>Ciudad</label>
        <select v-model="form.city">
          <option>Lima</option>
          <option>Callao</option>
        </select>
      </div>

      <div class="form-group">
        <label>Fecha inicio</label>
        <input type="date" v-model="form.fromDate" :max="today" />
      </div>

      <div class="form-group">
        <label>Fecha fin</label>
        <input type="date" v-model="form.toDate" :max="today" />
      </div>

      <button class="generate-btn" @click="generatePdf" :disabled="loading">
        {{ loading ? '⏳ Generando PDF...' : '📥 Generar y descargar' }}
      </button>
    </div>

    <ErrorMessage v-if="error" :message="error" />

    <!-- Preview después de generar -->
    <div v-if="generated" class="success-box">
      ✅ Reporte generado correctamente
      <button class="download-btn" @click="downloadAgain">
        📥 Descargar de nuevo: {{ fileName }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { SoapService }   from '../services/SoapService'
import ErrorMessage      from '../components/ErrorMessage.vue'

const form = ref({
  city:     'Lima',
  fromDate: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
  toDate:   new Date().toISOString().split('T')[0]
})

const loading   = ref(false)
const error     = ref(null)
const generated = ref(false)
const fileName  = ref('')
let   lastBase64 = ''

const today = computed(() => new Date().toISOString().split('T')[0])

async function generatePdf() {
  loading.value   = false
  error.value     = null
  generated.value = false

  if (form.value.fromDate > form.value.toDate) {
    error.value = 'La fecha inicio no puede ser mayor a la fecha fin.'
    return
  }

  loading.value = true
  try {
    const result = await SoapService.generateReport(form.value)
    lastBase64       = result.pdfBase64
    fileName.value   = result.fileName
    downloadPdf(result.pdfBase64, result.fileName)
    generated.value  = true
  } catch (err) {
    error.value = 'Error generando el reporte: ' + err.message
  } finally {
    loading.value = false
  }
}

function downloadPdf(base64, name) {
  // Convertir Base64 → Blob → descarga automática
  const binary  = atob(base64)
  const bytes   = new Uint8Array(binary.length)
  for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i)
  const blob    = new Blob([bytes], { type: 'application/pdf' })
  const url     = URL.createObjectURL(blob)
  const a       = document.createElement('a')
  a.href        = url
  a.download    = name || 'reporte-iot.pdf'
  a.click()
  URL.revokeObjectURL(url)
}

function downloadAgain() {
  downloadPdf(lastBase64, fileName.value)
}
</script>

<style scoped>
.report          { max-width: 680px; margin: 0 auto; padding: 24px; }
.report h1       { font-size: 22px; font-weight: 700; margin-bottom: 8px; }
.report > p      { color: #6b7280; margin-bottom: 28px; }
.report-form     { background: white; border: 1px solid #e5e7eb;
                   border-radius: 12px; padding: 28px; display: flex;
                   flex-direction: column; gap: 18px; }
.form-group      { display: flex; flex-direction: column; gap: 6px; }
.form-group label { font-size: 13px; font-weight: 500; color: #374151; }
.form-group select,
.form-group input { padding: 10px 14px; border: 1px solid #d1d5db;
                    border-radius: 8px; font-size: 14px; }
.generate-btn    { padding: 12px; background: #111827; color: white;
                   border: none; border-radius: 8px; font-size: 15px;
                   font-weight: 500; cursor: pointer; }
.generate-btn:disabled { opacity: 0.5; cursor: not-allowed; }
.success-box     { margin-top: 20px; background: #f0fdf4; border: 1px solid #bbf7d0;
                   border-radius: 10px; padding: 18px; color: #15803d; }
.download-btn    { display: block; margin-top: 10px; padding: 8px 16px;
                   background: #15803d; color: white; border: none;
                   border-radius: 8px; cursor: pointer; font-size: 13px; }
</style>
```

### `components/NavBar.vue`

```vue
<template>
  <nav class="navbar">
    <router-link to="/" class="brand">
      🌍 IoT Monitor Lima
    </router-link>
    <div class="nav-links">
      <router-link to="/">           Sensores    </router-link>
      <router-link to="/dashboard">  Dashboard   </router-link>
      <router-link to="/predictions">Predicciones</router-link>
      <router-link to="/report">     Reportes    </router-link>
    </div>
  </nav>
</template>

<style scoped>
.navbar          { display: flex; justify-content: space-between; align-items: center;
                   padding: 14px 24px; background: #111827; color: white;
                   position: sticky; top: 0; z-index: 100; }
.brand           { font-weight: 700; font-size: 16px; color: white;
                   text-decoration: none; }
.nav-links       { display: flex; gap: 8px; }
.nav-links a     { color: #9ca3af; text-decoration: none; font-size: 14px;
                   padding: 6px 14px; border-radius: 6px; transition: all 0.2s; }
.nav-links a:hover,
.nav-links a.router-link-active { color: white; background: #374151; }
@media (max-width: 600px) {
  .navbar        { flex-direction: column; gap: 12px; }
  .nav-links     { gap: 4px; }
  .nav-links a   { font-size: 12px; padding: 6px 10px; }
}
</style>
```

### `App.vue` final

```vue
<template>
  <NavBar />
  <main class="main-content">
    <router-view />
  </main>
</template>

<script setup>
import NavBar from './components/NavBar.vue'
</script>

<style>
* { box-sizing: border-box; margin: 0; padding: 0; }
body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
       background: #f9fafb; color: #111827; }
.main-content { min-height: calc(100vh - 56px); }
</style>
```

---

## ✅ Criterios de aceptación del Sprint 3

| Criterio | Cómo verificar |
|---|---|
| `PredictionsView` muestra 5 tarjetas con datos reales | Abrir `/predictions` → 5 tarjetas con valores de Lima |
| `RiskGauge` cambia color según el nivel de riesgo | Gauge verde=LOW, amarillo=MED, rojo=CRITICAL |
| `ReportView` descarga PDF automáticamente | Hacer clic en "Generar" → PDF se descarga |
| PDF decodificado contiene tabla de anomalías | Abrir PDF descargado → ver tabla |
| NavBar navega correctamente entre las 4 vistas | Clic en cada link → vista correcta |
| La app es responsive en móvil | Reducir ventana a 375px → layout de 1 columna |
| Demo completa funciona sin errores | Seguir el script de demo sin interrupciones |

---

## 🎬 Script de demo frontend para la exposición

```
Paso 1 → Abrir http://localhost:5173
         Mostrar NavBar y los 4 DeviceCards con sensores de Lima
         "Cada tarjeta consume el SOAP con getDeviceStatus()"

Paso 2 → Ir a /dashboard
         Mostrar gráfica actualizándose en tiempo real
         "Polling cada 5 segundos al servicio SOAP — sin REST, todo XML"
         Mostrar el mapa con los sensores en Lima
         Mostrar alertas activas filtradas por severidad

Paso 3 → Ir a /predictions
         Hacer clic en "Actualizar"
         Mostrar el gauge de riesgo girando
         "5 modelos ML corriendo en Spring — Random Forest, LSTM, etc."
         Explicar cada tarjeta de predicción

Paso 4 → Ir a /report
         Seleccionar los últimos 30 días
         Clic en "Generar y descargar"
         Abrir el PDF descargado — mostrar tabla de anomalías
         "El PDF se genera en Java con iText y llega como Base64 en XML SOAP"

Paso 5 → Abrir DevTools → Network
         Mostrar la pestaña de red
         Hacer una llamada SOAP desde cualquier vista
         "Esto es un HTTP POST con Content-Type: text/xml — el estándar SOAP"
         Mostrar el envelope XML en el cuerpo de la petición
```

---

## 📁 Resumen de archivos creados en el Sprint 3

```
src/
├── composables/
│   └── usePredictions.js       ✅ nuevo
├── components/
│   ├── PredictionCard.vue      ✅ nuevo
│   ├── RiskGauge.vue           ✅ nuevo
│   └── NavBar.vue              ✅ nuevo
└── views/
    ├── PredictionsView.vue     ✅ nuevo
    └── ReportView.vue          ✅ nuevo
```

---

> **Anterior:** Frontend Sprint 2 — Dashboard, alertas y mapa  
> **Proyecto frontend completado ✅**  
> **Ver también:** Backend Sprint 3 — Predicciones ML, reportes PDF y WS-Security
