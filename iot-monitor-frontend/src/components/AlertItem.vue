<template>
  <div class="alert-item" :class="`alert-${alert.severity.toLowerCase()}`">
    <div class="alert-left">
      <span class="alert-icon">{{ icon }}</span>
      <div class="alert-info">
        <div class="alert-device">{{ alert.deviceId }}</div>
        <div class="alert-msg">{{ alert.message }}</div>
        <div class="alert-time">{{ formattedTime }}</div>
      </div>
    </div>
    <div class="alert-right">
      <AlertBadge :severity="alert.severity" />
      <div class="alert-score">Score: {{ alert.anomalyScore?.toFixed(3) }}</div>
      <button class="resolve-btn" @click="$emit('resolve')">✓ Resolver</button>
    </div>
  </div>
</template>

<script setup>
import { computed }  from 'vue'
import AlertBadge    from './AlertBadge.vue'

const props = defineProps({ alert: { type: Object, required: true } })
defineEmits(['resolve'])

const icon = computed(() => ({
  CRITICAL: '🔴', HIGH: '🟠', LOW: '🟡', NORMAL: '🟢'
}[props.alert.severity] || '⚪'))

const formattedTime = computed(() =>
  new Date(props.alert.timestamp).toLocaleString('es-PE'))
</script>

<style scoped>
.alert-item          { display: flex; justify-content: space-between; align-items: center;
                       padding: 16px; border-radius: 10px; margin-bottom: 8px;
                       border-left: 4px solid; transition: all 0.2s; }
.alert-item:hover    { box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.alert-critical      { background: #fef2f2; border-color: #dc2626; }
.alert-high          { background: #fff7ed; border-color: #d97706; }
.alert-low           { background: #fefce8; border-color: #ca8a04; }
.alert-left          { display: flex; gap: 12px; align-items: flex-start; }
.alert-icon          { font-size: 20px; }
.alert-device        { font-weight: 700; font-size: 13px; color: #1e293b; }
.alert-msg           { font-size: 12px; color: #475569; margin-top: 3px; }
.alert-time          { font-size: 11px; color: #94a3b8; margin-top: 3px; }
.alert-right         { display: flex; flex-direction: column; align-items: flex-end; gap: 6px; }
.alert-score         { font-size: 11px; color: #64748b; font-weight: 500; }
.resolve-btn         { padding: 5px 12px; font-size: 11px; border-radius: 6px;
                       border: 1px solid #d1d5db; background: white; cursor: pointer;
                       font-weight: 500; transition: all 0.2s; }
.resolve-btn:hover   { background: #f1f5f9; border-color: #94a3b8; }
</style>
