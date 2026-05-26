import { ref, computed } from 'vue'

const DEPARTMENTS = [
  { name: 'Amazonas', code: 'AMAZONAS', lat: -6.2294, lon: -77.8690, sensors: ['METEO-AMAZONAS-TEMP', 'METEO-AMAZONAS-AQI'] },
  { name: 'Ancash', code: 'ANCASH', lat: -9.5278, lon: -77.5278, sensors: ['METEO-ANCASH-TEMP', 'METEO-ANCASH-AQI'] },
  { name: 'Apurímac', code: 'APURIMAC', lat: -13.6339, lon: -72.8814, sensors: ['METEO-APURIMAC-TEMP', 'METEO-APURIMAC-AQI'] },
  { name: 'Arequipa', code: 'AREQUIPA', lat: -16.4090, lon: -71.5375, sensors: ['METEO-AREQUIPA-TEMP', 'METEO-AREQUIPA-AQI'] },
  { name: 'Ayacucho', code: 'AYACUCHO', lat: -13.1588, lon: -74.2239, sensors: ['METEO-AYACUCHO-TEMP', 'METEO-AYACUCHO-AQI'] },
  { name: 'Cajamarca', code: 'CAJAMARCA', lat: -7.1638, lon: -78.5003, sensors: ['METEO-CAJAMARCA-TEMP', 'METEO-CAJAMARCA-AQI'] },
  { name: 'Callao', code: 'CALLAO', lat: -12.0566, lon: -77.1981, sensors: ['METEO-CALLAO-TEMP', 'METEO-CALLAO-AQI'] },
  { name: 'Cusco', code: 'CUSCO', lat: -13.5320, lon: -71.9675, sensors: ['METEO-CUSCO-TEMP', 'METEO-CUSCO-AQI'] },
  { name: 'Huancavelica', code: 'HUANCAVELICA', lat: -12.7826, lon: -74.9727, sensors: ['METEO-HUANCAVELICA-TEMP', 'METEO-HUANCAVELICA-AQI'] },
  { name: 'Huánuco', code: 'HUANUCO', lat: -9.9306, lon: -76.2406, sensors: ['METEO-HUANUCO-TEMP', 'METEO-HUANUCO-AQI'] },
  { name: 'Ica', code: 'ICA', lat: -14.0678, lon: -75.7286, sensors: ['METEO-ICA-TEMP', 'METEO-ICA-AQI'] },
  { name: 'Junín', code: 'JUNIN', lat: -12.0651, lon: -75.2049, sensors: ['METEO-JUNIN-TEMP', 'METEO-JUNIN-AQI'] },
  { name: 'La Libertad', code: 'LALIBERTAD', lat: -8.1118, lon: -79.0287, sensors: ['METEO-LALIBERTAD-TEMP', 'METEO-LALIBERTAD-AQI'] },
  { name: 'Lambayeque', code: 'LAMBAYEQUE', lat: -6.7719, lon: -79.8441, sensors: ['METEO-LAMBAYEQUE-TEMP', 'METEO-LAMBAYEQUE-AQI'] },
  { name: 'Lima', code: 'LIMA', lat: -12.0464, lon: -77.0428, sensors: ['METEO-LIMA-TEMP', 'METEO-LIMA-AQI'] },
  { name: 'Loreto', code: 'LORETO', lat: -3.7491, lon: -73.2539, sensors: ['METEO-LORETO-TEMP', 'METEO-LORETO-AQI'] },
  { name: 'Madre de Dios', code: 'MADREDEDIOS', lat: -12.5933, lon: -69.1833, sensors: ['METEO-MADREDEDIOS-TEMP', 'METEO-MADREDEDIOS-AQI'] },
  { name: 'Moquegua', code: 'MOQUEGUA', lat: -17.1983, lon: -70.9356, sensors: ['METEO-MOQUEGUA-TEMP', 'METEO-MOQUEGUA-AQI'] },
  { name: 'Pasco', code: 'PASCO', lat: -10.6675, lon: -76.2567, sensors: ['METEO-PASCO-TEMP', 'METEO-PASCO-AQI'] },
  { name: 'Piura', code: 'PIURA', lat: -5.1945, lon: -80.6328, sensors: ['METEO-PIURA-TEMP', 'METEO-PIURA-AQI'] },
  { name: 'Puno', code: 'PUNO', lat: -15.8422, lon: -70.0219, sensors: ['METEO-PUNO-TEMP', 'METEO-PUNO-AQI'] },
  { name: 'San Martín', code: 'SANMARTIN', lat: -6.0342, lon: -76.9717, sensors: ['METEO-SANMARTIN-TEMP', 'METEO-SANMARTIN-AQI'] },
  { name: 'Tacna', code: 'TACNA', lat: -18.0169, lon: -70.2502, sensors: ['METEO-TACNA-TEMP', 'METEO-TACNA-AQI'] },
  { name: 'Tumbes', code: 'TUMBES', lat: -3.5669, lon: -80.4517, sensors: ['METEO-TUMBES-TEMP', 'METEO-TUMBES-AQI'] },
  { name: 'Ucayali', code: 'UCAYALI', lat: -8.3791, lon: -74.5539, sensors: ['METEO-UCAYALI-TEMP', 'METEO-UCAYALI-AQI'] }
]

// Global shared state instance
const selectedCode = ref(localStorage.getItem('selected_department_code') || 'LIMA')
const selectedDept = ref(DEPARTMENTS.find(d => d.code === selectedCode.value) || DEPARTMENTS.find(d => d.code === 'LIMA'))

export function useDepartment() {
  function setDepartment(code) {
    const found = DEPARTMENTS.find(d => d.code === code)
    if (found) {
      selectedCode.value = code
      selectedDept.value = found
      localStorage.setItem('selected_department_code', code)
    }
  }

  const isLimaSelected = computed(() => selectedCode.value === 'LIMA')

  return {
    departments: DEPARTMENTS,
    selectedDepartment: selectedDept,
    setDepartment,
    isLimaSelected
  }
}
