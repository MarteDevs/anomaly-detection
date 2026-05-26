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
      <span class="sensor-type">{{ sensorLabel }}</span>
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
  'status-active':  props.device.status === 'ACTIVE',
  'status-warning': props.device.status === 'WARNING',
  'status-offline': props.device.status === 'OFFLINE' || props.device.status === 'NO_DATA'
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

const sensorLabel = computed(() => ({
  TEMPERATURE: '🌡️ Temperatura',
  AIR_QUALITY: '💨 Calidad de aire',
  HUMIDITY:    '💧 Humedad'
}[props.device.sensorType] || props.device.sensorType))

const formattedTime = computed(() => {
  if (!props.device.lastUpdated) return '—'
  return new Date(props.device.lastUpdated).toLocaleTimeString('es-PE')
})
</script>

<style scoped>
.device-card     { background: white; border: 1px solid #e2e8f0;
                   border-radius: 14px; padding: 22px;
                   transition: all 0.25s ease; }
.device-card:hover { box-shadow: 0 8px 25px rgba(0,0,0,0.08);
                     transform: translateY(-2px); }
.status-active   { border-left: 4px solid #22c55e; }
.status-warning  { border-left: 4px solid #f59e0b; }
.status-offline  { border-left: 4px solid #ef4444; }
.card-header     { display: flex; justify-content: space-between;
                   align-items: center; margin-bottom: 14px; }
.device-id       { font-weight: 700; font-size: 13px; color: #334155;
                   letter-spacing: -0.01em; }
.card-value      { display: flex; align-items: baseline; gap: 6px;
                   margin-bottom: 10px; }
.value           { font-size: 38px; font-weight: 800; color: #0f172a;
                   letter-spacing: -0.03em; }
.unit            { font-size: 15px; color: #64748b; font-weight: 500; }
.card-meta       { display: flex; justify-content: space-between;
                   font-size: 12px; color: #64748b; }
.sensor-type     { font-weight: 500; }
.trend-up        { color: #ef4444; font-weight: 600; }
.trend-down      { color: #3b82f6; font-weight: 600; }
.trend-stable    { color: #22c55e; font-weight: 600; }
.card-footer     { font-size: 11px; color: #94a3b8; margin-top: 12px;
                   padding-top: 10px; border-top: 1px solid #f1f5f9; }
</style>
