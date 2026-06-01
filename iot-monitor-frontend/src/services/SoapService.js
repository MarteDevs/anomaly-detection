import axios from 'axios'

const SOAP_URL  = import.meta.env.VITE_SOAP_URL || '/ws'
const NS        = import.meta.env.VITE_SOAP_NAMESPACE || 'http://iotmonitor.com/soap'
const WS_USER   = import.meta.env.VITE_WS_USER || ''
const WS_PASS   = import.meta.env.VITE_WS_PASS || ''

function buildSecurityHeader() {
  if (!WS_USER) return ''
  return `<wsse:Security xmlns:wsse="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd">
      <wsse:UsernameToken>
        <wsse:Username>${WS_USER}</wsse:Username>
        <wsse:Password Type="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordText">${WS_PASS}</wsse:Password>
      </wsse:UsernameToken>
    </wsse:Security>`
}

function buildEnvelope(body) {
  return `<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope
  xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
  xmlns:iot="${NS}">
  <soapenv:Header>${buildSecurityHeader()}</soapenv:Header>
  <soapenv:Body>
    ${body}
  </soapenv:Body>
</soapenv:Envelope>`
}

async function soapRequest(envelope) {
  const response = await axios.post(SOAP_URL, envelope, {
    headers: {
      'Content-Type': 'text/xml;charset=UTF-8',
      'SOAPAction': ''
    }
  })

  const parser  = new DOMParser()
  const xmlDoc  = parser.parseFromString(response.data, 'text/xml')

  const fault = xmlDoc.querySelector('Fault')
  if (fault) {
    const msg = xmlDoc.querySelector('faultstring')?.textContent || 'Error SOAP desconocido'
    throw new Error(`SOAP Fault: ${msg}`)
  }

  return xmlDoc
}

function getText(xml, tag) {
  return xml.querySelector(tag)?.textContent || ''
}

function getBool(xml, tag) {
  return getText(xml, tag) === 'true'
}

function getNumber(xml, tag) {
  return parseFloat(getText(xml, tag)) || 0
}

export const SoapService = {

  async sendReading({ deviceId, sensorType, value, unit, city, latitude, longitude }) {
    const envelope = buildEnvelope(`
      <iot:sendReadingRequest>
        <iot:deviceId>${deviceId}</iot:deviceId>
        <iot:sensorType>${sensorType}</iot:sensorType>
        <iot:value>${value}</iot:value>
        <iot:unit>${unit}</iot:unit>
        <iot:city>${city}</iot:city>
        <iot:latitude>${latitude}</iot:latitude>
        <iot:longitude>${longitude}</iot:longitude>
      </iot:sendReadingRequest>`)

    const xml = await soapRequest(envelope)
    return {
      readingId: getText(xml, 'readingId'),
      status:    getText(xml, 'status'),
      isAnomaly: getBool(xml, 'isAnomaly'),
      message:   getText(xml, 'message')
    }
  },

  async getDeviceStatus(deviceId) {
    const envelope = buildEnvelope(`
      <iot:getDeviceStatusRequest>
        <iot:deviceId>${deviceId}</iot:deviceId>
      </iot:getDeviceStatusRequest>`)

    const xml = await soapRequest(envelope)
    return {
      deviceId:    getText(xml, 'deviceId'),
      lastValue:   getNumber(xml, 'lastValue'),
      unit:        getText(xml, 'unit'),
      sensorType:  getText(xml, 'sensorType'),
      trend:       getText(xml, 'trend'),
      lastUpdated: getText(xml, 'lastUpdated'),
      status:      getText(xml, 'status')
    }
  },

  async detectAnomaly(deviceId, lastN = 20) {
    const envelope = buildEnvelope(`
      <iot:detectAnomalyRequest>
        <iot:deviceId>${deviceId}</iot:deviceId>
        <iot:lastN>${lastN}</iot:lastN>
      </iot:detectAnomalyRequest>`)

    const xml = await soapRequest(envelope)
    return {
      isAnomaly:    getBool(xml, 'isAnomaly'),
      anomalyScore: getNumber(xml, 'anomalyScore'),
      severity:     getText(xml, 'severity'),
      message:      getText(xml, 'message')
    }
  },

  async getAlerts({ city, fromDate, toDate, severity = '' }) {
    const envelope = buildEnvelope(`
      <iot:getAlertsRequest>
        <iot:city>${city}</iot:city>
        <iot:fromDate>${fromDate}</iot:fromDate>
        <iot:toDate>${toDate}</iot:toDate>
        <iot:severity>${severity}</iot:severity>
      </iot:getAlertsRequest>`)

    const xml    = await soapRequest(envelope)
    const nodes  = xml.querySelectorAll('alerts')

    return Array.from(nodes).map(node => ({
      alertId:      node.querySelector('alertId')?.textContent      || '',
      deviceId:     node.querySelector('deviceId')?.textContent     || '',
      severity:     node.querySelector('severity')?.textContent     || '',
      anomalyScore: parseFloat(node.querySelector('anomalyScore')?.textContent) || 0,
      message:      node.querySelector('message')?.textContent      || '',
      timestamp:    node.querySelector('timestamp')?.textContent    || '',
      resolved:     node.querySelector('resolved')?.textContent === 'true'
    }))
  },

  async getPredictions({ city, latitude, longitude, horizonHours = 6 }) {
    const envelope = buildEnvelope(`
      <iot:getPredictionsRequest>
        <iot:city>${city}</iot:city>
        <iot:latitude>${latitude}</iot:latitude>
        <iot:longitude>${longitude}</iot:longitude>
        <iot:horizonHours>${horizonHours}</iot:horizonHours>
      </iot:getPredictionsRequest>`)

    const xml = await soapRequest(envelope)
    return {
      riskLevel:             getText(xml, 'riskLevel'),
      riskScore:             getNumber(xml, 'riskScore'),
      pollutionPeakHour:     getText(xml, 'pollutionPeakHour'),
      pollutionPeakValue:    getNumber(xml, 'pollutionPeakValue'),
      anomalyProbability:    getNumber(xml, 'anomalyProbability'),
      earthquakeProbability: getNumber(xml, 'earthquakeProbability'),
      forecastTemperature:   getNumber(xml, 'forecastTemperature'),
      forecastCondition:     getText(xml, 'forecastCondition'),
      forecastHumidity:      getNumber(xml, 'forecastHumidity'),
      generatedAt:           getText(xml, 'generatedAt'),
      predictedEarthquakeEpicenter: getText(xml, 'predictedEarthquakeEpicenter'),
      predictedEarthquakeMagnitude: getNumber(xml, 'predictedEarthquakeMagnitude'),
      predictedEarthquakeTimeFrame: getText(xml, 'predictedEarthquakeTimeFrame'),
      predictionJustification:      getText(xml, 'predictionJustification')
    }
  },

  async getHistoricalReadings({ departmentCode, limit = 20 }) {
    const envelope = buildEnvelope(`
      <iot:getHistoricalReadingsRequest>
        <iot:departmentCode>${departmentCode}</iot:departmentCode>
        <iot:limit>${limit}</iot:limit>
      </iot:getHistoricalReadingsRequest>`)

    const xml = await soapRequest(envelope)
    const nodes = xml.querySelectorAll('readings')

    return Array.from(nodes).map(node => ({
      temperature:    parseFloat(node.querySelector('temperature')?.textContent || '0'),
      airQualityAqi:  parseFloat(node.querySelector('airQualityAqi')?.textContent || '0'),
      timestamp:      node.querySelector('timestamp')?.textContent || ''
    }))
  },

  async compareDevices(deviceId1, deviceId2) {
    const envelope = buildEnvelope(`
      <iot:compareDevicesRequest>
        <iot:deviceId1>${deviceId1}</iot:deviceId1>
        <iot:deviceId2>${deviceId2}</iot:deviceId2>
      </iot:compareDevicesRequest>`)

    const xml = await soapRequest(envelope)
    return {
      device1Mean:      getNumber(xml, 'device1Mean'),
      device2Mean:      getNumber(xml, 'device2Mean'),
      device1StdDev:    getNumber(xml, 'device1StdDev'),
      device2StdDev:    getNumber(xml, 'device2StdDev'),
      correlation:      getNumber(xml, 'correlation'),
      moreStableDevice: getText(xml, 'moreStableDevice'),
      recommendation:   getText(xml, 'recommendation')
    }
  },

  async generateReport({ city, fromDate, toDate }) {
    const envelope = buildEnvelope(`
      <iot:generateReportRequest>
        <iot:city>${city}</iot:city>
        <iot:fromDate>${fromDate}</iot:fromDate>
        <iot:toDate>${toDate}</iot:toDate>
      </iot:generateReportRequest>`)

    const xml = await soapRequest(envelope)
    return {
      pdfBase64:   getText(xml, 'pdfBase64'),
      fileName:    getText(xml, 'fileName'),
      generatedAt: getText(xml, 'generatedAt')
    }
  },

  async getRecentEarthquakes() {
    const envelope = buildEnvelope(`
      <iot:getRecentEarthquakesRequest/>`)

    const xml = await soapRequest(envelope)
    const nodes = xml.querySelectorAll('earthquakes')

    return Array.from(nodes).map(node => ({
      magnitude: parseFloat(node.querySelector('magnitude')?.textContent) || 0,
      place:     node.querySelector('place')?.textContent || '',
      time:      node.querySelector('time')?.textContent || '',
      latitude:  parseFloat(node.querySelector('latitude')?.textContent) || 0,
      longitude: parseFloat(node.querySelector('longitude')?.textContent) || 0,
      depth:     parseFloat(node.querySelector('depth')?.textContent) || 0
    }))
  },

  async getEarthquakesByYear({ year, minMagnitude }) {
    const envelope = buildEnvelope(`
      <iot:getEarthquakesByYearRequest>
        <iot:year>${year}</iot:year>
        <iot:minMagnitude>${minMagnitude}</iot:minMagnitude>
      </iot:getEarthquakesByYearRequest>`)

    const xml = await soapRequest(envelope)
    const nodes = xml.querySelectorAll('earthquakes')

    return Array.from(nodes).map(node => ({
      magnitude: parseFloat(node.querySelector('magnitude')?.textContent) || 0,
      place:     node.querySelector('place')?.textContent || '',
      time:      node.querySelector('time')?.textContent || '',
      latitude:  parseFloat(node.querySelector('latitude')?.textContent) || 0,
      longitude: parseFloat(node.querySelector('longitude')?.textContent) || 0,
      depth:     parseFloat(node.querySelector('depth')?.textContent) || 0
    }))
  }
}
