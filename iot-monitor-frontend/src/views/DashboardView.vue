<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <h1>📊 Dashboard en tiempo real</h1>
      <ConnectionStatus :connected="isConnected" />
    </div>

    <!-- KPIs -->
    <div class="kpi-grid">
      <KpiCard label="Sensores activos"  :value="activeCount"      icon="📡" color="blue" />
      <KpiCard label="Alertas activas"   :value="alertCount"       icon="🚨" color="red"
               :sub="criticalCount + ' críticas'" />
      <KpiCard label="Temperatura Lima"  :value="currentTemp+'°C'" icon="🌡️" color="green" />
      <KpiCard label="AQI actual"        :value="currentAqi"       icon="💨" color="amber" />
    </div>

    <!-- Sensor selector -->
    <div class="sensor-selector">
      <label>Sensor activo:</label>
      <select v-model="selectedSensor">
        <option v-for="s in sensorIds" :key="s" :value="s">{{ s }}</option>
      </select>
    </div>

    <!-- Charts -->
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

    <!-- Map -->
    <SensorMap :sensors="sensorStatus" />

    <!-- Alerts -->
    <div class="alerts-section">
      <AlertList :alerts="recentAlerts" @resolve="resolveAlert" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { SoapService }    from '../services/SoapService'
import { mockAlerts, mockDeviceStatus, generateMockReadings } from '../mock/mockData'
import RealtimeChart      from '../components/RealtimeChart.vue'
import KpiCard            from '../components/KpiCard.vue'
import AlertList          from '../components/AlertList.vue'
import SensorMap          from '../components/SensorMap.vue'
import ConnectionStatus   from '../components/ConnectionStatus.vue'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'
const sensorIds = ['SENSOR-MIRAFLORES-01','SENSOR-SURCO-01','SENSOR-CALLAO-01','SENSOR-BARRANCO-01']
const selectedSensor = ref(sensorIds[0])

const tempReadings   = ref(USE_MOCK ? generateMockReadings('TEMPERATURE', 15) : [])
const aqiReadings    = ref(USE_MOCK ? generateMockReadings('AIR_QUALITY', 15) : [])
const recentAlerts   = ref(USE_MOCK ? mockAlerts : [])
const isConnected    = ref(USE_MOCK)
const activeCount    = ref(sensorIds.length)
const currentTemp    = ref(USE_MOCK ? '21.5' : '0')
const currentAqi     = ref(USE_MOCK ? '62' : '0')
const sensorStatus   = ref([])

const alertCount    = computed(() => recentAlerts.value.filter(a => !a.resolved).length)
const criticalCount = computed(() =>
  recentAlerts.value.filter(a => !a.resolved && a.severity === 'CRITICAL').length)

let pollTimer = null
let alertTimer = null

onMounted(() => {
  if (USE_MOCK) {
    sensorStatus.value = sensorIds.map((id, i) => ({
      ...mockDeviceStatus,
      deviceId: id,
      sensorType: ['TEMPERATURE','AIR_QUALITY','TEMPERATURE','TEMPERATURE'][i],
      unit: ['°C','AQI','°C','°C'][i]
    }))
  }

  // Polling every 5s
  pollTimer = setInterval(async () => {
    try {
      if (USE_MOCK) {
        const now = new Date().toISOString()
        tempReadings.value.push({
          value: 18 + Math.random() * 8,
          timestamp: now
        })
        aqiReadings.value.push({
          value: 40 + Math.random() * 60,
          timestamp: now
        })
        if (tempReadings.value.length > 30) tempReadings.value.shift()
        if (aqiReadings.value.length > 30)  aqiReadings.value.shift()
        currentTemp.value = tempReadings.value[tempReadings.value.length - 1].value.toFixed(1)
        currentAqi.value  = aqiReadings.value[aqiReadings.value.length - 1].value.toFixed(0)
      } else {
        const status = await SoapService.getDeviceStatus(selectedSensor.value)
        isConnected.value = true
        const now = new Date().toISOString()
        if (status.sensorType === 'TEMPERATURE') {
          tempReadings.value.push({ value: status.lastValue, timestamp: now })
          currentTemp.value = status.lastValue?.toFixed(1)
        } else if (status.sensorType === 'AIR_QUALITY') {
          aqiReadings.value.push({ value: status.lastValue, timestamp: now })
          currentAqi.value = status.lastValue?.toFixed(0)
        }
        if (tempReadings.value.length > 30) tempReadings.value.shift()
        if (aqiReadings.value.length > 30)  aqiReadings.value.shift()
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
        city: 'Lima', fromDate: yesterday, toDate: now
      })
    } catch (e) { console.error('Error cargando alertas:', e) }
  }, 30000)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
  if (alertTimer) clearInterval(alertTimer)
})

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
.dashboard          { max-width: 1200px; margin: 0 auto; padding: 28px; }
.dashboard-header   { display: flex; justify-content: space-between;
                      align-items: center; margin-bottom: 24px; }
.dashboard-header h1 { font-size: 22px; font-weight: 800; color: #0f172a; }
.kpi-grid           { display: grid; grid-template-columns: repeat(4, 1fr);
                      gap: 16px; margin-bottom: 24px; }
.sensor-selector    { display: flex; align-items: center; gap: 12px;
                      margin-bottom: 20px; }
.sensor-selector label { font-size: 13px; font-weight: 600; color: #475569; }
.sensor-selector select { padding: 8px 14px; border-radius: 10px;
                          border: 1px solid #cbd5e1; font-size: 13px;
                          background: white; font-weight: 500; }
.charts-grid        { display: grid; grid-template-columns: 1fr 1fr;
                      gap: 16px; margin-bottom: 24px; }
.alerts-section     { margin-top: 24px; }

@media (max-width: 900px) {
  .kpi-grid    { grid-template-columns: repeat(2, 1fr); }
  .charts-grid { grid-template-columns: 1fr; }
}
@media (max-width: 600px) {
  .kpi-grid    { grid-template-columns: 1fr; }
}
</style>
