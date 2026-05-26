<template>
  <div class="kpi-card" :class="colorClass">
    <div class="kpi-header">
      <div class="kpi-icon-wrapper">
        <component :is="icon" :size="20" class="kpi-icon-svg" />
      </div>
      <div class="kpi-label">{{ label }}</div>
    </div>
    <div class="kpi-body">
      <div class="kpi-value">{{ value }}</div>
      <div class="kpi-sub" v-if="sub">{{ sub }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label:  { type: String, required: true },
  value:  { type: [String, Number], required: true },
  icon:   { type: [Object, Function], required: true },
  sub:    { type: String, default: '' },
  color:  { type: String, default: 'blue' }
})

const colorClass = computed(() => `kpi-${props.color}`)
</script>

<style scoped>
.kpi-card       { background: rgba(17, 24, 39, 0.5);
                  backdrop-filter: blur(16px);
                  -webkit-backdrop-filter: blur(16px);
                  border: 1px solid rgba(255, 255, 255, 0.06);
                  border-radius: 16px;
                  padding: 20px;
                  display: flex;
                  flex-direction: column;
                  gap: 12px;
                  box-shadow: 0 10px 25px rgba(0,0,0,0.25);
                  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); }
.kpi-card:hover { transform: translateY(-4px); }

.kpi-header     { display: flex; align-items: center; gap: 10px; }
.kpi-icon-wrapper { display: flex; align-items: center; justify-content: center;
                    width: 36px; height: 36px; border-radius: 10px;
                    background: rgba(255, 255, 255, 0.04); }

.kpi-label      { font-size: 11px; color: #9ca3af;
                  font-weight: 600; text-transform: uppercase;
                  letter-spacing: 0.05em; }

.kpi-body       { display: flex; flex-direction: column; gap: 4px; }
.kpi-value      { font-size: 32px; font-weight: 800; line-height: 1;
                  letter-spacing: -0.02em; color: #ffffff; }
.kpi-sub        { font-size: 11px; color: #6b7280; font-weight: 500; }

/* Dynamic glow borders/shadows based on color */
.kpi-blue       { border-color: rgba(59, 130, 246, 0.25); }
.kpi-blue:hover { border-color: rgba(59, 130, 246, 0.5); box-shadow: 0 0 20px rgba(59, 130, 246, 0.2); }
.kpi-blue .kpi-icon-svg { color: #3b82f6; }

.kpi-green      { border-color: rgba(16, 185, 129, 0.25); }
.kpi-green:hover { border-color: rgba(16, 185, 129, 0.5); box-shadow: 0 0 20px rgba(16, 185, 129, 0.2); }
.kpi-green .kpi-icon-svg { color: #10b981; }

.kpi-red        { border-color: rgba(244, 63, 94, 0.25); }
.kpi-red:hover { border-color: rgba(244, 63, 94, 0.5); box-shadow: 0 0 20px rgba(244, 63, 94, 0.2); }
.kpi-red .kpi-icon-svg { color: #f43f5e; }

.kpi-amber      { border-color: rgba(245, 158, 11, 0.25); }
.kpi-amber:hover { border-color: rgba(245, 158, 11, 0.5); box-shadow: 0 0 20px rgba(245, 158, 11, 0.2); }
.kpi-amber .kpi-icon-svg { color: #f59e0b; }

.kpi-purple     { border-color: rgba(139, 92, 246, 0.25); }
.kpi-purple:hover { border-color: rgba(139, 92, 246, 0.5); box-shadow: 0 0 20px rgba(139, 92, 246, 0.2); }
.kpi-purple .kpi-icon-svg { color: #8b5cf6; }
</style>

