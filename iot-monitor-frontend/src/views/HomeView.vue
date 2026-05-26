<template>
  <div class="home">
    <header class="hero">
      <div class="hero-content">
        <h1>🌍 IoT Anomaly Monitor</h1>
        <p>Sistema de monitoreo ambiental con detección de anomalías ML — Lima, Perú</p>
        <div class="hero-stats">
          <div class="stat">
            <span class="stat-value">{{ sensors.length }}</span>
            <span class="stat-label">Sensores</span>
          </div>
          <div class="stat">
            <span class="stat-value">5</span>
            <span class="stat-label">Modelos ML</span>
          </div>
          <div class="stat">
            <span class="stat-value">SOAP</span>
            <span class="stat-label">Protocolo</span>
          </div>
        </div>
      </div>
    </header>

    <section class="devices-section">
      <div class="section-header">
        <h2>📡 Estado de sensores</h2>
        <ConnectionStatus :connected="isConnected" />
      </div>

      <LoadingSpinner v-if="loading" message="Consultando sensores..." />
      <ErrorMessage  v-else-if="error" :message="error" />

      <div v-else class="device-grid">
        <DeviceCard
          v-for="sensor in sensors"
          :key="sensor.deviceId"
          :device="sensor"
        />
      </div>
    </section>

    <section class="quick-nav">
      <router-link to="/dashboard" class="nav-card">
        <span class="nav-icon">📊</span>
        <span class="nav-title">Dashboard</span>
        <span class="nav-desc">Gráficas en tiempo real y alertas</span>
      </router-link>
      <router-link to="/predictions" class="nav-card">
        <span class="nav-icon">🔮</span>
        <span class="nav-title">Predicciones ML</span>
        <span class="nav-desc">5 modelos de machine learning</span>
      </router-link>
      <router-link to="/report" class="nav-card">
        <span class="nav-icon">📄</span>
        <span class="nav-title">Reportes PDF</span>
        <span class="nav-desc">Descarga análisis completo</span>
      </router-link>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted }   from 'vue'
import { SoapService }      from '../services/SoapService'
import { mockDeviceStatus }  from '../mock/mockData'
import DeviceCard            from '../components/DeviceCard.vue'
import LoadingSpinner        from '../components/LoadingSpinner.vue'
import ErrorMessage          from '../components/ErrorMessage.vue'
import ConnectionStatus      from '../components/ConnectionStatus.vue'

const sensors     = ref([])
const loading     = ref(false)
const error       = ref(null)
const isConnected = ref(false)

const SENSOR_IDS = [
  'SENSOR-MIRAFLORES-01',
  'SENSOR-SURCO-01',
  'SENSOR-CALLAO-01',
  'SENSOR-BARRANCO-01'
]

const SENSOR_TYPES = ['TEMPERATURE', 'AIR_QUALITY', 'TEMPERATURE', 'TEMPERATURE']
const SENSOR_UNITS = ['°C', 'AQI', '°C', '°C']

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

onMounted(async () => {
  loading.value = true
  try {
    if (USE_MOCK) {
      sensors.value = SENSOR_IDS.map((id, i) => ({
        ...mockDeviceStatus,
        deviceId:   id,
        sensorType: SENSOR_TYPES[i],
        unit:       SENSOR_UNITS[i],
        lastValue:  SENSOR_TYPES[i] === 'TEMPERATURE'
          ? 18 + Math.random() * 8
          : 40 + Math.random() * 60,
        trend:      ['STABLE', 'RISING', 'FALLING', 'STABLE'][i],
        lastUpdated: new Date().toISOString()
      }))
      isConnected.value = true
    } else {
      const results = await Promise.all(
        SENSOR_IDS.map(id => SoapService.getDeviceStatus(id))
      )
      sensors.value = results
      isConnected.value = true
    }
  } catch (err) {
    error.value = 'Error conectando al servicio SOAP: ' + err.message
    isConnected.value = false
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.home              { max-width: 1200px; margin: 0 auto; padding: 28px; }

.hero              { background: linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #334155 100%);
                     border-radius: 20px; padding: 48px 40px; color: white;
                     margin-bottom: 32px; }
.hero-content h1   { font-size: 32px; font-weight: 800; letter-spacing: -0.03em; }
.hero-content p    { color: #94a3b8; margin-top: 8px; font-size: 15px; }
.hero-stats        { display: flex; gap: 40px; margin-top: 28px; }
.stat              { display: flex; flex-direction: column; }
.stat-value        { font-size: 28px; font-weight: 800; letter-spacing: -0.02em; }
.stat-label        { font-size: 12px; color: #64748b; font-weight: 500;
                     text-transform: uppercase; letter-spacing: 0.05em; margin-top: 2px; }

.devices-section   { margin-bottom: 32px; }
.section-header    { display: flex; justify-content: space-between;
                     align-items: center; margin-bottom: 18px; }
.section-header h2 { font-size: 18px; font-weight: 700; color: #1e293b; }
.device-grid       { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
                     gap: 16px; }

.quick-nav         { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.nav-card          { background: white; border: 1px solid #e2e8f0; border-radius: 14px;
                     padding: 24px; text-decoration: none; color: inherit;
                     transition: all 0.25s ease; display: flex; flex-direction: column; gap: 6px; }
.nav-card:hover    { box-shadow: 0 8px 25px rgba(0,0,0,0.08); transform: translateY(-2px);
                     border-color: #3b82f6; }
.nav-icon          { font-size: 28px; }
.nav-title         { font-size: 15px; font-weight: 700; color: #1e293b; }
.nav-desc          { font-size: 12px; color: #64748b; }

@media (max-width: 768px) {
  .hero            { padding: 32px 24px; }
  .hero-content h1 { font-size: 24px; }
  .hero-stats      { gap: 24px; }
  .quick-nav       { grid-template-columns: 1fr; }
}
</style>
