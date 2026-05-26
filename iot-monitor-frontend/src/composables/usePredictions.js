import { ref, onMounted, watch } from 'vue'
import { SoapService }    from '../services/SoapService'
import { mockPredictions } from '../mock/mockData'
import { useDepartment }  from './useDepartment'

export function usePredictions() {
  const { selectedDepartment } = useDepartment()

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
        await new Promise(r => setTimeout(r, 600))
        const riskScore = Math.random()
        predictions.value = { 
          ...mockPredictions, 
          riskScore,
          riskLevel: riskScore > 0.75 ? 'HIGH' : riskScore > 0.4 ? 'MEDIUM' : 'LOW',
          anomalyProbability: Math.random(),
          earthquakeProbability: Math.random() * 0.15,
          forecastTemperature: selectedDepartment.value.lat < -10 
            ? 12 + Math.random() * 8 
            : 22 + Math.random() * 8,
          generatedAt: new Date().toISOString() 
        }
      } else {
        predictions.value = await SoapService.getPredictions({
          city:         selectedDepartment.value.name,
          latitude:     selectedDepartment.value.lat,
          longitude:    selectedDepartment.value.lon,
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

  // Auto-refetch when department changes
  watch(selectedDepartment, () => {
    fetchPredictions()
  })

  onMounted(() => {
    fetchPredictions()
  })

  return { predictions, loading, error, lastUpdated, fetchPredictions }
}
