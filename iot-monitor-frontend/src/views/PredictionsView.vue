<template>
  <div class="predictions">
    <div class="pred-header">
      <div class="title-group">
        <Sparkles :size="24" class="header-icon" />
        <h1>Predicciones Inteligentes — {{ selectedDepartment.name }}</h1>
      </div>
      <button class="refresh-btn" @click="fetchPredictions" :disabled="loading">
        <RefreshCw :size="14" :class="{ spinning: loading }" />
        <span>{{ loading ? 'Calculando...' : 'Actualizar Predicciones' }}</span>
      </button>
    </div>

    <!-- Loading state -->
    <div v-if="loading" class="loading-ml glass-panel">
      <div class="spinner-wrapper">
        <RefreshCw :size="32" class="spinner" />
      </div>
      <h3>Ejecutando Modelos de Machine Learning...</h3>
      <p>Procesando regresiones climáticas y análisis sismológico en tiempo real.</p>
    </div>

    <!-- Error state -->
    <ErrorMessage v-else-if="error" :message="error" />

    <!-- Predictions -->
    <template v-else-if="predictions">

      <!-- Top Section: Risk & Seismic Predictions -->
      <div class="top-predictions-grid">
        <!-- Risk Gauge -->
        <div class="risk-section glass-panel">
          <RiskGauge :level="predictions.riskLevel" :score="predictions.riskScore" />
          <div class="risk-info">
            <h2>Riesgo Ambiental: <span :class="riskClass">{{ predictions.riskLevel }}</span></h2>
            <p class="risk-score-text">Índice: <strong>{{ (predictions.riskScore * 100).toFixed(1) }}%</strong></p>
            <p class="risk-desc-text">Este indicador consolida lecturas en tiempo real de calidad de aire (PM2.5, PM10) y clima local.</p>
            <div class="risk-time">Generado: {{ formatDateTime(predictions.generatedAt) }}</div>
          </div>
        </div>

        <!-- Seismic Prediction Panel -->
        <div class="seismic-prediction-panel glass-panel">
          <div class="panel-header">
            <Activity :size="20" class="seismic-alert-icon" />
            <h2>Predicción Sísmica Nacional (USGS)</h2>
          </div>
          <div class="seismic-pred-content" v-if="predictions.predictedEarthquakeEpicenter">
            <div class="epicenter-badge-row">
              <div class="epicenter-detail">
                <span class="label-sub">Epicentro Probable</span>
                <span class="value-highlight">{{ predictions.predictedEarthquakeEpicenter }}</span>
              </div>
              <div class="magnitude-detail">
                <span class="label-sub">Magnitud Est.</span>
                <span class="value-highlight-mag">M {{ predictions.predictedEarthquakeMagnitude?.toFixed(1) }}</span>
              </div>
            </div>
            <div class="seismic-justification">
              <strong>Análisis ML Geográfico:</strong> {{ predictions.predictionJustification }}
            </div>
            <div class="timeframe-alert">
              <span class="alert-pulse"></span>
              <span>Ventana de Alerta: <strong>{{ predictions.predictedEarthquakeTimeFrame }}</strong></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 5 Prediction Cards -->
      <div class="pred-grid">
        <PredictionCard
          label="Riesgo Ambiental"
          :value="predictions.riskLevel"
          :icon="ShieldAlert"
          color="red"
          :badge="predictions.riskLevel"
          :show-bar="true"
          :bar-percent="predictions.riskScore * 100"
          :description="`Score: ${(predictions.riskScore * 100).toFixed(1)}% — clima y aire en tiempo real`"
        />

        <PredictionCard
          label="Pico de Contaminación"
          :value="predictions.pollutionPeakValue?.toFixed(1)"
          unit="µg/m³"
          :icon="Flame"
          color="orange"
          :badge="'~' + predictions.pollutionPeakHour"
          :description="`Máximo PM2.5 estimado hoy a las ${predictions.pollutionPeakHour} — Red LSTM`"
        />

        <PredictionCard
          label="Desvío Climático"
          :value="(predictions.anomalyProbability * 100).toFixed(0)"
          unit="%"
          :icon="AlertTriangle"
          color="purple"
          :show-bar="true"
          :bar-percent="predictions.anomalyProbability * 100"
          :description="`Probabilidad de anomalía térmica local — Isolation Forest`"
        />

        <PredictionCard
          label="Sismicidad Local"
          :value="(predictions.earthquakeProbability * 100).toFixed(1)"
          unit="%"
          :icon="Activity"
          color="red"
          :show-bar="true"
          :bar-percent="predictions.earthquakeProbability * 100"
          :description="`Probabilidad de sismo en ${selectedDepartment.name} en base a sismicidad de 30 días`"
        />

        <PredictionCard
          label="Pronóstico Climático (6h)"
          :value="predictions.forecastTemperature?.toFixed(1)"
          unit="°C"
          :icon="CloudSun"
          color="green"
          :badge="predictions.forecastCondition"
          :description="`Humedad estimada: ${predictions.forecastHumidity?.toFixed(0)}% — Modelo predictivo local`"
        />
      </div>

    </template>
  </div>
</template>

<script setup>
import { computed }       from 'vue'
import { usePredictions } from '../composables/usePredictions'
import { useDepartment }  from '../composables/useDepartment'
import PredictionCard     from '../components/PredictionCard.vue'
import RiskGauge          from '../components/RiskGauge.vue'
import ErrorMessage       from '../components/ErrorMessage.vue'
import { Sparkles, RefreshCw, ShieldAlert, Flame, AlertTriangle, Activity, CloudSun } from '@lucide/vue'

const { selectedDepartment } = useDepartment()
const { predictions, loading, error, fetchPredictions } = usePredictions()

const riskClass = computed(() => ({
  LOW:      'risk-low',
  MEDIUM:   'risk-medium',
  HIGH:     'risk-high',
  CRITICAL: 'risk-critical'
}[predictions.value?.riskLevel] || ''))

function formatDateTime(isoString) {
  if (!isoString) return ''
  try {
    return new Date(isoString).toLocaleString('es-PE')
  } catch {
    return isoString
  }
}
</script>

<style scoped>
.predictions       { max-width: 1200px; margin: 0 auto; padding: 28px; }
.pred-header       { display: flex; justify-content: space-between;
                      align-items: center; margin-bottom: 28px; flex-wrap: wrap; gap: 12px; }
.title-group        { display: flex; align-items: center; gap: 10px; }
.header-icon        { color: #8b5cf6; }
.pred-header h1    { font-size: 22px; font-weight: 800; color: #ffffff; margin: 0; }

.refresh-btn       { display: inline-flex; align-items: center; gap: 8px;
                     padding: 10px 20px; background: #3b82f6; color: #ffffff;
                     border-radius: 10px; cursor: pointer; font-size: 13px;
                     font-weight: 600; transition: all 0.2s ease;
                     box-shadow: 0 0 15px rgba(59, 130, 246, 0.2); }
.refresh-btn:hover { background: #2563eb; }
.refresh-btn:disabled { opacity: 0.5; cursor: not-allowed; }

.spinning          { animation: spin 1.2s linear infinite; }

.loading-ml        { text-align: center; padding: 60px 40px; margin-bottom: 28px; }
.spinner-wrapper   { display: flex; align-items: center; justify-content: center;
                     width: 60px; height: 60px; border-radius: 50%;
                     background: rgba(139, 92, 246, 0.08); margin: 0 auto 20px; }
.spinner           { color: #8b5cf6; animation: spin 1.5s linear infinite; }
.loading-ml h3     { font-size: 16px; font-weight: 700; color: #ffffff; margin-bottom: 6px; }
.loading-ml p      { font-size: 13px; color: #9ca3af; }

.top-predictions-grid { display: grid; grid-template-columns: 1.1fr 0.9fr; gap: 20px; margin-bottom: 28px; }

.risk-section      { display: flex; align-items: center; gap: 24px; padding: 24px; margin-bottom: 0; height: 100%; }
.risk-info         { display: flex; flex-direction: column; gap: 8px; }
.risk-info h2      { font-size: 18px; font-weight: 700; color: #ffffff; }
.risk-low          { color: #10b981; }
.risk-medium       { color: #f59e0b; }
.risk-high         { color: #f43f5e; }
.risk-critical     { color: #e11d48; text-shadow: 0 0 10px rgba(225, 29, 72, 0.3); }

.risk-score-text   { font-size: 14px; color: #ffffff; }
.risk-desc-text    { font-size: 13px; color: #9ca3af; line-height: 1.6; max-width: 550px; }
.risk-time         { font-size: 11px; color: #6b7280; font-weight: 500; margin-top: 4px; }

.seismic-prediction-panel { padding: 24px; display: flex; flex-direction: column; gap: 14px; border: 1px solid rgba(239, 68, 68, 0.15); box-shadow: 0 0 20px rgba(239, 68, 68, 0.05); height: 100%; justify-content: space-between; }
.panel-header { display: flex; align-items: center; gap: 10px; border-bottom: 1px solid rgba(255, 255, 255, 0.06); padding-bottom: 10px; }
.panel-header h2 { font-size: 15px; font-weight: 800; color: #ffffff; margin: 0; }
.seismic-alert-icon { color: #f43f5e; animation: pulse 2s infinite; }
.seismic-pred-content { display: flex; flex-direction: column; gap: 12px; }
.epicenter-badge-row { display: flex; justify-content: space-between; align-items: center; background: rgba(255, 255, 255, 0.02); padding: 12px; border-radius: 12px; border: 1px solid rgba(255, 255, 255, 0.04); }
.epicenter-detail, .magnitude-detail { display: flex; flex-direction: column; gap: 2px; }
.label-sub { font-size: 10px; color: #9ca3af; font-weight: 600; text-transform: uppercase; letter-spacing: 0.05em; }
.value-highlight { font-size: 16px; font-weight: 800; color: #ffffff; }
.value-highlight-mag { font-size: 18px; font-weight: 800; color: #f43f5e; text-shadow: 0 0 8px rgba(244, 63, 94, 0.2); }
.seismic-justification { font-size: 12px; color: #9ca3af; line-height: 1.5; background: rgba(239, 68, 68, 0.02); border-left: 3px solid #f43f5e; padding: 8px 12px; border-radius: 0 8px 8px 0; }
.timeframe-alert { display: flex; align-items: center; gap: 8px; font-size: 12px; color: #ffffff; font-weight: 600; }
.alert-pulse { width: 8px; height: 8px; background-color: #f43f5e; border-radius: 50%; box-shadow: 0 0 0 0 rgba(244, 63, 94, 0.7); animation: pulse-red 1.5s infinite; }

.pred-grid         { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }

@keyframes spin    { to { transform: rotate(360deg); } }
@keyframes pulse   { 0%, 100% { opacity: 1; } 50% { opacity: 0.5; } }
@keyframes pulse-red {
  0% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(244, 63, 94, 0.7); }
  70% { transform: scale(1); box-shadow: 0 0 0 8px rgba(244, 63, 94, 0); }
  100% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(244, 63, 94, 0); }
}

@media (max-width: 900px) {
  .top-predictions-grid { grid-template-columns: 1fr; gap: 16px; }
  .pred-grid { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 600px) {
  .pred-grid     { grid-template-columns: 1fr; }
  .risk-section  { flex-direction: column; text-align: center; align-items: center; gap: 20px; }
  .risk-desc-text { margin: 0 auto; }
}
</style>
