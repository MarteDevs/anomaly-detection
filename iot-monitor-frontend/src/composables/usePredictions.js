import { ref, onMounted } from 'vue'
import { SoapService }    from '../services/SoapService'
import { mockPredictions } from '../mock/mockData'

export function usePredictions() {
  const predictions = ref(null)
  const loading     = ref(false)
  const error       = ref(null)
  const lastUpdated = ref(null)

  const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

  async function fetchPredictions() {
    loading.value = true
    error.value   = null
    try {
      if (USE_MOCK) {
        await new Promise(r => setTimeout(r, 800))
        predictions.value = { ...mockPredictions, generatedAt: new Date().toISOString() }
      } else {
        predictions.value = await SoapService.getPredictions({
          city:         'Lima',
          latitude:     -12.0464,
          longitude:    -77.0428,
          horizonHours: 6
        })
      }
      lastUpdated.value = new Date().toLocaleTimeString('es-PE')
    } catch (err) {
      error.value = 'Error obteniendo predicciones: ' + err.message
    } finally {
      loading.value = false
    }
  }

  onMounted(() => {
    fetchPredictions()
    setInterval(fetchPredictions, 10 * 60 * 1000)
  })

  return { predictions, loading, error, lastUpdated, fetchPredictions }
}
