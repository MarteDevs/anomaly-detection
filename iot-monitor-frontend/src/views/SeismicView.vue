<template>
  <div class="seismic-view">
    <!-- Header -->
    <div class="seismic-header">
      <div class="title-group">
        <Activity :size="24" class="header-icon" />
        <h1>Análisis Sismológico Histórico — Perú</h1>
      </div>
      <div class="info-badge">
        <Info :size="14" class="info-icon" />
        <span>Datos en tiempo real vía USGS API</span>
      </div>
    </div>

    <!-- Filters Bar -->
    <div class="filters-bar glass-panel">
      <div class="filters-row">
        <div class="filter-group">
          <label>Año de Consulta</label>
          <div class="select-wrapper">
            <Calendar :size="16" class="select-icon" />
            <select v-model="selectedYear" class="glass-select" @change="fetchEarthquakes">
              <option v-for="y in years" :key="y" :value="y">{{ y }}</option>
            </select>
          </div>
        </div>

        <div class="filter-group">
          <label>Magnitud Mínima</label>
          <div class="select-wrapper">
            <Compass :size="16" class="select-icon" />
            <select v-model="minMagnitude" class="glass-select" @change="fetchEarthquakes">
              <option v-for="m in magnitudes" :key="m" :value="m">M ≥ {{ m.toFixed(1) }}</option>
            </select>
          </div>
        </div>

        <button class="refresh-btn" @click="fetchEarthquakes" :disabled="loading">
          <RefreshCw :size="14" :class="{ spinning: loading }" />
          <span>{{ loading ? 'Consultando...' : 'Actualizar Datos' }}</span>
        </button>
      </div>

      <div class="optimization-hint">
        <Info :size="12" class="hint-icon" />
        <span>Para optimizar el rendimiento de red, las búsquedas anuales aplican un filtro base de magnitud ≥ 4.0.</span>
      </div>
    </div>

    <!-- Loading state -->
    <div v-if="loading" class="loading-state glass-panel">
      <div class="spinner-wrapper">
        <RefreshCw :size="32" class="spinner" />
      </div>
      <h3>Consultando Base de Datos Geológica...</h3>
      <p>Buscando sismos en la región de Perú para el año {{ selectedYear }} desde el servicio SOAP.</p>
    </div>

    <!-- Error state -->
    <ErrorMessage v-else-if="error" :message="error" />

    <!-- Content -->
    <template v-else>
      <!-- KPIs Grid -->
      <div class="kpi-grid">
        <KpiCard
          label="Sismos Detectados"
          :value="earthquakes.length"
          :icon="Activity"
          :sub="`Total registrado en ${selectedYear}`"
          color="blue"
        />

        <KpiCard
          label="Magnitud Máxima"
          :value="maxMagnitude ? 'M ' + maxMagnitude.toFixed(1) : 'N/A'"
          :icon="ShieldAlert"
          :sub="maxMagnitudePlace || 'Ninguno registrado'"
          color="red"
        />

        <KpiCard
          label="Profundidad Promedio"
          :value="avgDepth ? avgDepth.toFixed(1) + ' km' : 'N/A'"
          :icon="Compass"
          sub="Foco de epicentros en el Perú"
          color="amber"
        />
      </div>

      <!-- Main Layout Grid -->
      <div class="main-grid">
        <!-- Left Column: Map & Chart -->
        <div class="map-chart-column">
          <!-- Chart -->
          <div class="chart-panel glass-panel">
            <div class="chart-header">
              <TrendingUp :size="16" class="chart-icon" />
              <h3>Frecuencia de Sismos por Mes</h3>
            </div>
            <div class="chart-wrapper">
              <canvas ref="chartRef"></canvas>
            </div>
          </div>

          <!-- Map -->
          <div class="map-wrapper">
            <SensorMap ref="mapComponent" :sensors="[]" :earthquakes="earthquakes" />
          </div>
        </div>

        <!-- Right Column: Sismos List Feed -->
        <div class="feed-column glass-panel">
          <div class="feed-header">
            <h3>Historial de Eventos ({{ filteredList.length }})</h3>
            <input
              type="text"
              v-model="searchQuery"
              placeholder="Buscar por departamento o lugar..."
              class="search-input"
            />
          </div>

          <div class="feed-list custom-scrollbar">
            <div
              v-for="(eq, idx) in filteredList"
              :key="idx"
              class="eq-item-card"
              :class="{ 'selected-eq': selectedEqIdx === idx }"
              @click="focusEarthquake(eq, idx)"
            >
              <div class="eq-mag-badge" :style="{ backgroundColor: getMagColor(eq.magnitude) }">
                M {{ eq.magnitude.toFixed(1) }}
              </div>
              <div class="eq-details">
                <div class="eq-place">{{ eq.place }}</div>
                <div class="eq-meta">
                  <span>Profundidad: {{ eq.depth.toFixed(0) }} km</span>
                  <span class="meta-dot">•</span>
                  <span>{{ formatDateTime(eq.time) }}</span>
                </div>
              </div>
              <ChevronRight :size="16" class="arrow-icon" />
            </div>

            <div v-if="filteredList.length === 0" class="empty-feed">
              <p>No se encontraron sismos con el criterio de búsqueda.</p>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, watch } from 'vue'
import { Chart, registerables } from 'chart.js'
import { Activity, Calendar, Compass, RefreshCw, ShieldAlert, TrendingUp, ChevronRight, Info } from '@lucide/vue'
import { SoapService } from '../services/SoapService'
import SensorMap from '../components/SensorMap.vue'
import KpiCard from '../components/KpiCard.vue'
import ErrorMessage from '../components/ErrorMessage.vue'

Chart.register(...registerables)

const years = [2026, 2025, 2024, 2023, 2022, 2021, 2020]
const magnitudes = [4.0, 4.5, 5.0, 5.5, 6.0]

const selectedYear = ref(2026)
const minMagnitude = ref(4.0)
const earthquakes = ref([])
const loading = ref(false)
const error = ref(null)
const searchQuery = ref('')
const selectedEqIdx = ref(null)

const chartRef = ref(null)
const mapComponent = ref(null)
let chart = null

// Calculation of KPIs
const maxMagnitude = computed(() => {
  if (earthquakes.value.length === 0) return 0
  return Math.max(...earthquakes.value.map(e => e.magnitude))
})

const maxMagnitudePlace = computed(() => {
  if (earthquakes.value.length === 0) return ''
  const maxEq = earthquakes.value.find(e => e.magnitude === maxMagnitude.value)
  return maxEq ? maxEq.place : ''
})

const avgDepth = computed(() => {
  if (earthquakes.value.length === 0) return 0
  const sum = earthquakes.value.reduce((acc, curr) => acc + curr.depth, 0)
  return sum / earthquakes.value.length
})

const filteredList = computed(() => {
  if (!searchQuery.value) return earthquakes.value
  const query = searchQuery.value.toLowerCase()
  return earthquakes.value.filter(e => e.place.toLowerCase().includes(query))
})

async function fetchEarthquakes() {
  loading.value = true
  error.value = null
  selectedEqIdx.value = null
  try {
    const data = await SoapService.getEarthquakesByYear({
      year: selectedYear.value,
      minMagnitude: minMagnitude.value
    })
    // Sort chronologically descending
    earthquakes.value = data.sort((a, b) => new Date(b.time) - new Date(a.time))
    
    // Update chart after data changes
    setTimeout(() => {
      if (chartRef.value) {
        if (!chart) initChart()
        updateChart(earthquakes.value)
      }
    }, 100)
  } catch (err) {
    console.error(err)
    error.value = 'Error al consultar el servidor SOAP. Asegúrate de que el backend está corriendo.'
  } finally {
    loading.value = false
  }
}

function focusEarthquake(eq, index) {
  selectedEqIdx.value = index
  if (mapComponent.value) {
    mapComponent.value.centerOn(eq.latitude, eq.longitude, 9)
  }
}

function getMagColor(mag) {
  if (mag >= 5.5) return '#f43f5e' // Red/Critical
  if (mag >= 4.8) return '#f59e0b' // Amber/Medium
  return '#3b82f6' // Blue/Low
}

function formatDateTime(timeStr) {
  try {
    const date = new Date(timeStr)
    return date.toLocaleDateString('es-PE', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
  } catch (e) {
    return timeStr
  }
}

const months = ['Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun', 'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic']

function initChart() {
  if (!chartRef.value) return
  chart = new Chart(chartRef.value, {
    type: 'bar',
    data: {
      labels: months,
      datasets: [{
        label: 'Sismos',
        data: Array(12).fill(0),
        backgroundColor: 'rgba(139, 92, 246, 0.35)',
        borderColor: '#8b5cf6',
        borderWidth: 1.5,
        borderRadius: 6,
        hoverBackgroundColor: '#8b5cf6'
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: {
          backgroundColor: '#1e293b',
          titleFont: { family: 'Inter', size: 11, weight: 'bold' },
          bodyFont: { family: 'Inter', size: 11 },
          borderColor: 'rgba(255,255,255,0.08)',
          borderWidth: 1,
          padding: 8
        }
      },
      scales: {
        x: {
          ticks: { color: '#94a3b8', font: { size: 10, family: 'Inter' } },
          grid: { display: false }
        },
        y: {
          ticks: { color: '#94a3b8', precision: 0, font: { size: 10, family: 'Inter' } },
          grid: { color: 'rgba(255, 255, 255, 0.05)' }
        }
      }
    }
  })
}

function updateChart(data) {
  if (!chart) return
  const counts = Array(12).fill(0)
  data.forEach(eq => {
    const d = new Date(eq.time)
    const m = d.getMonth()
    if (m >= 0 && m < 12) {
      counts[m]++
    }
  })
  chart.data.datasets[0].data = counts
  chart.update()
}

onMounted(() => {
  fetchEarthquakes()
})

onUnmounted(() => {
  if (chart) {
    chart.destroy()
  }
})
</script>

<style scoped>
.seismic-view { max-width: 1200px; margin: 0 auto; padding: 28px; display: flex; flex-direction: column; gap: 24px; }

.seismic-header { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; }
.title-group { display: flex; align-items: center; gap: 10px; }
.header-icon { color: #f43f5e; }
.seismic-header h1 { font-size: 22px; font-weight: 800; color: #ffffff; margin: 0; }

.info-badge { display: inline-flex; align-items: center; gap: 6px; padding: 6px 12px; background: rgba(59, 130, 246, 0.08); border: 1px solid rgba(59, 130, 246, 0.15); border-radius: 20px; font-size: 11px; color: #93c5fd; font-weight: 600; }

/* Filters Bar */
.filters-bar { padding: 20px 24px; display: flex; flex-direction: column; gap: 12px; }
.filters-row { display: flex; align-items: flex-end; gap: 20px; flex-wrap: wrap; }
.filter-group { display: flex; flex-direction: column; gap: 6px; }
.filter-group label { font-size: 11px; font-weight: 700; text-transform: uppercase; color: #94a3b8; letter-spacing: 0.05em; }

.select-wrapper { position: relative; display: flex; align-items: center; }
.select-icon { position: absolute; left: 12px; color: #94a3b8; pointer-events: none; }
.glass-select { background: #1e293b; color: #f8fafc; border: 1px solid #334155; padding: 8px 16px 8px 36px; border-radius: 10px; font-size: 13px; font-weight: 600; outline: none; cursor: pointer; transition: all 0.2s ease; min-width: 140px; -webkit-appearance: none; }
.glass-select:hover { border-color: #3b82f6; background: #25334c; }

.refresh-btn { display: inline-flex; align-items: center; gap: 8px; padding: 10px 20px; background: #3b82f6; color: #ffffff; border-radius: 10px; cursor: pointer; font-size: 13px; font-weight: 600; transition: all 0.2s ease; border: none; box-shadow: 0 0 15px rgba(59, 130, 246, 0.2); }
.refresh-btn:hover { background: #2563eb; }
.refresh-btn:disabled { opacity: 0.5; cursor: not-allowed; }
.spinning { animation: spin 1.2s linear infinite; }

.optimization-hint { display: flex; align-items: center; gap: 6px; font-size: 11px; color: #94a3b8; margin-top: 4px; }
.hint-icon { color: #f59e0b; }

/* Loading State */
.loading-state { text-align: center; padding: 60px 40px; }
.spinner-wrapper { display: flex; align-items: center; justify-content: center; width: 60px; height: 60px; border-radius: 50%; background: rgba(244, 63, 94, 0.08); margin: 0 auto 20px; }
.spinner { color: #f43f5e; animation: spin 1.5s linear infinite; }
.loading-state h3 { font-size: 16px; font-weight: 700; color: #ffffff; margin-bottom: 6px; }
.loading-state p { font-size: 13px; color: #9ca3af; }

/* KPIs */
.kpi-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }

/* Main Grid Layout */
.main-grid { display: grid; grid-template-columns: 7fr 5fr; gap: 20px; min-height: 500px; }
.map-chart-column { display: flex; flex-direction: column; gap: 20px; }

/* Chart Panel */
.chart-panel { padding: 22px; }
.chart-header { display: flex; align-items: center; gap: 8px; margin-bottom: 16px; }
.chart-icon { color: #8b5cf6; }
.chart-header h3 { font-size: 14px; font-weight: 700; color: #ffffff; margin: 0; }
.chart-wrapper { height: 160px; position: relative; }

/* Map Wrapper */
.map-wrapper :deep(.map-container) { padding: 0; border: none; background: transparent; backdrop-filter: none; box-shadow: none; }
.map-wrapper :deep(.map) { height: 380px; }

/* Feed Column */
.feed-column { padding: 22px; display: flex; flex-direction: column; gap: 16px; height: 580px; }
.feed-header { display: flex; flex-direction: column; gap: 10px; }
.feed-header h3 { font-size: 14px; font-weight: 700; color: #ffffff; margin: 0; }
.search-input { background: rgba(30, 41, 59, 0.7); border: 1px solid #334155; border-radius: 8px; padding: 8px 12px; color: #f8fafc; font-size: 12px; outline: none; transition: border-color 0.2s ease; }
.search-input:focus { border-color: #3b82f6; }

.feed-list { overflow-y: auto; display: flex; flex-direction: column; gap: 10px; flex: 1; padding-right: 4px; }

.eq-item-card { display: flex; align-items: center; gap: 12px; padding: 12px 14px; background: rgba(30, 41, 59, 0.4); border: 1px solid rgba(255, 255, 255, 0.04); border-radius: 12px; cursor: pointer; transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1); }
.eq-item-card:hover { background: rgba(30, 41, 59, 0.75); border-color: rgba(255, 255, 255, 0.08); transform: translateX(2px); }
.selected-eq { background: rgba(59, 130, 246, 0.08); border-color: rgba(59, 130, 246, 0.25); box-shadow: 0 0 12px rgba(59, 130, 246, 0.05); }

.eq-mag-badge { width: 44px; height: 32px; display: flex; align-items: center; justify-content: center; border-radius: 8px; color: #ffffff; font-size: 12px; font-weight: 700; flex-shrink: 0; box-shadow: 0 2px 8px rgba(0,0,0,0.15); }
.eq-details { flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 4px; }
.eq-place { font-size: 12px; font-weight: 600; color: #ffffff; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.eq-meta { display: flex; align-items: center; gap: 6px; font-size: 10px; color: #94a3b8; font-weight: 500; }
.meta-dot { color: #475569; }

.arrow-icon { color: #475569; margin-left: auto; transition: transform 0.2s ease; }
.eq-item-card:hover .arrow-icon { transform: translateX(2px); color: #94a3b8; }

.empty-feed { text-align: center; padding: 40px 10px; color: #6b7280; font-size: 12px; }

/* Custom Scrollbar */
.custom-scrollbar::-webkit-scrollbar { width: 6px; }
.custom-scrollbar::-webkit-scrollbar-track { background: rgba(255, 255, 255, 0.02); }
.custom-scrollbar::-webkit-scrollbar-thumb { background: rgba(255, 255, 255, 0.1); border-radius: 4px; }
.custom-scrollbar::-webkit-scrollbar-thumb:hover { background: rgba(255, 255, 255, 0.2); }

@keyframes spin { to { transform: rotate(360deg); } }

@media (max-width: 900px) {
  .main-grid { grid-template-columns: 1fr; }
  .feed-column { height: 400px; }
  .kpi-grid { grid-template-columns: 1fr 1fr; }
}

@media (max-width: 600px) {
  .kpi-grid { grid-template-columns: 1fr; }
  .filters-row { flex-direction: column; align-items: stretch; gap: 12px; }
  .glass-select { width: 100%; }
}
</style>
