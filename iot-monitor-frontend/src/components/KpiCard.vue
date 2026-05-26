<template>
  <div class="kpi-card" :class="colorClass">
    <div class="kpi-icon">{{ icon }}</div>
    <div class="kpi-value">{{ value }}</div>
    <div class="kpi-label">{{ label }}</div>
    <div class="kpi-sub" v-if="sub">{{ sub }}</div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label:  { type: String, required: true },
  value:  { type: [String, Number], required: true },
  icon:   { type: String, default: '📊' },
  sub:    { type: String, default: '' },
  color:  { type: String, default: 'blue' }
})

const colorClass = computed(() => `kpi-${props.color}`)
</script>

<style scoped>
.kpi-card       { border-radius: 14px; padding: 22px; color: white;
                  transition: transform 0.2s ease; }
.kpi-card:hover { transform: translateY(-2px); }
.kpi-icon       { font-size: 26px; margin-bottom: 10px; }
.kpi-value      { font-size: 34px; font-weight: 800; line-height: 1;
                  letter-spacing: -0.03em; }
.kpi-label      { font-size: 12px; opacity: 0.85; margin-top: 8px;
                  font-weight: 500; text-transform: uppercase;
                  letter-spacing: 0.04em; }
.kpi-sub        { font-size: 11px; opacity: 0.65; margin-top: 4px; }
.kpi-blue       { background: linear-gradient(135deg, #3b82f6, #1d4ed8); }
.kpi-green      { background: linear-gradient(135deg, #22c55e, #15803d); }
.kpi-red        { background: linear-gradient(135deg, #ef4444, #b91c1c); }
.kpi-amber      { background: linear-gradient(135deg, #f59e0b, #b45309); }
.kpi-purple     { background: linear-gradient(135deg, #8b5cf6, #6d28d9); }
</style>
