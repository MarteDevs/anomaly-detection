<template>
  <div class="predictions">
    <div class="pred-header">
      <div>
        <h1>🔮 Predicciones ML</h1>
        <p v-if="lastUpdated">Actualizado: {{ lastUpdated }}</p>
      </div>
      <button class="refresh-btn" @click="fetchPredictions" :disabled="loading">
        {{ loading ? '⏳ Calculando...' : '🔄 Actualizar predicciones' }}
      </button>
    </div>

    <!-- Loading state -->
    <div v-if="loading" class="loading-ml">
      <div class="spinner"></div>
      <p>Los modelos ML están calculando predicciones...</p>
      <small>Isolation Forest, LSTM, Regresión — puede tardar unos segundos</small>
    </div>

    <!-- Error state -->
    <ErrorMessage v-else-if="error" :message="error" />

    <!-- Predictions -->
    <template v-else-if="predictions">

      <!-- Risk Gauge -->
      <div class="risk-section">
        <RiskGauge :level="predictions.riskLevel" :score="predictions.riskScore" />
        <div class="risk-info">
          <h2>Nivel de riesgo ambiental: <span :class="riskClass">{{ predictions.riskLevel }}</span></h2>
          <p>Score del modelo: {{ (predictions.riskScore * 100).toFixed(1) }}%</p>
          <p>Generado: {{ new Date(predictions.generatedAt).toLocaleString('es-PE') }}</p>
        </div>
      </div>

      <!-- 5 Prediction Cards -->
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
import { computed }       from 'vue'
import { usePredictions } from '../composables/usePredictions'
import PredictionCard     from '../components/PredictionCard.vue'
import RiskGauge          from '../components/RiskGauge.vue'
import ErrorMessage       from '../components/ErrorMessage.vue'

const { predictions, loading, error, lastUpdated, fetchPredictions } = usePredictions()

const riskClass = computed(() => ({
  LOW:      'risk-low',
  MEDIUM:   'risk-medium',
  HIGH:     'risk-high',
  CRITICAL: 'risk-critical'
}[predictions.value?.riskLevel] || ''))
</script>

<style scoped>
.predictions       { max-width: 1200px; margin: 0 auto; padding: 28px; }
.pred-header       { display: flex; justify-content: space-between;
                     align-items: flex-start; margin-bottom: 28px; }
.pred-header h1    { font-size: 22px; font-weight: 800; color: #0f172a; }
.pred-header p     { font-size: 13px; color: #64748b; margin-top: 4px; }
.refresh-btn       { padding: 10px 22px; background: #0f172a; color: white;
                     border: none; border-radius: 10px; cursor: pointer;
                     font-size: 13px; font-weight: 600; transition: all 0.2s; }
.refresh-btn:hover { background: #1e293b; }
.refresh-btn:disabled { opacity: 0.5; cursor: not-allowed; }

.loading-ml        { text-align: center; padding: 60px; color: #64748b; }
.spinner           { width: 44px; height: 44px; border: 3px solid #e2e8f0;
                     border-top-color: #8b5cf6; border-radius: 50%;
                     animation: spin 0.7s linear infinite; margin: 0 auto 18px; }
@keyframes spin    { to { transform: rotate(360deg); } }

.risk-section      { display: flex; align-items: center; gap: 36px;
                     background: white; border-radius: 16px; padding: 28px;
                     border: 1px solid #e2e8f0; margin-bottom: 28px; }
.risk-info h2      { font-size: 18px; font-weight: 700; color: #1e293b; }
.risk-low          { color: #22c55e; }
.risk-medium       { color: #f59e0b; }
.risk-high         { color: #f97316; }
.risk-critical     { color: #dc2626; }
.risk-info p       { color: #64748b; font-size: 14px; margin-top: 6px; }

.pred-grid         { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
@media (max-width: 900px) { .pred-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 600px) {
  .pred-grid     { grid-template-columns: 1fr; }
  .risk-section  { flex-direction: column; }
}
</style>
