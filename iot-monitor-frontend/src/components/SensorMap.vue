<template>
  <div class="map-container">
    <h3>🗺️ Ubicación de sensores — Lima</h3>
    <div ref="mapRef" class="map"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

const props = defineProps({
  sensors: { type: Array, default: () => [] }
})

const mapRef = ref(null)
let   map    = null
const markers = []

const SENSOR_LOCATIONS = {
  'SENSOR-MIRAFLORES-01': { lat: -12.1211, lng: -77.0282, label: 'Miraflores' },
  'SENSOR-SURCO-01':      { lat: -12.1411, lng: -76.9924, label: 'Surco' },
  'SENSOR-CALLAO-01':     { lat: -12.0565, lng: -77.1197, label: 'Callao' },
  'SENSOR-BARRANCO-01':   { lat: -12.1494, lng: -77.0219, label: 'Barranco' }
}

const STATUS_COLORS = {
  CRITICAL: '#dc2626', HIGH: '#d97706', LOW: '#ca8a04',
  ACTIVE: '#16a34a', NORMAL: '#16a34a', ONLINE: '#16a34a',
  OFFLINE: '#dc2626', NO_DATA: '#94a3b8'
}

onMounted(() => {
  map = L.map(mapRef.value).setView([-12.1, -77.04], 12)

  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution: '© OpenStreetMap'
  }).addTo(map)

  Object.entries(SENSOR_LOCATIONS).forEach(([id, loc]) => {
    const sensor   = props.sensors.find(s => s.deviceId === id)
    const status   = sensor?.status || 'ACTIVE'
    const color    = STATUS_COLORS[status] || '#16a34a'

    const icon = L.divIcon({
      className: '',
      html: `<div style="
        width:18px;height:18px;border-radius:50%;
        background:${color};border:3px solid white;
        box-shadow:0 2px 8px rgba(0,0,0,0.3);
        animation: pulse-marker 2s infinite"></div>`,
      iconSize: [18, 18]
    })

    const marker = L.marker([loc.lat, loc.lng], { icon })
      .addTo(map)
      .bindPopup(`
        <div style="font-family:Inter,sans-serif;font-size:13px">
          <b>${id}</b><br>
          📍 ${loc.label}<br>
          ${sensor ? `📊 Valor: ${sensor.lastValue?.toFixed(1)} ${sensor.unit}` : '⚪ Sin datos'}
        </div>
      `)
    markers.push({ id, marker })
  })
})

watch(() => props.sensors, (newSensors) => {
  newSensors.forEach(sensor => {
    const entry  = markers.find(m => m.id === sensor.deviceId)
    const status = sensor.status || 'ACTIVE'
    const color  = STATUS_COLORS[status] || '#16a34a'
    if (entry) {
      entry.marker.setIcon(L.divIcon({
        className: '',
        html: `<div style="
          width:18px;height:18px;border-radius:50%;
          background:${color};border:3px solid white;
          box-shadow:0 2px 8px rgba(0,0,0,0.3)"></div>`,
        iconSize: [18, 18]
      }))
    }
  })
}, { deep: true })
</script>

<style scoped>
.map-container { background: white; border-radius: 14px; padding: 22px;
                 border: 1px solid #e2e8f0; }
.map-container h3 { font-size: 14px; font-weight: 700; margin-bottom: 14px;
                     color: #1e293b; }
.map           { height: 320px; border-radius: 10px; overflow: hidden; }
</style>
