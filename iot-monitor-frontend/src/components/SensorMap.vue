<template>
  <div class="map-container glass-panel">
    <div class="map-header">
      <Map :size="16" class="map-icon" />
      <h3>Monitoreo Regional y Sismicidad — {{ deptName }}</h3>
    </div>
    <div ref="mapRef" class="map"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { Map } from '@lucide/vue'

const props = defineProps({
  sensors:     { type: Array, default: () => [] },
  earthquakes: { type: Array, default: () => [] }
})

const mapRef = ref(null)
let   map    = null
let   markersLayer = null

const deptName = computed(() => props.sensors[0]?.city || 'Perú')

const STATUS_COLORS = {
  CRITICAL: '#f43f5e', HIGH: '#f59e0b', LOW: '#3b82f6',
  ACTIVE: '#10b981', NORMAL: '#10b981', ONLINE: '#10b981',
  OFFLINE: '#f43f5e', NO_DATA: '#9ca3af'
}

onMounted(() => {
  const centerLat = props.sensors[0]?.latitude || -9.19
  const centerLng = props.sensors[0]?.longitude || -75.0152
  const zoom = props.sensors[0] ? 12 : 5

  map = L.map(mapRef.value).setView([centerLat, centerLng], zoom)

  // Use a sleek dark-themed tile layer from CartoDB to fit our premium dark design!
  L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
    attribution: '© OpenStreetMap & CartoDB',
    subdomains: 'abcd',
    maxZoom: 20
  }).addTo(map)

  markersLayer = L.layerGroup().addTo(map)
  renderMarkers()
})

function renderMarkers() {
  if (!map || !markersLayer) return
  markersLayer.clearLayers()

  // 1. Draw Earthquake Epicenters
  if (props.earthquakes && props.earthquakes.length > 0) {
    props.earthquakes.forEach((eq) => {
      const isCritical = eq.magnitude >= 4.5
      const color = isCritical ? '#f43f5e' : '#f59e0b'
      const radius = Math.pow(eq.magnitude, 2.5) * 1500

      // Circle representing shockwave impact area
      L.circle([eq.latitude, eq.longitude], {
        color: color,
        fillColor: color,
        fillOpacity: 0.15,
        weight: 1,
        radius: radius
      }).addTo(markersLayer)

      // Center point indicator
      L.circleMarker([eq.latitude, eq.longitude], {
        radius: 4,
        color: color,
        fillColor: '#ffffff',
        fillOpacity: 1,
        weight: 2
      }).addTo(markersLayer)
        .bindPopup(`
          <div style="font-family:Inter,sans-serif;font-size:12px;color:#1e293b;padding:4px">
            <b style="color:${isCritical ? '#e11d48' : '#d97706'}">Sismo: M ${eq.magnitude.toFixed(1)}</b><br>
            📍 Lugar: ${eq.place}<br>
            🌋 Profundidad: ${eq.depth.toFixed(1)} km<br>
            ⏰ Hora: ${new Date(eq.time).toLocaleString('es-PE')}
          </div>
        `)
    })
  }

  // 2. Draw Consolidated Regional Weather Station Marker
  if (props.sensors.length === 0) return

  // Recenter map to the selected region
  const first = props.sensors[0]
  map.setView([first.latitude, first.longitude], 10)

  const tempSensor = props.sensors.find(s => s.sensorType === 'TEMPERATURE')
  const aqiSensor = props.sensors.find(s => s.sensorType === 'AIR_QUALITY')

  const tempVal = tempSensor && tempSensor.lastValue !== undefined ? tempSensor.lastValue.toFixed(1) + ' °C' : 'N/A'
  const aqiVal = aqiSensor && aqiSensor.lastValue !== undefined ? aqiSensor.lastValue.toFixed(0) + ' AQI' : 'N/A'

  // Use a modern blue/teal marker for the station
  const markerColor = '#3b82f6'

  const icon = L.divIcon({
    className: '',
    html: `<div style="
      width:18px;height:18px;border-radius:50%;
      background:${markerColor};border:2px solid white;
      box-shadow:0 0 12px ${markerColor}"></div>`,
    iconSize: [18, 18]
  })

  const updatedTime = tempSensor?.lastUpdated || aqiSensor?.lastUpdated || new Date().toISOString()
  let formattedTime = updatedTime
  try {
    formattedTime = new Date(updatedTime).toLocaleTimeString('es-PE')
  } catch {
    // fallback
  }

  L.marker([first.latitude, first.longitude], { icon })
    .addTo(markersLayer)
    .bindPopup(`
      <div style="font-family:'Inter',sans-serif;font-size:12px;color:#1e293b;padding:6px;min-width:180px">
        <b style="color:#1e3a8a;font-size:13px;display:block;margin-bottom:6px;border-bottom:1px solid #e2e8f0;padding-bottom:4px">
          Estación Regional: ${first.city}
        </b>
        <div style="margin-bottom:4px">🌡️ <b>Temperatura:</b> ${tempVal}</div>
        <div style="margin-bottom:4px">🍃 <b>Calidad de Aire:</b> ${aqiVal}</div>
        <div style="margin-top:6px;font-size:10px;color:#64748b;border-top:1px solid #f1f5f9;padding-top:4px">
          ⏰ Actualizado: ${formattedTime}
        </div>
      </div>
    `)
}

watch(() => [props.sensors, props.earthquakes], () => {
  renderMarkers()
}, { deep: true })

function centerOn(lat, lng, zoom = 8) {
  if (map) {
    map.setView([lat, lng], zoom)
  }
}

defineExpose({
  centerOn,
  map
})
</script>

<style scoped>
.map-container { padding: 22px; }
.map-header { display: flex; align-items: center; gap: 8px; margin-bottom: 14px; }
.map-icon { color: #3b82f6; }
.map-container h3 { font-size: 14px; font-weight: 700; color: #ffffff; margin: 0; }
.map           { height: 360px; border-radius: 12px; overflow: hidden; border: 1px solid rgba(255, 255, 255, 0.06); }
</style>

