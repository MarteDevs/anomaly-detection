<template>
  <span class="badge" :class="badgeClass">
    <span class="status-dot"></span>
    {{ label }}
  </span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  severity: { type: String, default: 'NORMAL' }
})

const config = {
  CRITICAL: { class: 'badge-critical', label: 'CRITICAL' },
  HIGH:     { class: 'badge-high',     label: 'HIGH' },
  LOW:      { class: 'badge-low',      label: 'LOW' },
  NORMAL:   { class: 'badge-normal',   label: 'NORMAL' },
  ACTIVE:   { class: 'badge-normal',   label: 'ACTIVE' },
  ONLINE:   { class: 'badge-normal',   label: 'ONLINE' },
  OFFLINE:  { class: 'badge-critical', label: 'OFFLINE' },
  NO_DATA:  { class: 'badge-low',      label: 'SIN DATOS' }
}

const badgeClass = computed(() => config[props.severity]?.class || 'badge-normal')
const label      = computed(() => config[props.severity]?.label || props.severity)
</script>

<style scoped>
.badge          { font-size: 10px; font-weight: 700; padding: 4px 10px;
                  border-radius: 20px; white-space: nowrap;
                  display: inline-flex; align-items: center; gap: 6px; }
.status-dot     { width: 6px; height: 6px; border-radius: 50%; background: currentColor; }

.badge-critical { background: rgba(244, 63, 94, 0.1); color: #f43f5e; border: 1px solid rgba(244, 63, 94, 0.2); }
.badge-critical .status-dot { animation: pulse 1.5s infinite; }

.badge-high     { background: rgba(245, 158, 11, 0.1); color: #f59e0b; border: 1px solid rgba(245, 158, 11, 0.2); }

.badge-low      { background: rgba(59, 130, 246, 0.1); color: #3b82f6; border: 1px solid rgba(59, 130, 246, 0.2); }

.badge-normal   { background: rgba(16, 185, 129, 0.1); color: #10b981; border: 1px solid rgba(16, 185, 129, 0.2); }

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50%      { opacity: 0.3; transform: scale(1.2); }
}
</style>

