<template>
  <div class="gauge-wrap">
    <svg viewBox="0 0 200 120" class="gauge-svg">
      <!-- Background arc -->
      <path d="M 20 100 A 80 80 0 0 1 180 100" fill="none" stroke="#e2e8f0" stroke-width="14"
            stroke-linecap="round"/>
      <!-- Progress arc -->
      <path :d="arcPath" fill="none" :stroke="arcColor" stroke-width="14"
            stroke-linecap="round" class="arc-progress"/>
      <!-- Level text -->
      <text x="100" y="82" text-anchor="middle" class="gauge-level" :fill="arcColor">
        {{ level }}
      </text>
      <text x="100" y="100" text-anchor="middle" class="gauge-score" fill="#64748b">
        {{ (score * 100).toFixed(0) }}%
      </text>
      <text x="100" y="114" text-anchor="middle" class="gauge-sub">
        Nivel de riesgo
      </text>
    </svg>
    <div class="gauge-labels">
      <span>LOW</span><span>MED</span><span>HIGH</span><span>CRIT</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  level: { type: String, default: 'LOW' },
  score: { type: Number, default: 0 }
})

const LEVELS = { LOW: 0.15, MEDIUM: 0.42, HIGH: 0.70, CRITICAL: 0.95 }
const COLORS = { LOW: '#22c55e', MEDIUM: '#f59e0b', HIGH: '#f97316', CRITICAL: '#dc2626' }

const arcColor = computed(() => COLORS[props.level] || '#22c55e')

const arcPath = computed(() => {
  const percent = LEVELS[props.level] || 0.15
  const angle   = -180 + (percent * 180)
  const rad     = (angle * Math.PI) / 180
  const x       = 100 + 80 * Math.cos(rad)
  const y       = 100 + 80 * Math.sin(rad)
  return `M 20 100 A 80 80 0 0 1 ${x.toFixed(1)} ${y.toFixed(1)}`
})
</script>

<style scoped>
.gauge-wrap    { display: flex; flex-direction: column; align-items: center; }
.gauge-svg     { width: 220px; }
.arc-progress  { transition: all 0.6s ease; }
.gauge-level   { font-size: 20px; font-weight: 800; font-family: 'Inter', sans-serif; }
.gauge-score   { font-size: 13px; font-weight: 600; font-family: 'Inter', sans-serif; }
.gauge-sub     { font-size: 9px; fill: #94a3b8; font-family: 'Inter', sans-serif; }
.gauge-labels  { display: flex; gap: 24px; font-size: 10px; font-weight: 600;
                 color: #94a3b8; margin-top: -6px; letter-spacing: 0.04em; }
</style>
