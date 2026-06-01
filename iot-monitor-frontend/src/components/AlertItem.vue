<template>
  <div class="alert-item" :class="`alert-${alert.severity.toLowerCase()}`">
    <div class="alert-left">
      <div class="alert-icon-wrapper">
        <component :is="alertIcon" :size="18" class="alert-icon-svg" />
      </div>
      <div class="alert-info">
        <div class="alert-device">{{ friendlyDeviceName }}</div>
        <div class="alert-msg">{{ alert.message }}</div>
        <div class="alert-time">{{ formattedTime }}</div>
      </div>
    </div>
    <div class="alert-right">
      <AlertBadge :severity="alert.severity" />
      <div class="alert-score">Score: {{ alert.anomalyScore?.toFixed(3) }}</div>
      <button class="resolve-btn" @click="$emit('resolve')">
        <Check :size="12" />
        <span>Resolver</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed }  from 'vue'
import AlertBadge    from './AlertBadge.vue'
import { AlertTriangle, AlertCircle, Info, CheckCircle, Check } from '@lucide/vue'

const props = defineProps({ alert: { type: Object, required: true } })
defineEmits(['resolve'])

const alertIcon = computed(() => ({
  CRITICAL: AlertTriangle,
  HIGH:     AlertCircle,
  LOW:      Info,
  NORMAL:   CheckCircle
}[props.alert.severity] || Info))

const friendlyDeviceName = computed(() => {
  const id = props.alert.deviceId || ''
  if (id.endsWith('-TEMP')) {
    return `Temperatura Climatológica — ${props.alert.city}`
  }
  if (id.endsWith('-AQI')) {
    return `Calidad del Aire (AQI) — ${props.alert.city}`
  }
  return id
})

const formattedTime = computed(() =>
  new Date(props.alert.timestamp).toLocaleString('es-PE'))
</script>

<style scoped>
.alert-item          { display: flex; justify-content: space-between; align-items: center;
                       padding: 16px; border-radius: 12px; margin-bottom: 12px;
                       border-left: 4px solid; background: rgba(17, 24, 39, 0.4);
                       border: 1px solid rgba(255, 255, 255, 0.04);
                       transition: all 0.2s ease; }
.alert-item:hover    { border-color: rgba(255, 255, 255, 0.1); background: rgba(17, 24, 39, 0.6); }

.alert-critical      { border-left: 4px solid #f43f5e; }
.alert-critical .alert-icon-svg { color: #f43f5e; }

.alert-high          { border-left: 4px solid #f59e0b; }
.alert-high .alert-icon-svg { color: #f59e0b; }

.alert-low           { border-left: 4px solid #3b82f6; }
.alert-low .alert-icon-svg { color: #3b82f6; }

.alert-normal        { border-left: 4px solid #10b981; }
.alert-normal .alert-icon-svg { color: #10b981; }

.alert-left          { display: flex; gap: 12px; align-items: center; }
.alert-icon-wrapper  { display: flex; align-items: center; justify-content: center;
                       width: 32px; height: 32px; border-radius: 8px;
                       background: rgba(255, 255, 255, 0.03); }

.alert-device        { font-weight: 700; font-size: 13px; color: #ffffff; }
.alert-msg           { font-size: 12px; color: #9ca3af; margin-top: 3px; }
.alert-time          { font-size: 11px; color: #6b7280; margin-top: 3px; }

.alert-right         { display: flex; flex-direction: column; align-items: flex-end; gap: 6px; }
.alert-score         { font-size: 11px; color: #9ca3af; font-weight: 500; }
.resolve-btn         { padding: 5px 12px; font-size: 11px; border-radius: 6px;
                       border: 1px solid rgba(255, 255, 255, 0.1); background: rgba(255, 255, 255, 0.05);
                       color: #f3f4f6; display: flex; align-items: center; gap: 4px;
                       font-weight: 600; transition: all 0.2s; }
.resolve-btn:hover   { background: rgba(16, 185, 129, 0.1); border-color: rgba(16, 185, 129, 0.3); color: #10b981; }
</style>

