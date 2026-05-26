# 🖥️ Frontend — Sprint 1: Setup Vue.js, SoapService y Comunicación SOAP
**Duración:** 3 semanas | Mes 1 (paralelo a Backend Sprint 1)  
**Prerequisito:** Node.js instalado. El backend NO necesita estar listo — se trabaja con mock data.  
**Objetivo:** Inicializar el proyecto Vue.js 3 con Vite, construir el servicio central `SoapService.js` que envía XML y parsea respuestas, y tener las vistas base funcionando con datos mock mientras el backend termina.

---

## 📦 Entregables del Sprint

- [ ] Proyecto Vue.js 3 + Vite inicializado y corriendo
- [ ] Estructura de carpetas definida
- [ ] `SoapService.js` — envía XML al SOAP y parsea respuesta
- [ ] `useSoap.js` — composable reutilizable
- [ ] Vista `HomeView.vue` — página de inicio
- [ ] Componente `DeviceCard.vue` — muestra estado de un sensor
- [ ] `sendReading()` integrado con el SOAP real
- [ ] `getDeviceStatus()` integrado con el SOAP real
- [ ] Mock data para desarrollar sin backend
- [ ] Manejo de errores y estados de carga

---

## 🖥️ Cómo inicializar el proyecto — paso a paso

### Paso 1 — Requisitos previos

Verifica que tienes Node.js instalado. Abre una terminal y ejecuta:

```bash
node --version   # debe ser >= 18.0.0
npm --version    # debe ser >= 9.0.0
```

Si no tienes Node.js: descárgalo desde [nodejs.org](https://nodejs.org) — versión LTS.

---

### Paso 2 — Crear el proyecto con Vite

```bash
npm create vite@latest iot-monitor-frontend -- --template vue
```

Vite te pregunta algunas opciones — selecciona así:

```
✔ Project name:   iot-monitor-frontend
✔ Select a framework: › Vue
✔ Select a variant: › JavaScript   (no TypeScript por simplicidad)
```

---

### Paso 3 — Entrar al proyecto e instalar dependencias base

```bash
cd iot-monitor-frontend
npm install
```

---

### Paso 4 — Instalar librerías del proyecto

```bash
# Peticiones HTTP (para enviar XML al SOAP)
npm install axios

# Router de Vue
npm install vue-router@4

# Gráficas (se usa en Sprint 2)
npm install chart.js vue-chartjs

# Mapa de Lima (se usa en Sprint 2)
npm install leaflet

# Íconos
npm install @heroicons/vue

# Notificaciones toast
npm install vue-toastification@next
```

---

### Paso 5 — Correr el proyecto

```bash
npm run dev
```

Abre el navegador en `http://localhost:5173` — verás la página de bienvenida de Vite + Vue.

---

### Paso 6 — Limpiar el proyecto base

Borra el contenido de ejemplo que trae Vite:

```bash
# Borrar archivos que no necesitas
rm src/components/HelloWorld.vue
rm src/assets/vue.svg
```

Luego vacía `src/App.vue` — reemplaza todo el contenido con esto:

```vue
<template>
  <router-view />
</template>

<script setup>
</script>
```

---

## 🗂️ Estructura de carpetas final

```
iot-monitor-frontend/
├── public/
│   └── favicon.ico
├── src/
│   ├── assets/
│   │   └── main.css              ← estilos globales
│   ├── components/
│   │   ├── DeviceCard.vue        ← tarjeta de sensor
│   │   ├── AlertBadge.vue        ← badge de severidad
│   │   ├── LoadingSpinner.vue    ← spinner de carga
│   │   └── ErrorMessage.vue      ← mensaje de error
│   ├── composables/
│   │   └── useSoap.js            ← lógica SOAP reutilizable
│   ├── mock/
│   │   └── mockData.js           ← datos mock mientras backend no está listo
│   ├── router/
│   │   └── index.js              ← rutas de la app
│   ├── services/
│   │   └── SoapService.js        ← toda la comunicación con el SOAP
│   ├── views/
│   │   ├── HomeView.vue          ← página de inicio
│   │   ├── DashboardView.vue     ← dashboard (Sprint 2)
│   │   ├── PredictionsView.vue   ← predicciones ML (Sprint 3)
│   │   └── ReportView.vue        ← generación de reportes (Sprint 3)
│   ├── App.vue
│   └── main.js
├── .env                          ← variables de entorno
├── index.html
├── package.json
└── vite.config.js
```

---

## 🗂️ Semana 1 — Setup y configuración base

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 1.1 | Inicializar proyecto con Vite (pasos arriba) | 🔴 Alta |
| 1.2 | Instalar todas las librerías | 🔴 Alta |
| 1.3 | Crear estructura de carpetas | 🔴 Alta |
| 1.4 | Configurar Vue Router | 🔴 Alta |
| 1.5 | Crear archivo `.env` con URL del backend | 🔴 Alta |
| 1.6 | Configurar proxy en `vite.config.js` para evitar CORS en dev | 🔴 Alta |
| 1.7 | Crear `mockData.js` para desarrollo sin backend | 🟡 Media |

### `.env`

```env
VITE_SOAP_URL=http://localhost:8080/ws
VITE_SOAP_NAMESPACE=http://iotmonitor.com/soap
VITE_APP_TITLE=IoT Anomaly Monitor — Lima
```

### `vite.config.js` — proxy para evitar CORS en desarrollo

```js
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/ws': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path
      }
    }
  }
})
```

### `router/index.js`

```js
import { createRouter, createWebHistory } from 'vue-router'
import HomeView        from '../views/HomeView.vue'
import DashboardView   from '../views/DashboardView.vue'
import PredictionsView from '../views/PredictionsView.vue'
import ReportView      from '../views/ReportView.vue'

const routes = [
  { path: '/',             component: HomeView,        name: 'home' },
  { path: '/dashboard',    component: DashboardView,   name: 'dashboard' },
  { path: '/predictions',  component: PredictionsView, name: 'predictions' },
  { path: '/report',       component: ReportView,      name: 'report' }
]

export default createRouter({
  history: createWebHistory(),
  routes
})
```

### `main.js`

```js
import { createApp }          from 'vue'
import App                    from './App.vue'
import router                 from './router'
import Toast                  from 'vue-toastification'
import 'vue-toastification/dist/index.css'
import './assets/main.css'

createApp(App)
  .use(router)
  .use(Toast, { position: 'top-right', timeout: 4000 })
  .mount('#app')
```

### `mock/mockData.js`

```js
// Datos mock para desarrollar sin necesitar el backend corriendo
export const mockDeviceStatus = {
  deviceId:    'SENSOR-MIRAFLORES-01',
  lastValue:   21.5,
  unit:        '°C',
  sensorType:  'TEMPERATURE',
  trend:       'STABLE',
  lastUpdated: new Date().toISOString(),
  status:      'ONLINE'
}

export const mockSendReadingResponse = {
  readingId: '1001',
  status:    'OK',
  isAnomaly: false,
  message:   'Lectura registrada correctamente.'
}

export const mockAlerts = [
  {
    alertId:      '1',
    deviceId:     'SENSOR-CALLAO-01',
    severity:     'HIGH',
    anomalyScore: 0.89,
    message:      'Anomalía HIGH detectada — Valor: 185.3 °C',
    timestamp:    new Date().toISOString(),
    resolved:     false
  },
  {
    alertId:      '2',
    deviceId:     'SENSOR-SURCO-01',
    severity:     'LOW',
    anomalyScore: 0.72,
    message:      'Anomalía LOW detectada — AQI: 145',
    timestamp:    new Date().toISOString(),
    resolved:     false
  }
]

export const mockPredictions = {
  riskLevel:             'HIGH',
  riskScore:             0.82,
  pollutionPeakHour:     '14:00',
  pollutionPeakValue:    87.3,
  anomalyProbability:    0.73,
  earthquakeProbability: 0.12,
  forecastTemperature:   18.5,
  forecastCondition:     'CLOUDY',
  forecastHumidity:      82.0,
  generatedAt:           new Date().toISOString()
}
```

---

## 🗂️ Semana 2 — SoapService.js y composable

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 2.1 | Crear `SoapService.js` completo | 🔴 Alta |
| 2.2 | Crear `useSoap.js` composable | 🔴 Alta |
| 2.3 | Probar `sendReading()` desde la consola del navegador | 🔴 Alta |
| 2.4 | Probar `getDeviceStatus()` desde la consola | 🔴 Alta |
| 2.5 | Manejar errores de red y respuestas SOAP fault | 🔴 Alta |

### `services/SoapService.js` — el corazón de la comunicación

```js
import axios from 'axios'

const SOAP_URL = import.meta.env.VITE_SOAP_URL || '/ws'
const NS       = import.meta.env.VITE_SOAP_NAMESPACE || 'http://iotmonitor.com/soap'

/**
 * Construye el envelope SOAP genérico.
 * body: string XML con el contenido del Body.
 */
function buildEnvelope(body) {
  return `<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope
  xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
  xmlns:iot="${NS}">
  <soapenv:Header/>
  <soapenv:Body>
    ${body}
  </soapenv:Body>
</soapenv:Envelope>`
}

/**
 * Envía el envelope al servicio SOAP y retorna el XML parseado.
 */
async function soapRequest(envelope) {
  const response = await axios.post(SOAP_URL, envelope, {
    headers: {
      'Content-Type': 'text/xml;charset=UTF-8',
      'SOAPAction': ''
    }
  })

  const parser  = new DOMParser()
  const xmlDoc  = parser.parseFromString(response.data, 'text/xml')

  // Verificar si hay SOAP Fault
  const fault = xmlDoc.querySelector('Fault')
  if (fault) {
    const msg = xmlDoc.querySelector('faultstring')?.textContent || 'Error SOAP desconocido'
    throw new Error(`SOAP Fault: ${msg}`)
  }

  return xmlDoc
}

/**
 * Helper: extrae el texto de un tag en el XML de respuesta.
 */
function getText(xml, tag) {
  return xml.querySelector(tag)?.textContent || ''
}

function getBool(xml, tag) {
  return getText(xml, tag) === 'true'
}

function getNumber(xml, tag) {
  return parseFloat(getText(xml, tag)) || 0
}

// ─── Operaciones SOAP ────────────────────────────────────────────────────────

export const SoapService = {

  /**
   * sendReading — registra una lectura de sensor
   */
  async sendReading({ deviceId, sensorType, value, unit, city, latitude, longitude }) {
    const envelope = buildEnvelope(`
      <iot:sendReadingRequest>
        <iot:deviceId>${deviceId}</iot:deviceId>
        <iot:sensorType>${sensorType}</iot:sensorType>
        <iot:value>${value}</iot:value>
        <iot:unit>${unit}</iot:unit>
        <iot:city>${city}</iot:city>
        <iot:latitude>${latitude}</iot:latitude>
        <iot:longitude>${longitude}</iot:longitude>
      </iot:sendReadingRequest>`)

    const xml = await soapRequest(envelope)
    return {
      readingId: getText(xml, 'readingId'),
      status:    getText(xml, 'status'),
      isAnomaly: getBool(xml, 'isAnomaly'),
      message:   getText(xml, 'message')
    }
  },

  /**
   * getDeviceStatus — consulta el estado actual de un sensor
   */
  async getDeviceStatus(deviceId) {
    const envelope = buildEnvelope(`
      <iot:getDeviceStatusRequest>
        <iot:deviceId>${deviceId}</iot:deviceId>
      </iot:getDeviceStatusRequest>`)

    const xml = await soapRequest(envelope)
    return {
      deviceId:    getText(xml, 'deviceId'),
      lastValue:   getNumber(xml, 'lastValue'),
      unit:        getText(xml, 'unit'),
      sensorType:  getText(xml, 'sensorType'),
      trend:       getText(xml, 'trend'),
      lastUpdated: getText(xml, 'lastUpdated'),
      status:      getText(xml, 'status')
    }
  },

  /**
   * detectAnomaly — detecta si las últimas N lecturas son anómalas
   */
  async detectAnomaly(deviceId, lastN = 20) {
    const envelope = buildEnvelope(`
      <iot:detectAnomalyRequest>
        <iot:deviceId>${deviceId}</iot:deviceId>
        <iot:lastN>${lastN}</iot:lastN>
      </iot:detectAnomalyRequest>`)

    const xml = await soapRequest(envelope)
    return {
      isAnomaly:    getBool(xml, 'isAnomaly'),
      anomalyScore: getNumber(xml, 'anomalyScore'),
      severity:     getText(xml, 'severity'),
      message:      getText(xml, 'message')
    }
  },

  /**
   * getAlerts — obtiene alertas por ciudad y rango de fechas
   */
  async getAlerts({ city, fromDate, toDate, severity = '' }) {
    const envelope = buildEnvelope(`
      <iot:getAlertsRequest>
        <iot:city>${city}</iot:city>
        <iot:fromDate>${fromDate}</iot:fromDate>
        <iot:toDate>${toDate}</iot:toDate>
        <iot:severity>${severity}</iot:severity>
      </iot:getAlertsRequest>`)

    const xml    = await soapRequest(envelope)
    const nodes  = xml.querySelectorAll('alerts')

    return Array.from(nodes).map(node => ({
      alertId:      node.querySelector('alertId')?.textContent      || '',
      deviceId:     node.querySelector('deviceId')?.textContent     || '',
      severity:     node.querySelector('severity')?.textContent     || '',
      anomalyScore: parseFloat(node.querySelector('anomalyScore')?.textContent) || 0,
      message:      node.querySelector('message')?.textContent      || '',
      timestamp:    node.querySelector('timestamp')?.textContent    || '',
      resolved:     node.querySelector('resolved')?.textContent === 'true'
    }))
  },

  /**
   * getPredictions — obtiene las 5 predicciones ML
   */
  async getPredictions({ city, latitude, longitude, horizonHours = 6 }) {
    const envelope = buildEnvelope(`
      <iot:getPredictionsRequest>
        <iot:city>${city}</iot:city>
        <iot:latitude>${latitude}</iot:latitude>
        <iot:longitude>${longitude}</iot:longitude>
        <iot:horizonHours>${horizonHours}</iot:horizonHours>
      </iot:getPredictionsRequest>`)

    const xml = await soapRequest(envelope)
    return {
      riskLevel:             getText(xml, 'riskLevel'),
      riskScore:             getNumber(xml, 'riskScore'),
      pollutionPeakHour:     getText(xml, 'pollutionPeakHour'),
      pollutionPeakValue:    getNumber(xml, 'pollutionPeakValue'),
      anomalyProbability:    getNumber(xml, 'anomalyProbability'),
      earthquakeProbability: getNumber(xml, 'earthquakeProbability'),
      forecastTemperature:   getNumber(xml, 'forecastTemperature'),
      forecastCondition:     getText(xml, 'forecastCondition'),
      forecastHumidity:      getNumber(xml, 'forecastHumidity'),
      generatedAt:           getText(xml, 'generatedAt')
    }
  },

  /**
   * compareDevices — compara dos sensores estadísticamente
   */
  async compareDevices(deviceId1, deviceId2) {
    const envelope = buildEnvelope(`
      <iot:compareDevicesRequest>
        <iot:deviceId1>${deviceId1}</iot:deviceId1>
        <iot:deviceId2>${deviceId2}</iot:deviceId2>
      </iot:compareDevicesRequest>`)

    const xml = await soapRequest(envelope)
    return {
      device1Mean:      getNumber(xml, 'device1Mean'),
      device2Mean:      getNumber(xml, 'device2Mean'),
      device1StdDev:    getNumber(xml, 'device1StdDev'),
      device2StdDev:    getNumber(xml, 'device2StdDev'),
      correlation:      getNumber(xml, 'correlation'),
      moreStableDevice: getText(xml, 'moreStableDevice'),
      recommendation:   getText(xml, 'recommendation')
    }
  },

  /**
   * generateReport — genera reporte PDF y retorna Base64
   */
  async generateReport({ city, fromDate, toDate }) {
    const envelope = buildEnvelope(`
      <iot:generateReportRequest>
        <iot:city>${city}</iot:city>
        <iot:fromDate>${fromDate}</iot:fromDate>
        <iot:toDate>${toDate}</iot:toDate>
      </iot:generateReportRequest>`)

    const xml = await soapRequest(envelope)
    return {
      pdfBase64:   getText(xml, 'pdfBase64'),
      fileName:    getText(xml, 'fileName'),
      generatedAt: getText(xml, 'generatedAt')
    }
  }
}
```

### `composables/useSoap.js`

```js
import { ref } from 'vue'
import { SoapService } from '../services/SoapService'
import { useToast }    from 'vue-toastification'

/**
 * Composable reutilizable para cualquier operación SOAP.
 * Maneja loading, error y data automáticamente.
 *
 * Uso:
 *   const { data, loading, error, execute } = useSoap()
 *   await execute(() => SoapService.getDeviceStatus('SENSOR-01'))
 */
export function useSoap() {
  const data    = ref(null)
  const loading = ref(false)
  const error   = ref(null)
  const toast   = useToast()

  async function execute(soapFn) {
    loading.value = true
    error.value   = null
    try {
      data.value = await soapFn()
    } catch (err) {
      error.value = err.message || 'Error al conectar con el servicio SOAP'
      toast.error(error.value)
      console.error('[SOAP Error]', err)
    } finally {
      loading.value = false
    }
  }

  return { data, loading, error, execute }
}
```

---

## 🗂️ Semana 3 — Vistas base y DeviceCard

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 3.1 | Crear `HomeView.vue` — página de inicio | 🔴 Alta |
| 3.2 | Crear `DeviceCard.vue` — tarjeta de sensor | 🔴 Alta |
| 3.3 | Crear `AlertBadge.vue` — badge por severidad | 🔴 Alta |
| 3.4 | Crear `LoadingSpinner.vue` | 🟡 Media |
| 3.5 | Crear `ErrorMessage.vue` | 🟡 Media |
| 3.6 | Probar `getDeviceStatus()` con el backend real | 🔴 Alta |

### `components/DeviceCard.vue`

```vue
<template>
  <div class="device-card" :class="statusClass">
    <div class="card-header">
      <span class="device-id">{{ device.deviceId }}</span>
      <AlertBadge :severity="device.status" />
    </div>

    <div class="card-value">
      <span class="value">{{ device.lastValue?.toFixed(1) }}</span>
      <span class="unit">{{ device.unit }}</span>
    </div>

    <div class="card-meta">
      <span>{{ device.sensorType }}</span>
      <span class="trend" :class="trendClass">{{ trendIcon }} {{ device.trend }}</span>
    </div>

    <div class="card-footer">
      Actualizado: {{ formattedTime }}
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import AlertBadge   from './AlertBadge.vue'

const props = defineProps({
  device: { type: Object, required: true }
})

const statusClass = computed(() => ({
  'status-online':  props.device.status === 'ONLINE',
  'status-warning': props.device.status === 'WARNING',
  'status-offline': props.device.status === 'OFFLINE'
}))

const trendClass = computed(() => ({
  'trend-up':     props.device.trend === 'RISING',
  'trend-down':   props.device.trend === 'FALLING',
  'trend-stable': props.device.trend === 'STABLE'
}))

const trendIcon = computed(() => ({
  RISING:  '↑',
  FALLING: '↓',
  STABLE:  '→'
}[props.device.trend] || '—'))

const formattedTime = computed(() => {
  if (!props.device.lastUpdated) return '—'
  return new Date(props.device.lastUpdated).toLocaleTimeString('es-PE')
})
</script>

<style scoped>
.device-card {
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px;
  transition: box-shadow 0.2s;
}
.device-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.08); }
.status-online  { border-left: 4px solid #22c55e; }
.status-warning { border-left: 4px solid #f59e0b; }
.status-offline { border-left: 4px solid #ef4444; }
.card-header { display: flex; justify-content: space-between; margin-bottom: 12px; }
.device-id   { font-weight: 600; font-size: 13px; color: #374151; }
.card-value  { display: flex; align-items: baseline; gap: 6px; margin-bottom: 8px; }
.value       { font-size: 36px; font-weight: 700; color: #111827; }
.unit        { font-size: 14px; color: #6b7280; }
.card-meta   { display: flex; justify-content: space-between; font-size: 12px; color: #6b7280; }
.trend-up    { color: #ef4444; }
.trend-down  { color: #3b82f6; }
.trend-stable{ color: #22c55e; }
.card-footer { font-size: 11px; color: #9ca3af; margin-top: 10px; }
</style>
```

### `components/AlertBadge.vue`

```vue
<template>
  <span class="badge" :class="badgeClass">{{ label }}</span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  severity: { type: String, default: 'NORMAL' }
})

const config = {
  CRITICAL: { class: 'badge-critical', label: 'CRITICAL' },
  HIGH:     { class: 'badge-high',     label: 'HIGH' },
  LOW:      { class: 'badge-low',      label: 'LOW' },
  NORMAL:   { class: 'badge-normal',   label: 'NORMAL' },
  ONLINE:   { class: 'badge-normal',   label: 'ONLINE' },
  OFFLINE:  { class: 'badge-critical', label: 'OFFLINE' }
}

const badgeClass = computed(() => config[props.severity]?.class || 'badge-normal')
const label      = computed(() => config[props.severity]?.label || props.severity)
</script>

<style scoped>
.badge          { font-size: 10px; font-weight: 600; padding: 2px 8px; border-radius: 20px; }
.badge-critical { background: #fef2f2; color: #dc2626; }
.badge-high     { background: #fff7ed; color: #d97706; }
.badge-low      { background: #fefce8; color: #ca8a04; }
.badge-normal   { background: #f0fdf4; color: #16a34a; }
</style>
```

### `views/HomeView.vue`

```vue
<template>
  <div class="home">
    <header class="header">
      <h1>🌍 IoT Anomaly Monitor</h1>
      <p>Sistema de monitoreo ambiental con detección de anomalías ML — Lima, Perú</p>
    </header>

    <nav class="nav">
      <router-link to="/dashboard">   📊 Dashboard    </router-link>
      <router-link to="/predictions"> 🔮 Predicciones </router-link>
      <router-link to="/report">      📄 Reportes     </router-link>
    </nav>

    <section class="devices">
      <h2>Estado de sensores</h2>

      <LoadingSpinner v-if="loading" />
      <ErrorMessage  v-else-if="error" :message="error" />

      <div v-else class="device-grid">
        <DeviceCard
          v-for="sensor in sensors"
          :key="sensor.deviceId"
          :device="sensor"
        />
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted }  from 'vue'
import { SoapService }     from '../services/SoapService'
import { mockDeviceStatus } from '../mock/mockData'
import DeviceCard           from '../components/DeviceCard.vue'
import LoadingSpinner       from '../components/LoadingSpinner.vue'
import ErrorMessage         from '../components/ErrorMessage.vue'

const sensors = ref([])
const loading = ref(false)
const error   = ref(null)

const SENSOR_IDS = [
  'SENSOR-MIRAFLORES-01',
  'SENSOR-SURCO-01',
  'SENSOR-CALLAO-01',
  'SENSOR-BARRANCO-01'
]

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

onMounted(async () => {
  loading.value = true
  try {
    if (USE_MOCK) {
      // Usar mock data si el backend no está listo
      sensors.value = SENSOR_IDS.map(id => ({ ...mockDeviceStatus, deviceId: id }))
    } else {
      // Consultar SOAP real
      const results = await Promise.all(
        SENSOR_IDS.map(id => SoapService.getDeviceStatus(id))
      )
      sensors.value = results
    }
  } catch (err) {
    error.value = 'Error conectando al servicio SOAP: ' + err.message
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.home        { max-width: 1200px; margin: 0 auto; padding: 24px; }
.header      { text-align: center; margin-bottom: 32px; }
.header h1   { font-size: 28px; font-weight: 700; color: #111827; }
.header p    { color: #6b7280; margin-top: 8px; }
.nav         { display: flex; gap: 16px; justify-content: center; margin-bottom: 32px; }
.nav a       { padding: 10px 20px; background: #f3f4f6; border-radius: 8px;
               text-decoration: none; color: #374151; font-weight: 500; }
.nav a:hover { background: #e5e7eb; }
.devices h2  { font-size: 18px; font-weight: 600; margin-bottom: 16px; }
.device-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
               gap: 16px; }
</style>
```

---

## ✅ Criterios de aceptación del Sprint 1

| Criterio | Cómo verificar |
|---|---|
| Proyecto corre en `http://localhost:5173` | `npm run dev` sin errores |
| Mock data muestra 4 DeviceCards en HomeView | Activar `VITE_USE_MOCK=true` en `.env` |
| `SoapService.sendReading()` funciona | Llamar desde consola → respuesta XML parseada |
| `SoapService.getDeviceStatus()` funciona | Llamar desde consola → objeto JS con datos |
| Errores SOAP muestran toast de error | Apagar el backend → aparece notificación roja |
| Router navega entre vistas sin error | Navegar a `/dashboard`, `/predictions`, `/report` |

---

> **Siguiente:** Frontend Sprint 2 — Dashboard en tiempo real y mapa de Lima
