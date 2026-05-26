# 🖥️ Frontend — Sprint 2: Dashboard, Alertas y Mapa de Lima
**Duración:** 3 semanas | Mes 2 (paralelo a Backend Sprint 2)  
**Prerequisito:** Sprint 1 completado — SoapService.js funcionando  
**Objetivo:** Construir el dashboard principal con gráficas en tiempo real, la lista de alertas activas con filtros, `compareDevices()` visual y el mapa de Lima con los sensores ubicados geográficamente.

---

## 📦 Entregables del Sprint

- [ ] `DashboardView.vue` con gráfica de lecturas en tiempo real
- [ ] Polling automático cada 5 segundos
- [ ] `AlertList.vue` con filtros por severidad
- [ ] `AlertItem.vue` con colores por severidad
- [ ] `CompareDevices.vue` — comparativa visual de dos sensores
- [ ] `SensorMap.vue` — mapa de Lima con ubicación de sensores
- [ ] `usePolling.js` — composable para polling reutilizable
- [ ] Integración de `getAlerts()` con el SOAP real
- [ ] Integración de `compareDevices()` con el SOAP real
- [ ] Indicador de conexión con el SOAP (verde/rojo)

---

## 🗂️ Semana 4 — Dashboard y gráfica en tiempo real

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 4.1 | Crear `usePolling.js` composable | 🔴 Alta |
| 4.2 | Crear `RealtimeChart.vue` con Chart.js | 🔴 Alta |
| 4.3 | Crear `DashboardView.vue` completo | 🔴 Alta |
| 4.4 | Crear `KpiCard.vue` — métrica individual | 🔴 Alta |
| 4.5 | Crear `ConnectionStatus.vue` — indicador SOAP | 🟡 Media |
| 4.6 | Integrar polling de lecturas cada 5 segundos | 🔴 Alta |

### `composables/usePolling.js`

```js
import { ref, onMounted, onUnmounted } from 'vue'

/**
 * Composable para ejecutar una función cada N milisegundos.
 * Se detiene automáticamente cuando el componente se desmonta.
 *
 * Uso:
 *   usePolling(() => fetchData(), 5000)
 */
export function usePolling(fn, intervalMs = 5000) {
  const isPolling = ref(false)
  let   timer     = null

  function start() {
    if (isPolling.value) return
    isPolling.value = true
    fn() // ejecutar inmediatamente
    timer = setInterval(fn, intervalMs)
  }

  function stop() {
    isPolling.value = false
    if (timer) clearInterval(timer)
  }

  onMounted(start)
  onUnmounted(stop)

  return { isPolling, start, stop }
}
```

### `components/RealtimeChart.vue`

```vue
<template>
  <div class="chart-container">
    <div class="chart-header">
      <h3>{{ title }}</h3>
      <span class="chart-unit">{{ unit }}</span>
    </div>
    <canvas ref="chartRef"></canvas>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { Chart, registerables }               from 'chart.js'

Chart.register(...registerables)

const props = defineProps({
  title:       { type: String, default: 'Lecturas en tiempo real' },
  unit:        { type: String, default: '' },
  readings:    { type: Array,  default: () => [] },
  maxPoints:   { type: Number, default: 30 },
  lineColor:   { type: String, default: '#3b82f6' }
})

const chartRef = ref(null)
let   chart    = null

onMounted(() => {
  chart = new Chart(chartRef.value, {
    type: 'line',
    data: {
      labels:   [],
      datasets: [{
        label:           props.title,
        data:            [],
        borderColor:     props.lineColor,
        backgroundColor: props.lineColor + '20',
        borderWidth:     2,
        fill:            true,
        tension:         0.4,
        pointRadius:     3
      }]
    },
    options: {
      responsive:          true,
      animation:           { duration: 300 },
      plugins: { legend: { display: false } },
      scales: {
        x: { ticks: { maxTicksLimit: 8, font: { size: 11 } } },
        y: { ticks: { font: { size: 11 } } }
      }
    }
  })
})

onUnmounted(() => {
  if (chart) chart.destroy()
})

// Actualiza la gráfica cuando llegan nuevas lecturas
watch(() => props.readings, (newReadings) => {
  if (!chart || !newReadings.length) return

  const labels = newReadings.map(r =>
    new Date(r.timestamp).toLocaleTimeString('es-PE', { hour: '2-digit', minute: '2-digit' })
  )
  const values = newReadings.map(r => r.value)

  // Mantener solo los últimos N puntos
  const sliced = labels.slice(-props.maxPoints)
  const data   = values.slice(-props.maxPoints)

  chart.data.labels              = sliced
  chart.data.datasets[0].data   = data
  chart.update('none') // sin animación para fluidez
}, { deep: true })
</script>

<style scoped>
.chart-container { background: white; border-radius: 12px; padding: 20px;
                   border: 1px solid #e5e7eb; }
.chart-header    { display: flex; justify-content: space-between;
                   align-items: center; margin-bottom: 16px; }
.chart-header h3 { font-size: 15px; font-weight: 600; color: #374151; margin: 0; }
.chart-unit      { font-size: 12px; color: #9ca3af; }
</style>
```

### `components/KpiCard.vue`

```vue
<template>
  <div class="kpi-card" :class="colorClass">
    <div class="kpi-icon">{{ icon }}</div>
    <div class="kpi-value">{{ value }}</div>
    <div class="kpi-label">{{ label }}</div>
    <div class="kpi-sub" v-if="sub">{{ sub }}</div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label:  { type: String, required: true },
  value:  { type: [String, Number], required: true },
  icon:   { type: String, default: '📊' },
  sub:    { type: String, default: '' },
  color:  { type: String, default: 'blue' }   // blue | green | red | amber
})

const colorClass = computed(() => `kpi-${props.color}`)
</script>

<style scoped>
.kpi-card       { border-radius: 12px; padding: 20px; color: white; }
.kpi-icon       { font-size: 24px; margin-bottom: 8px; }
.kpi-value      { font-size: 32px; font-weight: 700; line-height: 1; }
.kpi-label      { font-size: 12px; opacity: 0.85; margin-top: 6px; }
.kpi-sub        { font-size: 11px; opacity: 0.7; margin-top: 4px; }
.kpi-blue       { background: linear-gradient(135deg, #3b82f6, #1d4ed8); }
.kpi-green      { background: linear-gradient(135deg, #22c55e, #15803d); }
.kpi-red        { background: linear-gradient(135deg, #ef4444, #b91c1c); }
.kpi-amber      { background: linear-gradient(135deg, #f59e0b, #b45309); }
</style>
```

### `views/DashboardView.vue`

```vue
<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <h1>📊 Dashboard en tiempo real</h1>
      <ConnectionStatus :connected="isConnected" />
    </div>

    <!-- KPIs -->
    <div class="kpi-grid">
      <KpiCard label="Sensores activos"  :value="activeCount"    icon="📡" color="blue" />
      <KpiCard label="Alertas activas"   :value="alertCount"     icon="🚨" color="red"
               :sub="criticalCount + ' críticas'" />
      <KpiCard label="Temperatura Lima"  :value="currentTemp+'°C'" icon="🌡️" color="green" />
      <KpiCard label="AQI actual"        :value="currentAqi"     icon="💨" color="amber" />
    </div>

    <!-- Selector de sensor -->
    <div class="sensor-selector">
      <label>Sensor:</label>
      <select v-model="selectedSensor">
        <option v-for="s in sensorIds" :key="s" :value="s">{{ s }}</option>
      </select>
    </div>

    <!-- Gráficas -->
    <div class="charts-grid">
      <RealtimeChart
        title="Temperatura"
        unit="°C"
        :readings="tempReadings"
        line-color="#ef4444"
      />
      <RealtimeChart
        title="Calidad de aire"
        unit="AQI"
        :readings="aqiReadings"
        line-color="#8b5cf6"
      />
    </div>

    <!-- Alertas recientes -->
    <AlertList :alerts="recentAlerts" @resolve="resolveAlert" />
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { SoapService }    from '../services/SoapService'
import { useSoap }        from '../composables/useSoap'
import { usePolling }     from '../composables/usePolling'
import { mockAlerts }     from '../mock/mockData'
import RealtimeChart      from '../components/RealtimeChart.vue'
import KpiCard            from '../components/KpiCard.vue'
import AlertList          from '../components/AlertList.vue'
import ConnectionStatus   from '../components/ConnectionStatus.vue'

const USE_MOCK     = import.meta.env.VITE_USE_MOCK === 'true'
const sensorIds    = ['SENSOR-MIRAFLORES-01','SENSOR-SURCO-01','SENSOR-CALLAO-01','SENSOR-BARRANCO-01']
const selectedSensor = ref(sensorIds[0])

const tempReadings   = ref([])
const aqiReadings    = ref([])
const recentAlerts   = ref(USE_MOCK ? mockAlerts : [])
const isConnected    = ref(false)
const activeCount    = ref(0)
const currentTemp    = ref(0)
const currentAqi     = ref(0)

// Alertas
const alertCount    = computed(() => recentAlerts.value.filter(a => !a.resolved).length)
const criticalCount = computed(() =>
  recentAlerts.value.filter(a => !a.resolved && a.severity === 'CRITICAL').length)

// Polling de lecturas cada 5 segundos
usePolling(async () => {
  try {
    const status = await SoapService.getDeviceStatus(selectedSensor.value)
    isConnected.value = true
    activeCount.value = sensorIds.length

    const now = new Date().toISOString()

    if (status.sensorType === 'TEMPERATURE') {
      tempReadings.value.push({ value: status.lastValue, timestamp: now })
      currentTemp.value = status.lastValue?.toFixed(1)
    } else if (status.sensorType === 'AIR_QUALITY') {
      aqiReadings.value.push({ value: status.lastValue, timestamp: now })
      currentAqi.value = status.lastValue?.toFixed(0)
    }

    // Mantener solo los últimos 30 puntos
    if (tempReadings.value.length > 30) tempReadings.value.shift()
    if (aqiReadings.value.length  > 30) aqiReadings.value.shift()

  } catch {
    isConnected.value = false
  }
}, 5000)

// Recargar alertas cada 30 segundos
usePolling(async () => {
  if (USE_MOCK) return
  try {
    const today = new Date().toISOString().split('T')[0]
    recentAlerts.value = await SoapService.getAlerts({
      city: 'Lima', fromDate: today, toDate: today
    })
  } catch (e) { console.error('Error cargando alertas:', e) }
}, 30000)

// Cambiar sensor reinicia las lecturas
watch(selectedSensor, () => {
  tempReadings.value = []
  aqiReadings.value  = []
})

function resolveAlert(alertId) {
  const a = recentAlerts.value.find(a => a.alertId === alertId)
  if (a) a.resolved = true
}
</script>

<style scoped>
.dashboard        { max-width: 1200px; margin: 0 auto; padding: 24px; }
.dashboard-header { display: flex; justify-content: space-between;
                    align-items: center; margin-bottom: 24px; }
.dashboard-header h1 { font-size: 22px; font-weight: 700; }
.kpi-grid         { display: grid; grid-template-columns: repeat(4, 1fr);
                    gap: 16px; margin-bottom: 24px; }
.sensor-selector  { display: flex; align-items: center; gap: 10px;
                    margin-bottom: 20px; font-size: 14px; }
.sensor-selector select { padding: 6px 12px; border-radius: 8px;
                           border: 1px solid #d1d5db; font-size: 13px; }
.charts-grid      { display: grid; grid-template-columns: 1fr 1fr;
                    gap: 16px; margin-bottom: 24px; }
@media (max-width: 768px) {
  .kpi-grid    { grid-template-columns: repeat(2,1fr); }
  .charts-grid { grid-template-columns: 1fr; }
}
</style>
```

---

## 🗂️ Semana 5 — Alertas y CompareDevices

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 5.1 | Crear `AlertList.vue` con filtros por severidad | 🔴 Alta |
| 5.2 | Crear `AlertItem.vue` con colores por severidad | 🔴 Alta |
| 5.3 | Crear `CompareDevicesView.vue` | 🔴 Alta |
| 5.4 | Crear `CompareChart.vue` — barras comparativas | 🟡 Media |
| 5.5 | Agregar ruta `/compare` al router | 🟡 Media |

### `components/AlertList.vue`

```vue
<template>
  <div class="alert-list">
    <div class="list-header">
      <h3>🚨 Alertas activas</h3>
      <div class="filters">
        <button
          v-for="f in filters"
          :key="f.value"
          :class="['filter-btn', { active: selectedFilter === f.value }]"
          @click="selectedFilter = f.value"
        >
          {{ f.label }} ({{ countBySeverity(f.value) }})
        </button>
      </div>
    </div>

    <div v-if="filteredAlerts.length === 0" class="empty">
      ✅ No hay alertas {{ selectedFilter !== 'ALL' ? 'de tipo ' + selectedFilter : '' }}
    </div>

    <AlertItem
      v-for="alert in filteredAlerts"
      :key="alert.alertId"
      :alert="alert"
      @resolve="$emit('resolve', alert.alertId)"
    />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import AlertItem         from './AlertItem.vue'

const props  = defineProps({ alerts: { type: Array, default: () => [] } })
defineEmits(['resolve'])

const selectedFilter = ref('ALL')
const filters = [
  { value: 'ALL',      label: 'Todas' },
  { value: 'CRITICAL', label: 'Critical' },
  { value: 'HIGH',     label: 'High' },
  { value: 'LOW',      label: 'Low' }
]

const filteredAlerts = computed(() =>
  props.alerts.filter(a =>
    !a.resolved &&
    (selectedFilter.value === 'ALL' || a.severity === selectedFilter.value)
  )
)

function countBySeverity(sev) {
  return props.alerts.filter(a =>
    !a.resolved && (sev === 'ALL' || a.severity === sev)
  ).length
}
</script>

<style scoped>
.alert-list   { background: white; border-radius: 12px; padding: 20px;
                border: 1px solid #e5e7eb; }
.list-header  { display: flex; justify-content: space-between;
                align-items: center; margin-bottom: 16px; }
.list-header h3 { font-size: 15px; font-weight: 600; margin: 0; }
.filters      { display: flex; gap: 6px; }
.filter-btn   { padding: 4px 12px; border-radius: 20px; border: 1px solid #e5e7eb;
                background: white; cursor: pointer; font-size: 12px; }
.filter-btn.active { background: #111827; color: white; border-color: #111827; }
.empty        { text-align: center; color: #6b7280; padding: 24px; font-size: 14px; }
</style>
```

### `components/AlertItem.vue`

```vue
<template>
  <div class="alert-item" :class="`alert-${alert.severity.toLowerCase()}`">
    <div class="alert-left">
      <span class="alert-icon">{{ icon }}</span>
      <div class="alert-info">
        <div class="alert-device">{{ alert.deviceId }}</div>
        <div class="alert-msg">{{ alert.message }}</div>
        <div class="alert-time">{{ formattedTime }}</div>
      </div>
    </div>
    <div class="alert-right">
      <AlertBadge :severity="alert.severity" />
      <div class="alert-score">Score: {{ alert.anomalyScore?.toFixed(3) }}</div>
      <button class="resolve-btn" @click="$emit('resolve')">Resolver</button>
    </div>
  </div>
</template>

<script setup>
import { computed }  from 'vue'
import AlertBadge    from './AlertBadge.vue'

const props = defineProps({ alert: { type: Object, required: true } })
defineEmits(['resolve'])

const icon = computed(() => ({
  CRITICAL: '🔴', HIGH: '🟠', LOW: '🟡', NORMAL: '🟢'
}[props.alert.severity] || '⚪'))

const formattedTime = computed(() =>
  new Date(props.alert.timestamp).toLocaleString('es-PE'))
</script>

<style scoped>
.alert-item          { display: flex; justify-content: space-between; align-items: center;
                       padding: 14px; border-radius: 8px; margin-bottom: 8px;
                       border-left: 4px solid; }
.alert-critical      { background: #fef2f2; border-color: #dc2626; }
.alert-high          { background: #fff7ed; border-color: #d97706; }
.alert-low           { background: #fefce8; border-color: #ca8a04; }
.alert-left          { display: flex; gap: 12px; align-items: flex-start; }
.alert-icon          { font-size: 20px; }
.alert-device        { font-weight: 600; font-size: 13px; }
.alert-msg           { font-size: 12px; color: #4b5563; margin-top: 2px; }
.alert-time          { font-size: 11px; color: #9ca3af; margin-top: 2px; }
.alert-right         { display: flex; flex-direction: column; align-items: flex-end; gap: 6px; }
.alert-score         { font-size: 11px; color: #6b7280; }
.resolve-btn         { padding: 4px 10px; font-size: 11px; border-radius: 6px;
                       border: 1px solid #d1d5db; background: white; cursor: pointer; }
.resolve-btn:hover   { background: #f3f4f6; }
</style>
```

---

## 🗂️ Semana 6 — Mapa de Lima y ConnectionStatus

### Tareas

| # | Tarea | Prioridad |
|---|---|---|
| 6.1 | Crear `SensorMap.vue` con Leaflet.js | 🔴 Alta |
| 6.2 | Crear `ConnectionStatus.vue` | 🟡 Media |
| 6.3 | Agregar `SensorMap` al `DashboardView` | 🔴 Alta |
| 6.4 | Prueba completa del dashboard con backend real | 🔴 Alta |

### `components/SensorMap.vue`

```vue
<template>
  <div class="map-container">
    <h3>🗺️ Ubicación de sensores — Lima</h3>
    <div ref="mapRef" class="map"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

const props = defineProps({
  sensors: { type: Array, default: () => [] }
})

const mapRef = ref(null)
let   map    = null
const markers = []

// Coordenadas de sensores en Lima
const SENSOR_LOCATIONS = {
  'SENSOR-MIRAFLORES-01': { lat: -12.1211, lng: -77.0282, label: 'Miraflores' },
  'SENSOR-SURCO-01':      { lat: -12.1411, lng: -76.9924, label: 'Surco' },
  'SENSOR-CALLAO-01':     { lat: -12.0565, lng: -77.1197, label: 'Callao' },
  'SENSOR-BARRANCO-01':   { lat: -12.1494, lng: -77.0219, label: 'Barranco' }
}

const SEVERITY_COLORS = {
  CRITICAL: '#dc2626',
  HIGH:     '#d97706',
  LOW:      '#ca8a04',
  NORMAL:   '#16a34a'
}

onMounted(() => {
  // Centrado en Lima
  map = L.map(mapRef.value).setView([-12.0464, -77.0428], 12)

  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '© OpenStreetMap'
  }).addTo(map)

  // Agregar marcadores de sensores
  Object.entries(SENSOR_LOCATIONS).forEach(([id, loc]) => {
    const sensor   = props.sensors.find(s => s.deviceId === id)
    const severity = sensor?.status || 'NORMAL'
    const color    = SEVERITY_COLORS[severity] || '#16a34a'

    const icon = L.divIcon({
      className: '',
      html: `<div style="
        width:16px;height:16px;border-radius:50%;
        background:${color};border:2px solid white;
        box-shadow:0 2px 6px rgba(0,0,0,0.3)"></div>`,
      iconSize: [16, 16]
    })

    const marker = L.marker([loc.lat, loc.lng], { icon })
      .addTo(map)
      .bindPopup(`
        <b>${id}</b><br>
        ${loc.label}<br>
        ${sensor ? `Valor: ${sensor.lastValue} ${sensor.unit}` : 'Sin datos'}
      `)
    markers.push({ id, marker })
  })
})

// Actualizar colores de marcadores cuando cambian los sensores
watch(() => props.sensors, (newSensors) => {
  newSensors.forEach(sensor => {
    const entry    = markers.find(m => m.id === sensor.deviceId)
    const severity = sensor.status || 'NORMAL'
    const color    = SEVERITY_COLORS[severity] || '#16a34a'
    if (entry) {
      entry.marker.setIcon(L.divIcon({
        className: '',
        html: `<div style="
          width:16px;height:16px;border-radius:50%;
          background:${color};border:2px solid white;
          box-shadow:0 2px 6px rgba(0,0,0,0.3)"></div>`,
        iconSize: [16, 16]
      }))
    }
  })
}, { deep: true })
</script>

<style scoped>
.map-container { background: white; border-radius: 12px; padding: 20px;
                 border: 1px solid #e5e7eb; }
.map-container h3 { font-size: 15px; font-weight: 600; margin-bottom: 14px; }
.map           { height: 300px; border-radius: 8px; }
</style>
```

### `components/ConnectionStatus.vue`

```vue
<template>
  <div class="conn-status" :class="connected ? 'conn-ok' : 'conn-fail'">
    <span class="dot"></span>
    {{ connected ? 'SOAP conectado' : 'Sin conexión SOAP' }}
  </div>
</template>

<script setup>
defineProps({ connected: { type: Boolean, default: false } })
</script>

<style scoped>
.conn-status { display: flex; align-items: center; gap: 8px;
               font-size: 12px; font-weight: 500; padding: 6px 14px;
               border-radius: 20px; }
.conn-ok     { background: #f0fdf4; color: #16a34a; }
.conn-fail   { background: #fef2f2; color: #dc2626; }
.dot         { width: 8px; height: 8px; border-radius: 50%;
               background: currentColor; animation: pulse 2s infinite; }
@keyframes pulse {
  0%, 100% { opacity: 1; }
  50%       { opacity: 0.3; }
}
</style>
```

---

## ✅ Criterios de aceptación del Sprint 2

| Criterio | Cómo verificar |
|---|---|
| Gráfica se actualiza cada 5s | Ver la línea crecer automáticamente en el dashboard |
| KPIs muestran datos reales | Temperatura y AQI coinciden con Open-Meteo de Lima |
| Alertas se filtran por severidad | Clic en "Critical" muestra solo alertas críticas |
| Mapa muestra 4 sensores en Lima | Abrir `/dashboard` → ver marcadores en el mapa |
| Indicador SOAP cambia a rojo al apagar backend | Detener Spring Boot → indicador rojo en 5s |
| `compareDevices()` retorna gráfica comparativa | Seleccionar 2 sensores → ver barras |

---

> **Anterior:** Frontend Sprint 1 — Setup Vue.js y SoapService  
> **Siguiente:** Frontend Sprint 3 — Predicciones ML, reportes PDF y demo final
