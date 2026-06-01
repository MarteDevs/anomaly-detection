<template>
  <div class="home">
    <header class="hero glass-panel">
      <div class="hero-glow"></div>
      <div class="hero-content">
        <div class="hero-badge">
          <Globe :size="12" class="badge-icon" />
          <span>PORTAL NACIONAL DE PREVENCIÓN</span>
        </div>
        <h1>Sismoclima Perú</h1>
        <p>Centro inteligente de predicciones climáticas y actividad sismológica con Machine Learning</p>
        <div class="hero-stats">
          <div class="stat">
            <div class="stat-icon-wrapper"><Radio :size="16" class="stat-icon blue" /></div>
            <div class="stat-info">
              <span class="stat-value">{{ sensors.length }}</span>
              <span class="stat-label">Variables ({{ selectedDepartment.name }})</span>
            </div>
          </div>
          <div class="stat">
            <div class="stat-icon-wrapper"><Database :size="16" class="stat-icon emerald" /></div>
            <div class="stat-info">
              <span class="stat-value">5</span>
              <span class="stat-label">Modelos ML</span>
            </div>
          </div>
          <div class="stat">
            <div class="stat-icon-wrapper"><Activity :size="16" class="stat-icon rose" /></div>
            <div class="stat-info">
              <span class="stat-value">SOAP</span>
              <span class="stat-label">Protocolo WS</span>
            </div>
          </div>
        </div>
      </div>
    </header>

    <section class="devices-section">
      <div class="section-header">
        <div class="section-title-group">
          <Radio :size="18" class="icon-radio" />
          <h2>Monitoreo Climatológico en Tiempo Real ({{ selectedDepartment.name }})</h2>
        </div>
        <ConnectionStatus :connected="isConnected" />
      </div>

      <LoadingSpinner v-if="loading" message="Consultando variables climatológicas..." />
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
      <router-link to="/dashboard" class="nav-card glass-panel">
        <div class="nav-card-header">
          <div class="nav-icon-wrapper blue">
            <BarChart3 :size="20" />
          </div>
          <span class="nav-title">Visualizar Dashboard</span>
        </div>
        <span class="nav-desc">Gráficas climáticas en tiempo real, histórico interactivo y feed de sismología nacional.</span>
      </router-link>
      <router-link to="/predictions" class="nav-card glass-panel">
        <div class="nav-card-header">
          <div class="nav-icon-wrapper purple">
            <Compass :size="20" />
          </div>
          <span class="nav-title">Predicciones Inteligentes</span>
        </div>
        <span class="nav-desc">Cálculo probabilístico con Isolation Forest y regresiones climáticas y de riesgo sísmico.</span>
      </router-link>
      <router-link to="/report" class="nav-card glass-panel">
        <div class="nav-card-header">
          <div class="nav-icon-wrapper emerald">
            <FileText :size="20" />
          </div>
          <span class="nav-title">Reportes Certificados</span>
        </div>
        <span class="nav-desc">Generación instantánea de reportes ejecutivos en PDF sobre anomalías, sismos y alertas.</span>
      </router-link>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { BarChart3, Compass, FileText, Radio, Globe, Database, Activity } from '@lucide/vue'
import { SoapService }      from '../services/SoapService'
import { mockDeviceStatus }  from '../mock/mockData'
import { useDepartment }     from '../composables/useDepartment'
import DeviceCard            from '../components/DeviceCard.vue'
import LoadingSpinner        from '../components/LoadingSpinner.vue'
import ErrorMessage          from '../components/ErrorMessage.vue'
import ConnectionStatus      from '../components/ConnectionStatus.vue'

const { selectedDepartment } = useDepartment()

const sensors     = ref([])
const loading     = ref(false)
const error       = ref(null)
const isConnected = ref(false)

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

async function fetchSensors() {
  loading.value = true
  error.value   = null
  
  const sensorIds = selectedDepartment.value.sensors
  const sensorTypes = ['TEMPERATURE', 'AIR_QUALITY']
  const sensorUnits = ['°C', 'AQI']

  try {
    if (USE_MOCK) {
      await new Promise(r => setTimeout(r, 400))
      sensors.value = sensorIds.map((id, i) => ({
        ...mockDeviceStatus,
        deviceId:   id,
        sensorType: sensorTypes[i],
        unit:       sensorUnits[i],
        lastValue:  sensorTypes[i] === 'TEMPERATURE'
          ? 16 + Math.random() * 12
          : 25 + Math.random() * 70,
        trend:      ['STABLE', 'RISING', 'FALLING', 'STABLE'][i % 4],
        lastUpdated: new Date().toISOString()
      }))
      isConnected.value = true
    } else {
      const results = await Promise.all(
        sensorIds.map(id => SoapService.getDeviceStatus(id))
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
}

onMounted(() => {
  fetchSensors()
})

watch(selectedDepartment, () => {
  fetchSensors()
})
</script>

<style scoped>
.home              { max-width: 1200px; margin: 0 auto; padding: 28px; }

.hero              { position: relative; overflow: hidden; padding: 48px;
                     margin-bottom: 32px; border-radius: 20px;
                     background: linear-gradient(135deg, rgba(17, 24, 39, 0.7) 0%, rgba(30, 41, 59, 0.4) 100%); }
.hero-glow         { position: absolute; top: -50px; right: -50px; width: 250px; height: 250px;
                     background: radial-gradient(circle, rgba(59, 130, 246, 0.15) 0%, transparent 70%);
                     pointer-events: none; }
.hero-badge        { display: inline-flex; align-items: center; gap: 6px;
                     padding: 4px 10px; border-radius: 20px; font-size: 10px;
                     font-weight: 700; color: #3b82f6; background: rgba(59, 130, 246, 0.08);
                     border: 1px solid rgba(59, 130, 246, 0.15); margin-bottom: 16px;
                     letter-spacing: 0.05em; }
.hero-content h1   { font-size: 36px; font-weight: 800; letter-spacing: -0.02em; color: #ffffff; }
.hero-content p    { color: #9ca3af; margin-top: 8px; font-size: 15px; max-width: 600px; }

.hero-stats        { display: flex; gap: 32px; margin-top: 36px; flex-wrap: wrap; }
.stat              { display: flex; align-items: center; gap: 12px; }
.stat-icon-wrapper { display: flex; align-items: center; justify-content: center;
                     width: 38px; height: 38px; border-radius: 10px;
                     background: rgba(255, 255, 255, 0.04);
                     border: 1px solid rgba(255, 255, 255, 0.06); }
.stat-icon.blue    { color: #3b82f6; }
.stat-icon.emerald { color: #10b981; }
.stat-icon.rose    { color: #f43f5e; }
.stat-info         { display: flex; flex-direction: column; }
.stat-value        { font-size: 20px; font-weight: 800; color: #ffffff; line-height: 1.2; }
.stat-label        { font-size: 11px; color: #9ca3af; font-weight: 500; margin-top: 2px; }

.devices-section   { margin-bottom: 36px; }
.section-header    { display: flex; justify-content: space-between;
                     align-items: center; margin-bottom: 18px; flex-wrap: wrap; gap: 12px; }
.section-title-group { display: flex; align-items: center; gap: 8px; }
.icon-radio        { color: #10b981; animation: pulse 2s infinite; }
.section-header h2 { font-size: 16px; font-weight: 700; color: #ffffff; }
.device-grid       { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
                     gap: 16px; }

.quick-nav         { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.nav-card          { padding: 24px; display: flex; flex-direction: column; gap: 10px;
                     transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); cursor: pointer; }
.nav-card:hover    { border-color: rgba(59, 130, 246, 0.4); transform: translateY(-4px);
                     box-shadow: 0 12px 30px rgba(59, 130, 246, 0.1); }
.nav-card-header   { display: flex; align-items: center; gap: 12px; }
.nav-icon-wrapper  { display: flex; align-items: center; justify-content: center;
                     width: 36px; height: 36px; border-radius: 10px; }
.nav-icon-wrapper.blue { background: rgba(59, 130, 246, 0.08); color: #3b82f6; }
.nav-icon-wrapper.purple { background: rgba(139, 92, 246, 0.08); color: #8b5cf6; }
.nav-icon-wrapper.emerald { background: rgba(16, 185, 129, 0.08); color: #10b981; }
.nav-title         { font-size: 15px; font-weight: 700; color: #ffffff; }
.nav-desc          { font-size: 12px; color: #9ca3af; line-height: 1.5; }

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50%      { opacity: 0.4; }
}

@media (max-width: 900px) {
  .quick-nav       { grid-template-columns: 1fr; }
}
@media (max-width: 600px) {
  .hero            { padding: 32px 24px; }
  .hero-content h1 { font-size: 26px; }
  .hero-stats      { gap: 20px; }
}
</style>

