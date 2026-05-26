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
      <span class="sensor-type">
        <component :is="sensorIcon" :size="14" class="sensor-type-icon" />
        {{ sensorLabel }}
      </span>
      <span class="trend" :class="trendClass">
        <component :is="trendIcon" :size="14" class="trend-icon" />
        {{ trendLabel }}
      </span>
    </div>

    <div class="card-footer">
      Actualizado: {{ formattedTime }}
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import AlertBadge   from './AlertBadge.vue'
import { Thermometer, Wind, Droplets, TrendingUp, TrendingDown, MoveRight } from '@lucide/vue'

const props = defineProps({
  device: { type: Object, required: true }
})

const statusClass = computed(() => ({
  'status-active':  props.device.status === 'ACTIVE',
  'status-warning': props.device.status === 'WARNING',
  'status-offline': props.device.status === 'OFFLINE' || props.device.status === 'NO_DATA'
}))

const trendClass = computed(() => ({
  'trend-up':     props.device.trend === 'RISING',
  'trend-down':   props.device.trend === 'FALLING',
  'trend-stable': props.device.trend === 'STABLE'
}))

const sensorIcon = computed(() => ({
  TEMPERATURE: Thermometer,
  AIR_QUALITY: Wind,
  HUMIDITY:    Droplets
}[props.device.sensorType] || Thermometer))

const sensorLabel = computed(() => ({
  TEMPERATURE: 'Temperatura',
  AIR_QUALITY: 'Calidad de Aire',
  HUMIDITY:    'Humedad'
}[props.device.sensorType] || props.device.sensorType))

const trendIcon = computed(() => ({
  RISING:  TrendingUp,
  FALLING: TrendingDown,
  STABLE:  MoveRight
}[props.device.trend] || MoveRight))

const trendLabel = computed(() => ({
  RISING:  'Subiendo',
  FALLING: 'Bajando',
  STABLE:  'Estable'
}[props.device.trend] || 'Estable'))

const formattedTime = computed(() => {
  if (!props.device.lastUpdated) return '—'
  return new Date(props.device.lastUpdated).toLocaleTimeString('es-PE')
})
</script>

<style scoped>
.device-card     { background: rgba(17, 24, 39, 0.5);
                   backdrop-filter: blur(16px);
                   -webkit-backdrop-filter: blur(16px);
                   border: 1px solid rgba(255, 255, 255, 0.06);
                   border-radius: 16px; padding: 20px;
                   transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); }
.device-card:hover { transform: translateY(-4px);
                     box-shadow: 0 10px 25px rgba(0,0,0,0.3); }

.status-active   { border-left: 4px solid #10b981; }
.status-warning  { border-left: 4px solid #f59e0b; }
.status-offline  { border-left: 4px solid #f43f5e; }

.card-header     { display: flex; justify-content: space-between;
                   align-items: center; margin-bottom: 14px; }
.device-id       { font-weight: 700; font-size: 13px; color: #9ca3af;
                   letter-spacing: -0.01em; }
.card-value      { display: flex; align-items: baseline; gap: 6px;
                   margin-bottom: 12px; }
.value           { font-size: 34px; font-weight: 800; color: #ffffff;
                   letter-spacing: -0.02em; }
.unit            { font-size: 14px; color: #9ca3af; font-weight: 500; }

.card-meta       { display: flex; justify-content: space-between;
                   font-size: 12px; color: #9ca3af; }
.sensor-type     { display: flex; align-items: center; gap: 6px; font-weight: 500; }
.sensor-type-icon { color: #9ca3af; }

.trend           { display: flex; align-items: center; gap: 4px; }
.trend-up        { color: #f43f5e; font-weight: 600; }
.trend-down      { color: #3b82f6; font-weight: 600; }
.trend-stable    { color: #10b981; font-weight: 600; }

.card-footer     { font-size: 11px; color: #6b7280; margin-top: 12px;
                   padding-top: 10px; border-top: 1px solid rgba(255, 255, 255, 0.06); }
</style>

