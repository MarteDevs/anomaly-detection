// Datos mock para desarrollar sin necesitar el backend corriendo
export const mockDeviceStatus = {
  deviceId:    'METEO-LIMA-TEMP',
  lastValue:   21.5,
  unit:        '°C',
  sensorType:  'TEMPERATURE',
  trend:       'STABLE',
  lastUpdated: new Date().toISOString(),
  status:      'ACTIVE'
}

export const mockSendReadingResponse = {
  readingId: '1001',
  status:    'OK',
  isAnomaly: false,
  message:   'Lectura registrada correctamente.'
}

export const mockAlerts = [
  {
    alertId:      '1',
    deviceId:     'METEO-CALLAO-AQI',
    severity:     'CRITICAL',
    anomalyScore: 0.96,
    message:      'Anomalía CRITICAL detectada — Valor: 185.3 °C',
    timestamp:    new Date(Date.now() - 120000).toISOString(),
    resolved:     false
  },
  {
    alertId:      '2',
    deviceId:     'METEO-SURCO-AQI',
    severity:     'HIGH',
    anomalyScore: 0.89,
    message:      'Anomalía HIGH detectada — AQI: 165',
    timestamp:    new Date(Date.now() - 300000).toISOString(),
    resolved:     false
  },
  {
    alertId:      '3',
    deviceId:     'METEO-LIMA-TEMP',
    severity:     'LOW',
    anomalyScore: 0.72,
    message:      'Anomalía LOW detectada — Temperatura: 31.2 °C',
    timestamp:    new Date(Date.now() - 600000).toISOString(),
    resolved:     false
  }
]

export const mockPredictions = {
  riskLevel:             'HIGH',
  riskScore:             0.82,
  pollutionPeakHour:     '14:00',
  pollutionPeakValue:    87.3,
  anomalyProbability:    0.73,
  earthquakeProbability: 0.12,
  forecastTemperature:   18.5,
  forecastCondition:     'CLOUDY',
  forecastHumidity:      82.0,
  generatedAt:           new Date().toISOString()
}

// Genera lecturas históricas simuladas para gráficas
export function generateMockReadings(sensorType = 'TEMPERATURE', count = 20) {
  const now = Date.now()
  return Array.from({ length: count }, (_, i) => {
    const base = sensorType === 'TEMPERATURE' ? 20 : 55
    const variance = sensorType === 'TEMPERATURE' ? 3 : 20
    return {
      value: base + (Math.random() - 0.5) * variance,
      timestamp: new Date(now - (count - i) * 5000).toISOString()
    }
  })
}

export const mockEarthquakes = [
  { magnitude: 4.8, place: '12 km al oeste de Huaral, Lima', time: new Date(Date.now() - 3600000).toISOString(), latitude: -11.49, longitude: -77.33, depth: 52 },
  { magnitude: 3.5, place: '22 km al sur de Maca, Caylloma - Arequipa', time: new Date(Date.now() - 7200000).toISOString(), latitude: -15.82, longitude: -71.81, depth: 12 },
  { magnitude: 5.2, place: '50 km al este de Pucallpa, Ucayali', time: new Date(Date.now() - 14400000).toISOString(), latitude: -8.38, longitude: -74.05, depth: 145 },
  { magnitude: 4.1, place: '15 km al noreste de Lampa, Puno', time: new Date(Date.now() - 28800000).toISOString(), latitude: -15.25, longitude: -70.27, depth: 18 }
]

