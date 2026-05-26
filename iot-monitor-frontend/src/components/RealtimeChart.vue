<template>
  <div class="chart-container glass-panel">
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
        backgroundColor: props.lineColor + '10',
        borderWidth:     2,
        fill:            true,
        tension:         0.4,
        pointRadius:     2,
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
          ticks: { maxTicksLimit: 8, color: '#9ca3af', font: { size: 10, family: 'Inter' } },
          grid: { color: 'rgba(255, 255, 255, 0.05)' }
        },
        y: {
          ticks: { color: '#9ca3af', font: { size: 10, family: 'Inter' } },
          grid: { color: 'rgba(255, 255, 255, 0.05)' }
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
.chart-container { padding: 22px; }
.chart-header    { display: flex; justify-content: space-between;
                   align-items: center; margin-bottom: 16px; }
.chart-header h3 { font-size: 14px; font-weight: 700; color: #ffffff; margin: 0; }
.chart-unit      { font-size: 12px; color: #9ca3af; font-weight: 500; }
</style>

