<template>
  <div class="report">
    <h1>📄 Generar Reporte PDF</h1>
    <p class="subtitle">El reporte incluye anomalías detectadas, alertas y predicciones ML del período seleccionado.</p>

    <div class="report-form">
      <div class="form-group">
        <label>Ciudad</label>
        <select v-model="form.city">
          <option>Lima</option>
          <option>Callao</option>
        </select>
      </div>

      <div class="form-row">
        <div class="form-group">
          <label>Fecha inicio</label>
          <input type="date" v-model="form.fromDate" :max="today" />
        </div>

        <div class="form-group">
          <label>Fecha fin</label>
          <input type="date" v-model="form.toDate" :max="today" />
        </div>
      </div>

      <button class="generate-btn" @click="generatePdf" :disabled="loading">
        {{ loading ? '⏳ Generando PDF...' : '📥 Generar y descargar reporte' }}
      </button>
    </div>

    <ErrorMessage v-if="error" :message="error" />

    <!-- Success -->
    <div v-if="generated" class="success-box">
      <div class="success-icon">✅</div>
      <div class="success-content">
        <p class="success-title">Reporte generado correctamente</p>
        <p class="success-file">{{ fileName }}</p>
        <button class="download-btn" @click="downloadAgain">
          📥 Descargar de nuevo
        </button>
      </div>
    </div>

    <!-- Info box -->
    <div class="info-box">
      <h3>ℹ️ ¿Cómo funciona?</h3>
      <ol>
        <li>Selecciona la ciudad y el rango de fechas</li>
        <li>El backend genera un PDF con iText procesando todas las lecturas del período</li>
        <li>El PDF viaja como Base64 dentro del envelope SOAP XML</li>
        <li>El frontend decodifica el Base64 y dispara la descarga automáticamente</li>
      </ol>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { SoapService }   from '../services/SoapService'
import ErrorMessage      from '../components/ErrorMessage.vue'

const form = ref({
  city:     'Lima',
  fromDate: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
  toDate:   new Date().toISOString().split('T')[0]
})

const loading   = ref(false)
const error     = ref(null)
const generated = ref(false)
const fileName  = ref('')
let   lastBase64 = ''

const today = computed(() => new Date().toISOString().split('T')[0])

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

async function generatePdf() {
  loading.value   = true
  error.value     = null
  generated.value = false

  if (form.value.fromDate > form.value.toDate) {
    error.value   = 'La fecha inicio no puede ser mayor a la fecha fin.'
    loading.value = false
    return
  }

  try {
    if (USE_MOCK) {
      await new Promise(r => setTimeout(r, 1200))
      fileName.value  = `reporte_${form.value.city.toLowerCase()}_${Date.now()}.pdf`
      generated.value = true
      // In mock mode we don't have a real PDF, just show success
    } else {
      const result = await SoapService.generateReport({
        city:     form.value.city,
        fromDate: form.value.fromDate + 'T00:00:00',
        toDate:   form.value.toDate + 'T23:59:59'
      })
      lastBase64       = result.pdfBase64
      fileName.value   = result.fileName
      downloadPdf(result.pdfBase64, result.fileName)
      generated.value  = true
    }
  } catch (err) {
    error.value = 'Error generando el reporte: ' + err.message
  } finally {
    loading.value = false
  }
}

function downloadPdf(base64, name) {
  const binary  = atob(base64)
  const bytes   = new Uint8Array(binary.length)
  for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i)
  const blob    = new Blob([bytes], { type: 'application/pdf' })
  const url     = URL.createObjectURL(blob)
  const a       = document.createElement('a')
  a.href        = url
  a.download    = name || 'reporte-iot.pdf'
  a.click()
  URL.revokeObjectURL(url)
}

function downloadAgain() {
  if (lastBase64) downloadPdf(lastBase64, fileName.value)
}
</script>

<style scoped>
.report          { max-width: 700px; margin: 0 auto; padding: 28px; }
.report h1       { font-size: 22px; font-weight: 800; color: #0f172a; }
.subtitle        { color: #64748b; margin-top: 6px; margin-bottom: 28px; font-size: 14px; }

.report-form     { background: white; border: 1px solid #e2e8f0;
                   border-radius: 16px; padding: 30px; display: flex;
                   flex-direction: column; gap: 20px; margin-bottom: 20px; }
.form-row        { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.form-group      { display: flex; flex-direction: column; gap: 6px; }
.form-group label { font-size: 13px; font-weight: 600; color: #334155; }
.form-group select,
.form-group input { padding: 10px 14px; border: 1px solid #cbd5e1;
                   border-radius: 10px; font-size: 14px; background: white; }
.form-group select:focus,
.form-group input:focus { outline: none; border-color: #3b82f6;
                          box-shadow: 0 0 0 3px rgba(59,130,246,0.1); }

.generate-btn    { padding: 14px; background: #0f172a; color: white;
                   border: none; border-radius: 10px; font-size: 15px;
                   font-weight: 600; cursor: pointer; transition: all 0.2s; }
.generate-btn:hover    { background: #1e293b; }
.generate-btn:disabled { opacity: 0.5; cursor: not-allowed; }

.success-box     { margin-top: 20px; background: #f0fdf4; border: 1px solid #bbf7d0;
                   border-radius: 14px; padding: 22px; display: flex; gap: 16px;
                   align-items: flex-start; }
.success-icon    { font-size: 28px; }
.success-title   { font-weight: 700; color: #15803d; font-size: 15px; }
.success-file    { font-size: 13px; color: #166534; margin-top: 4px; }
.download-btn    { display: inline-block; margin-top: 10px; padding: 8px 18px;
                   background: #15803d; color: white; border: none;
                   border-radius: 8px; cursor: pointer; font-size: 13px;
                   font-weight: 600; transition: all 0.2s; }
.download-btn:hover { background: #166534; }

.info-box        { margin-top: 24px; background: #f8fafc; border: 1px solid #e2e8f0;
                   border-radius: 14px; padding: 22px; }
.info-box h3     { font-size: 14px; font-weight: 700; color: #334155; margin-bottom: 12px; }
.info-box ol     { padding-left: 20px; font-size: 13px; color: #475569;
                   display: flex; flex-direction: column; gap: 8px; }

@media (max-width: 600px) {
  .form-row { grid-template-columns: 1fr; }
}
</style>
