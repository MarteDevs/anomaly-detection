<template>
  <div class="chart-container">
    <div class="chart-header">
      <h3>{{ title }}</h3>
      <span class="chart-unit">{{ unit }}</span>
    </div>
    <canvas ref="chartRef"></canvas>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { Chart, registerables }               from 'chart.js'

Chart.register(...registerables)

const props = defineProps({
  title:       { type: String, default: 'Lecturas en tiempo real' },
  unit:        { type: String, default: '' },
  readings:    { type: Array,  default: () => [] },
  maxPoints:   { type: Number, default: 30 },
  lineColor:   { type: String, default: '#3b82f6' }
})

const chartRef = ref(null)
let   chart    = null

onMounted(() => {
  chart = new Chart(chartRef.value, {
    type: 'line',
    data: {
      labels:   [],
      datasets: [{
        label:           props.title,
        data:            [],
        borderColor:     props.lineColor,
        backgroundColor: props.lineColor + '15',
        borderWidth:     2.5,
        fill:            true,
        tension:         0.4,
        pointRadius:     3,
        pointBackgroundColor: props.lineColor
      }]
    },
    options: {
      responsive:          true,
      maintainAspectRatio: true,
      animation:           { duration: 300 },
      plugins: { legend: { display: false } },
      scales: {
        x: {
          ticks: { maxTicksLimit: 8, font: { size: 10, family: 'Inter' } },
          grid: { color: '#f1f5f9' }
        },
        y: {
          ticks: { font: { size: 10, family: 'Inter' } },
          grid: { color: '#f1f5f9' }
        }
      }
    }
  })
})

onUnmounted(() => {
  if (chart) chart.destroy()
})

watch(() => props.readings, (newReadings) => {
  if (!chart || !newReadings.length) return

  const labels = newReadings.map(r =>
    new Date(r.timestamp).toLocaleTimeString('es-PE', { hour: '2-digit', minute: '2-digit' })
  )
  const values = newReadings.map(r => r.value)

  chart.data.labels            = labels.slice(-props.maxPoints)
  chart.data.datasets[0].data  = values.slice(-props.maxPoints)
  chart.update('none')
}, { deep: true })
</script>

<style scoped>
.chart-container { background: white; border-radius: 14px; padding: 22px;
                   border: 1px solid #e2e8f0; }
.chart-header    { display: flex; justify-content: space-between;
                   align-items: center; margin-bottom: 16px; }
.chart-header h3 { font-size: 14px; font-weight: 700; color: #334155; margin: 0; }
.chart-unit      { font-size: 12px; color: #94a3b8; font-weight: 500; }
</style>
