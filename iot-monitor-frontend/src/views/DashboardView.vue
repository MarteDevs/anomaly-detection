<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <div class="title-group">
        <Activity :size="24" class="header-icon" />
        <h1>Dashboard Climatológico y Sísmico — {{ selectedDepartment.name }}</h1>
      </div>
      <ConnectionStatus :connected="isConnected" />
    </div>

    <!-- KPIs -->
    <div class="kpi-grid">
      <KpiCard label="Métricas de Control" :value="activeCount" :icon="Activity" color="blue" />
      <KpiCard label="Alertas Climatológicas" :value="alertCount" :icon="AlertTriangle" color="red"
               :sub="criticalCount + ' críticas hoy'" />
      <KpiCard :label="'Temperatura ' + selectedDepartment.name" :value="currentTemp+'°C'" :icon="Thermometer" color="green" />
      <KpiCard label="Calidad del Aire (AQI)" :value="currentAqi" :icon="Wind" color="amber" />
    </div>

    <!-- Sensor selector -->
    <div class="sensor-selector glass-panel">
      <div class="selector-inner">
        <Activity :size="16" class="select-icon" />
        <label>Variable de Monitoreo Climatológico:</label>
        <select v-model="selectedSensor">
          <option v-for="s in sensorIds" :key="s" :value="s">
            {{ s.endsWith('-TEMP') ? 'Temperatura Climatológica' : 'Calidad del Aire (AQI)' }}
          </option>
        </select>
      </div>
    </div>

    <!-- Charts -->
    <div class="charts-grid">
      <RealtimeChart
        title="Historial de Temperatura"
        unit="°C"
        :readings="tempReadings"
        line-color="#f43f5e"
      />
      <RealtimeChart
        title="Historial de Calidad de Aire"
        unit="AQI"
        :readings="aqiReadings"
        line-color="#8b5cf6"
      />
    </div>

    <!-- Map -->
    <SensorMap :sensors="sensorStatus" :earthquakes="recentEarthquakes" />

    <!-- Bottom Section: Alerts & Earthquakes -->
    <div class="bottom-section">
      <div class="alerts-container">
        <AlertList :alerts="recentAlerts" @resolve="resolveAlert" />
      </div>
      <div class="earthquakes-container glass-panel">
        <div class="earthquakes-header">
          <div class="title-group-small">
            <Activity :size="16" class="eq-icon" />
            <h3>Actividad Sísmica Reciente (USGS Perú)</h3>
          </div>
        </div>
        <div v-if="recentEarthquakes.length === 0" class="empty-eq">
          No hay sismos reportados recientemente.
        </div>
        <div v-else class="eq-list">
          <div 
            v-for="(eq, i) in recentEarthquakes" 
            :key="i" 
            class="eq-item" 
            :class="{ 'eq-critical': eq.magnitude >= 4.5 }"
          >
            <div class="eq-mag-badge">
              M {{ eq.magnitude.toFixed(1) }}
            </div>
            <div class="eq-details">
              <div class="eq-place">{{ eq.place }}</div>
              <div class="eq-meta">
                <span>Profundidad: {{ eq.depth.toFixed(0) }} km</span>
                <span class="dot-separator">•</span>
                <span>{{ formatEqTime(eq.time) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { SoapService }    from '../services/SoapService'
import { mockAlerts, mockDeviceStatus, generateMockReadings } from '../mock/mockData'
import { useDepartment }  from '../composables/useDepartment'
import RealtimeChart      from '../components/RealtimeChart.vue'
import KpiCard            from '../components/KpiCard.vue'
import AlertList          from '../components/AlertList.vue'
import SensorMap          from '../components/SensorMap.vue'
import ConnectionStatus   from '../components/ConnectionStatus.vue'
import { Cpu, AlertTriangle, Thermometer, Wind, Activity } from '@lucide/vue'

const { selectedDepartment } = useDepartment()

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

const sensorIds = computed(() => selectedDepartment.value.sensors)
const selectedSensor = ref(sensorIds.value[0])

const tempReadings   = ref(USE_MOCK ? generateMockReadings('TEMPERATURE', 15) : [])
const aqiReadings    = ref(USE_MOCK ? generateMockReadings('AIR_QUALITY', 15) : [])
const recentAlerts   = ref([])
const recentEarthquakes = ref([])
const isConnected    = ref(USE_MOCK)
const activeCount    = computed(() => sensorIds.value.length)
const currentTemp    = ref(USE_MOCK ? '21.5' : '0')
const currentAqi     = ref(USE_MOCK ? '62' : '0')
const sensorStatus   = ref([])

const alertCount    = computed(() => recentAlerts.value.filter(a => !a.resolved).length)
const criticalCount = computed(() =>
  recentAlerts.value.filter(a => !a.resolved && a.severity === 'CRITICAL').length)

let pollTimer = null
let alertTimer = null
let earthquakeTimer = null

async function updateSensorStatus() {
  const ids = sensorIds.value
  const lat = selectedDepartment.value.lat
  const lon = selectedDepartment.value.lon
  const name = selectedDepartment.value.name

  if (USE_MOCK) {
    sensorStatus.value = ids.map((id, i) => ({
      ...mockDeviceStatus,
      deviceId: id,
      sensorType: i === 0 ? 'TEMPERATURE' : 'AIR_QUALITY',
      unit: i === 0 ? '°C' : 'AQI',
      lastValue: i === 0 ? 15 + Math.random() * 15 : 20 + Math.random() * 85,
      latitude: lat,
      longitude: lon,
      city: name,
      status: 'ACTIVE'
    }))
  } else {
    try {
      const results = await Promise.all(ids.map(id => SoapService.getDeviceStatus(id)))
      sensorStatus.value = results.map(r => ({
        ...r,
        latitude: lat,
        longitude: lon,
        city: name
      }))
      isConnected.value = true
    } catch (e) {
      console.error("Error cargando estado de sensores:", e)
      isConnected.value = false
    }
  }
}

async function fetchEarthquakes() {
  if (USE_MOCK) {
    recentEarthquakes.value = [
      { magnitude: 4.8, place: '32 km al SO de Lima, Lima', time: new Date().toISOString(), latitude: -12.2, longitude: -77.3, depth: 45.0 },
      { magnitude: 3.5, place: '12 km al N de Chilca, Cañete', time: new Date(Date.now() - 3600000).toISOString(), latitude: -12.5, longitude: -76.8, depth: 33.0 },
      { magnitude: 5.2, place: '50 km al O de Chimbote, Ancash', time: new Date(Date.now() - 7200000).toISOString(), latitude: -9.1, longitude: -79.0, depth: 25.0 }
    ]
  } else {
    try {
      const eqData = await SoapService.getRecentEarthquakes()
      recentEarthquakes.value = eqData
    } catch (e) {
      console.error("Error cargando sismos:", e)
    }
  }
}

async function fetchDashboardData() {
  const ids = sensorIds.value
  
  if (USE_MOCK) {
    tempReadings.value = generateMockReadings('TEMPERATURE', 15)
    aqiReadings.value  = generateMockReadings('AIR_QUALITY', 15)
    updateSensorStatus()
    currentTemp.value = (16 + Math.random() * 12).toFixed(1)
    currentAqi.value = (25 + Math.random() * 70).toFixed(0)
    recentAlerts.value = mockAlerts.map((a, i) => ({
      ...a,
      city: selectedDepartment.value.name,
      deviceId: selectedDepartment.value.sensors[i % 2]
    }))
  } else {
    try {
      const history = await SoapService.getHistoricalReadings({
        departmentCode: selectedDepartment.value.code,
        limit: 20
      })
      tempReadings.value = history.map(h => ({ value: h.temperature, timestamp: h.timestamp }))
      aqiReadings.value = history.map(h => ({ value: h.airQualityAqi, timestamp: h.timestamp }))

      const now = new Date().toISOString()
      const yesterday = new Date(Date.now() - 86400000).toISOString()
      recentAlerts.value = await SoapService.getAlerts({
        city: selectedDepartment.value.name, fromDate: yesterday, toDate: now
      })
      updateSensorStatus()
      fetchEarthquakes()
      
      const statusTemp = await SoapService.getDeviceStatus(ids.find(id => id.endsWith('-TEMP')))
      const statusAqi = await SoapService.getDeviceStatus(ids.find(id => id.endsWith('-AQI')))
      currentTemp.value = statusTemp.lastValue ? statusTemp.lastValue.toFixed(1) : '0'
      currentAqi.value = statusAqi.lastValue ? statusAqi.lastValue.toFixed(0) : '0'
    } catch (e) {
      console.error('Error cargando alertas/KPIs iniciales:', e)
    }
  }
}
 
function formatEqTime(timeString) {
  try {
    return new Date(timeString).toLocaleTimeString('es-PE', { hour: '2-digit', minute: '2-digit' }) + ' ' +
           new Date(timeString).toLocaleDateString('es-PE', { day: '2-digit', month: '2-digit' })
  } catch {
    return timeString
  }
}
 
onMounted(() => {
  fetchEarthquakes()
 
  // Polling every 5s for both climatological variables in parallel
  pollTimer = setInterval(async () => {
    try {
      const ids = sensorIds.value
      const tempId = ids.find(id => id.endsWith('-TEMP'))
      const aqiId = ids.find(id => id.endsWith('-AQI'))
      if (!tempId || !aqiId) return

      if (USE_MOCK) {
        const now = new Date().toISOString()
        const tVal = 15 + Math.random() * 15
        tempReadings.value.push({ value: tVal, timestamp: now })
        currentTemp.value = tVal.toFixed(1)
        if (tempReadings.value.length > 30) tempReadings.value.shift()

        const aVal = 20 + Math.random() * 80
        aqiReadings.value.push({ value: aVal, timestamp: now })
        currentAqi.value = aVal.toFixed(0)
        if (aqiReadings.value.length > 30) aqiReadings.value.shift()
      } else {
        const now = new Date().toISOString()
        const [statusTemp, statusAqi] = await Promise.all([
          SoapService.getDeviceStatus(tempId),
          SoapService.getDeviceStatus(aqiId)
        ])
        
        isConnected.value = true

        tempReadings.value.push({ value: statusTemp.lastValue, timestamp: now })
        currentTemp.value = statusTemp.lastValue?.toFixed(1)
        if (tempReadings.value.length > 30) tempReadings.value.shift()

        aqiReadings.value.push({ value: statusAqi.lastValue, timestamp: now })
        currentAqi.value = statusAqi.lastValue?.toFixed(0)
        if (aqiReadings.value.length > 30) aqiReadings.value.shift()

        updateSensorStatus()
      }
    } catch {
      isConnected.value = false
    }
  }, 5000)

  // Alert polling every 30s
  alertTimer = setInterval(async () => {
    if (USE_MOCK) return
    try {
      const now = new Date().toISOString()
      const yesterday = new Date(Date.now() - 86400000).toISOString()
      recentAlerts.value = await SoapService.getAlerts({
        city: selectedDepartment.value.name, fromDate: yesterday, toDate: now
      })
    } catch (e) { console.error('Error cargando alertas:', e) }
  }, 30000)

  // Earthquake polling every 30s
  earthquakeTimer = setInterval(() => {
    fetchEarthquakes()
  }, 30000)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
  if (alertTimer) clearInterval(alertTimer)
  if (earthquakeTimer) clearInterval(earthquakeTimer)
})

watch(selectedDepartment, () => {
  selectedSensor.value = sensorIds.value[0]
  fetchDashboardData()
}, { immediate: true })

function resolveAlert(alertId) {
  const a = recentAlerts.value.find(a => a.alertId === alertId)
  if (a) a.resolved = true
}
</script>

<style scoped>
.dashboard          { max-width: 1200px; margin: 0 auto; padding: 28px; }
.dashboard-header   { display: flex; justify-content: space-between;
                      align-items: center; margin-bottom: 24px; flex-wrap: wrap; gap: 12px; }
.title-group        { display: flex; align-items: center; gap: 10px; }
.header-icon        { color: #f43f5e; animation: pulse 2.5s infinite; }
.dashboard-header h1 { font-size: 22px; font-weight: 800; color: #ffffff; margin: 0; }
.kpi-grid           { display: grid; grid-template-columns: repeat(4, 1fr);
                      gap: 16px; margin-bottom: 24px; }

.sensor-selector    { padding: 12px 20px; margin-bottom: 24px; }
.selector-inner     { display: flex; align-items: center; gap: 10px; }
.select-icon        { color: #3b82f6; }
.sensor-selector label { font-size: 13px; font-weight: 600; color: #9ca3af; }
.sensor-selector select { padding: 6px 14px; border-radius: 8px;
                          border: 1px solid rgba(255, 255, 255, 0.08); font-size: 13px;
                          background: #0f172a; font-weight: 600; color: #ffffff;
                          outline: none; cursor: pointer; transition: all 0.2s; }
.sensor-selector select:hover { border-color: #3b82f6; }

.charts-grid        { display: grid; grid-template-columns: 1fr 1fr;
                      gap: 16px; margin-bottom: 24px; }

.bottom-section     { display: grid; grid-template-columns: 1.2fr 0.8fr; gap: 16px; margin-top: 24px; }

.earthquakes-container { padding: 22px; display: flex; flex-direction: column; height: 100%; }
.earthquakes-header { margin-bottom: 18px; }
.title-group-small  { display: flex; align-items: center; gap: 8px; }
.eq-icon            { color: #f59e0b; }
.earthquakes-header h3 { font-size: 15px; font-weight: 700; color: #ffffff; margin: 0; }
.empty-eq           { text-align: center; padding: 40px 20px; font-size: 13px; color: #9ca3af; }
.eq-list            { display: flex; flex-direction: column; gap: 10px; max-height: 400px; overflow-y: auto; padding-right: 4px; }

.eq-item            { display: flex; align-items: center; gap: 12px; padding: 12px;
                      border-radius: 10px; border: 1px solid rgba(255, 255, 255, 0.04);
                      background: rgba(255, 255, 255, 0.02); transition: all 0.2s; }
.eq-item:hover      { background: rgba(255, 255, 255, 0.04); border-color: rgba(255, 255, 255, 0.08); }

.eq-mag-badge       { display: flex; align-items: center; justify-content: center;
                      min-width: 52px; height: 36px; border-radius: 8px; font-size: 13px;
                      font-weight: 800; background: rgba(245, 158, 11, 0.1); color: #f59e0b;
                      border: 1px solid rgba(245, 158, 11, 0.2); }

.eq-critical .eq-mag-badge { background: rgba(244, 63, 94, 0.1); color: #f43f5e;
                             border: 1px solid rgba(244, 63, 94, 0.2); box-shadow: 0 0 10px rgba(244, 63, 94, 0.1); }

.eq-details         { display: flex; flex-direction: column; gap: 3px; }
.eq-place           { font-size: 12px; font-weight: 700; color: #ffffff; }
.eq-meta            { display: flex; gap: 8px; font-size: 11px; color: #9ca3af; align-items: center; }
.dot-separator      { color: #6b7280; }

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50%      { opacity: 0.5; }
}

@media (max-width: 900px) {
  .kpi-grid    { grid-template-columns: repeat(2, 1fr); }
  .charts-grid { grid-template-columns: 1fr; }
  .bottom-section { grid-template-columns: 1fr; }
}
@media (max-width: 600px) {
  .kpi-grid    { grid-template-columns: 1fr; }
}
</style>

