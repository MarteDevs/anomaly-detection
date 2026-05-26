<template>
  <div class="pred-card" :class="`pred-${color}`">
    <div class="pred-header">
      <span class="pred-icon">{{ icon }}</span>
      <span class="pred-label">{{ label }}</span>
    </div>

    <div class="pred-main">
      <span class="pred-value">{{ value }}</span>
      <span class="pred-unit">{{ unit }}</span>
    </div>

    <div class="pred-bar" v-if="showBar">
      <div class="pred-bar-fill" :style="{ width: barWidth + '%' }"></div>
    </div>

    <div class="pred-desc">{{ description }}</div>

    <div class="pred-badge" v-if="badge">
      {{ badge }}
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label:       { type: String,  required: true },
  value:       { type: [String, Number], required: true },
  unit:        { type: String,  default: '' },
  description: { type: String,  default: '' },
  icon:        { type: String,  default: '📊' },
  color:       { type: String,  default: 'blue' },
  badge:       { type: String,  default: '' },
  showBar:     { type: Boolean, default: false },
  barPercent:  { type: Number,  default: 0 }
})

const barWidth = computed(() => Math.min(100, Math.max(0, props.barPercent)))
</script>

<style scoped>
.pred-card         { border-radius: 16px; padding: 24px; color: white;
                     display: flex; flex-direction: column; gap: 10px;
                     transition: all 0.25s ease; }
.pred-card:hover   { transform: translateY(-4px);
                     box-shadow: 0 12px 30px rgba(0,0,0,0.15); }
.pred-blue         { background: linear-gradient(135deg, #3b82f6, #1e40af); }
.pred-red          { background: linear-gradient(135deg, #ef4444, #991b1b); }
.pred-orange       { background: linear-gradient(135deg, #f97316, #c2410c); }
.pred-purple       { background: linear-gradient(135deg, #8b5cf6, #5b21b6); }
.pred-green        { background: linear-gradient(135deg, #22c55e, #15803d); }
.pred-header       { display: flex; align-items: center; gap: 10px; }
.pred-icon         { font-size: 24px; }
.pred-label        { font-size: 11px; font-weight: 600; opacity: 0.85;
                     text-transform: uppercase; letter-spacing: 0.06em; }
.pred-main         { display: flex; align-items: baseline; gap: 6px; }
.pred-value        { font-size: 38px; font-weight: 800; line-height: 1;
                     letter-spacing: -0.03em; }
.pred-unit         { font-size: 15px; opacity: 0.8; font-weight: 500; }
.pred-bar          { background: rgba(255,255,255,0.2); border-radius: 99px;
                     height: 6px; overflow: hidden; }
.pred-bar-fill     { height: 100%; background: rgba(255,255,255,0.85); border-radius: 99px;
                     transition: width 0.6s ease; }
.pred-desc         { font-size: 12px; opacity: 0.75; line-height: 1.5; }
.pred-badge        { display: inline-block; padding: 4px 12px; width: fit-content;
                     border-radius: 20px; font-size: 11px; font-weight: 700;
                     background: rgba(255,255,255,0.2); letter-spacing: 0.02em; }
</style>
