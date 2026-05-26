<template>
  <div class="pred-card" :class="[`pred-${color}`, { 'has-bar': showBar }]">
    <div class="pred-header">
      <div class="pred-icon-wrapper">
        <component :is="icon" :size="18" class="pred-icon-svg" />
      </div>
      <span class="pred-label">{{ label }}</span>
      <div class="pred-badge" v-if="badge">
        {{ badge }}
      </div>
    </div>

    <div class="pred-main">
      <span class="pred-value">{{ value }}</span>
      <span class="pred-unit">{{ unit }}</span>
    </div>

    <div class="pred-bar" v-if="showBar">
      <div class="pred-bar-fill" :style="{ width: barWidth + '%' }"></div>
    </div>

    <div class="pred-desc">{{ description }}</div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label:       { type: String,  required: true },
  value:       { type: [String, Number], required: true },
  unit:        { type: String,  default: '' },
  description: { type: String,  default: '' },
  icon:        { type: [Object, Function], required: true },
  color:       { type: String,  default: 'blue' },
  badge:       { type: String,  default: '' },
  showBar:     { type: Boolean, default: false },
  barPercent:  { type: Number,  default: 0 }
})

const barWidth = computed(() => Math.min(100, Math.max(0, props.barPercent)))
</script>

<style scoped>
.pred-card         { background: rgba(17, 24, 39, 0.5);
                     backdrop-filter: blur(16px);
                     -webkit-backdrop-filter: blur(16px);
                     border: 1px solid rgba(255, 255, 255, 0.06);
                     border-radius: 16px;
                     padding: 20px;
                     display: flex;
                     flex-direction: column;
                     gap: 12px;
                     box-shadow: 0 10px 25px rgba(0, 0, 0, 0.25);
                     transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); }
.pred-card:hover   { transform: translateY(-4px); }

.pred-header       { display: flex; align-items: center; gap: 8px; position: relative; }
.pred-icon-wrapper { display: flex; align-items: center; justify-content: center;
                     width: 32px; height: 32px; border-radius: 8px;
                     background: rgba(255, 255, 255, 0.04); }

.pred-label        { font-size: 11px; font-weight: 600; color: #9ca3af;
                     text-transform: uppercase; letter-spacing: 0.05em; }

.pred-main         { display: flex; align-items: baseline; gap: 4px; }
.pred-value        { font-size: 32px; font-weight: 800; line-height: 1;
                     letter-spacing: -0.02em; color: #ffffff; }
.pred-unit         { font-size: 14px; color: #9ca3af; font-weight: 500; }

.pred-bar          { background: rgba(255, 255, 255, 0.1); border-radius: 99px;
                     height: 5px; overflow: hidden; margin-top: 2px; }
.pred-bar-fill     { height: 100%; border-radius: 99px;
                     transition: width 0.6s cubic-bezier(0.4, 0, 0.2, 1); }

.pred-desc         { font-size: 11px; color: #9ca3af; line-height: 1.5; }

.pred-badge        { margin-left: auto; padding: 3px 8px;
                     border-radius: 12px; font-size: 10px; font-weight: 700;
                     background: rgba(255, 255, 255, 0.06); color: #ffffff;
                     border: 1px solid rgba(255, 255, 255, 0.04); }

/* Color overrides */
.pred-blue         { border-color: rgba(59, 130, 246, 0.25); }
.pred-blue:hover   { border-color: rgba(59, 130, 246, 0.5); box-shadow: 0 0 20px rgba(59, 130, 246, 0.15); }
.pred-blue .pred-icon-svg { color: #3b82f6; }
.pred-blue .pred-bar-fill { background: #3b82f6; }

.pred-red          { border-color: rgba(244, 63, 94, 0.25); }
.pred-red:hover    { border-color: rgba(244, 63, 94, 0.5); box-shadow: 0 0 20px rgba(244, 63, 94, 0.15); }
.pred-red .pred-icon-svg { color: #f43f5e; }
.pred-red .pred-bar-fill { background: #f43f5e; }

.pred-orange       { border-color: rgba(245, 158, 11, 0.25); }
.pred-orange:hover  { border-color: rgba(245, 158, 11, 0.5); box-shadow: 0 0 20px rgba(245, 158, 11, 0.15); }
.pred-orange .pred-icon-svg { color: #f59e0b; }
.pred-orange .pred-bar-fill { background: #f59e0b; }

.pred-purple       { border-color: rgba(139, 92, 246, 0.25); }
.pred-purple:hover  { border-color: rgba(139, 92, 246, 0.5); box-shadow: 0 0 20px rgba(139, 92, 246, 0.15); }
.pred-purple .pred-icon-svg { color: #8b5cf6; }
.pred-purple .pred-bar-fill { background: #8b5cf6; }

.pred-green        { border-color: rgba(16, 185, 129, 0.25); }
.pred-green:hover  { border-color: rgba(16, 185, 129, 0.5); box-shadow: 0 0 20px rgba(16, 185, 129, 0.15); }
.pred-green .pred-icon-svg { color: #10b981; }
.pred-green .pred-bar-fill { background: #10b981; }
</style>

