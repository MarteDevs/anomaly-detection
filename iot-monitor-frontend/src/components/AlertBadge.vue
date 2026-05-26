<template>
  <span class="badge" :class="badgeClass">{{ label }}</span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  severity: { type: String, default: 'NORMAL' }
})

const config = {
  CRITICAL: { class: 'badge-critical', label: '🔴 CRITICAL' },
  HIGH:     { class: 'badge-high',     label: '🟠 HIGH' },
  LOW:      { class: 'badge-low',      label: '🟡 LOW' },
  NORMAL:   { class: 'badge-normal',   label: '🟢 NORMAL' },
  ACTIVE:   { class: 'badge-normal',   label: '🟢 ACTIVE' },
  ONLINE:   { class: 'badge-normal',   label: '🟢 ONLINE' },
  OFFLINE:  { class: 'badge-critical', label: '🔴 OFFLINE' },
  NO_DATA:  { class: 'badge-low',      label: '⚪ NO DATA' }
}

const badgeClass = computed(() => config[props.severity]?.class || 'badge-normal')
const label      = computed(() => config[props.severity]?.label || props.severity)
</script>

<style scoped>
.badge          { font-size: 10px; font-weight: 600; padding: 3px 10px;
                  border-radius: 20px; white-space: nowrap; }
.badge-critical { background: #fef2f2; color: #dc2626; }
.badge-high     { background: #fff7ed; color: #d97706; }
.badge-low      { background: #fefce8; color: #ca8a04; }
.badge-normal   { background: #f0fdf4; color: #16a34a; }
</style>
