<template>
  <div class="alert-list">
    <div class="list-header">
      <h3>🚨 Alertas activas</h3>
      <div class="filters">
        <button
          v-for="f in filters"
          :key="f.value"
          :class="['filter-btn', { active: selectedFilter === f.value }]"
          @click="selectedFilter = f.value"
        >
          {{ f.label }} ({{ countBySeverity(f.value) }})
        </button>
      </div>
    </div>

    <div v-if="filteredAlerts.length === 0" class="empty">
      ✅ No hay alertas {{ selectedFilter !== 'ALL' ? 'de tipo ' + selectedFilter : '' }}
    </div>

    <AlertItem
      v-for="alert in filteredAlerts"
      :key="alert.alertId"
      :alert="alert"
      @resolve="$emit('resolve', alert.alertId)"
    />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import AlertItem         from './AlertItem.vue'

const props  = defineProps({ alerts: { type: Array, default: () => [] } })
defineEmits(['resolve'])

const selectedFilter = ref('ALL')
const filters = [
  { value: 'ALL',      label: 'Todas' },
  { value: 'CRITICAL', label: 'Critical' },
  { value: 'HIGH',     label: 'High' },
  { value: 'LOW',      label: 'Low' }
]

const filteredAlerts = computed(() =>
  props.alerts.filter(a =>
    !a.resolved &&
    (selectedFilter.value === 'ALL' || a.severity === selectedFilter.value)
  )
)

function countBySeverity(sev) {
  return props.alerts.filter(a =>
    !a.resolved && (sev === 'ALL' || a.severity === sev)
  ).length
}
</script>

<style scoped>
.alert-list   { background: white; border-radius: 14px; padding: 22px;
                border: 1px solid #e2e8f0; }
.list-header  { display: flex; justify-content: space-between;
                align-items: center; margin-bottom: 18px; }
.list-header h3 { font-size: 15px; font-weight: 700; margin: 0; color: #1e293b; }
.filters      { display: flex; gap: 6px; }
.filter-btn   { padding: 5px 14px; border-radius: 20px; border: 1px solid #e2e8f0;
                background: white; cursor: pointer; font-size: 11px;
                font-weight: 500; transition: all 0.2s; }
.filter-btn:hover { border-color: #94a3b8; }
.filter-btn.active { background: #0f172a; color: white; border-color: #0f172a; }
.empty        { text-align: center; color: #64748b; padding: 28px; font-size: 14px; }
</style>
