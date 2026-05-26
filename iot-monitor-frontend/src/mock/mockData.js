// Datos mock para desarrollar sin necesitar el backend corriendo
export const mockDeviceStatus = {
  deviceId:    'SENSOR-MIRAFLORES-01',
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
    deviceId:     'SENSOR-CALLAO-01',
    severity:     'CRITICAL',
    anomalyScore: 0.96,
    message:      'Anomalía CRITICAL detectada — Valor: 185.3 °C',
    timestamp:    new Date(Date.now() - 120000).toISOString(),
    resolved:     false
  },
  {
    alertId:      '2',
    deviceId:     'SENSOR-SURCO-01',
    severity:     'HIGH',
    anomalyScore: 0.89,
    message:      'Anomalía HIGH detectada — AQI: 165',
    timestamp:    new Date(Date.now() - 300000).toISOString(),
    resolved:     false
  },
  {
    alertId:      '3',
    deviceId:     'SENSOR-MIRAFLORES-01',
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
