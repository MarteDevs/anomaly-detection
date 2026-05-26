<template>
  <div class="alert-list glass-panel">
    <div class="list-header">
      <div class="title-group">
        <Bell :size="16" class="title-icon" />
        <h3>Alertas Activas</h3>
      </div>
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
      <div class="empty-icon-wrapper">
        <CheckCircle :size="32" class="empty-icon" />
      </div>
      <p>No hay alertas activas {{ selectedFilter !== 'ALL' ? 'de tipo ' + selectedFilter : '' }}</p>
    </div>

    <div v-else class="alert-items">
      <AlertItem
        v-for="alert in filteredAlerts"
        :key="alert.alertId"
        :alert="alert"
        @resolve="$emit('resolve', alert.alertId)"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import AlertItem         from './AlertItem.vue'
import { Bell, CheckCircle } from '@lucide/vue'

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
.alert-list   { padding: 22px; }
.list-header  { display: flex; justify-content: space-between;
                align-items: center; margin-bottom: 18px; flex-wrap: wrap; gap: 10px; }
.title-group  { display: flex; align-items: center; gap: 8px; }
.title-icon   { color: #f43f5e; }
.list-header h3 { font-size: 15px; font-weight: 700; margin: 0; color: #ffffff; }
.filters      { display: flex; gap: 6px; }
.filter-btn   { padding: 5px 14px; border-radius: 20px; border: 1px solid rgba(255, 255, 255, 0.08);
                background: rgba(255, 255, 255, 0.03); color: #9ca3af; cursor: pointer; font-size: 11px;
                font-weight: 600; transition: all 0.2s; }
.filter-btn:hover { border-color: rgba(255, 255, 255, 0.15); color: #ffffff; }
.filter-btn.active { background: #3b82f6; color: #ffffff; border-color: #3b82f6; box-shadow: 0 0 15px rgba(59, 130, 246, 0.25); }
.empty        { text-align: center; color: #9ca3af; padding: 36px 20px; font-size: 13px;
                display: flex; flex-direction: column; align-items: center; gap: 10px; }
.empty-icon   { color: #10b981; }
.empty-icon-wrapper { display: flex; align-items: center; justify-content: center;
                       width: 52px; height: 52px; border-radius: 50%;
                       background: rgba(16, 185, 129, 0.08); }
.alert-items  { max-height: 400px; overflow-y: auto; padding-right: 4px; }
</style>

