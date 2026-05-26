<template>
  <div class="report">
    <div class="report-header">
      <FileText :size="24" class="header-icon" />
      <h1>Generar Reporte Meteorológico y Sísmico</h1>
    </div>
    <p class="subtitle">El reporte consolida lecturas de sensores, anomalías climáticas detectadas por Isolation Forest y el historial sísmico de la región.</p>

    <div class="report-form glass-panel">
      <div class="form-group">
        <label>Región / Departamento</label>
        <select v-model="form.city">
          <option v-for="d in departments" :key="d.code" :value="d.name">
            {{ d.name }}
          </option>
        </select>
      </div>

      <div class="form-row">
        <div class="form-group">
          <label>Fecha de Inicio</label>
          <div class="input-wrapper">
            <Calendar :size="14" class="input-icon" />
            <input type="date" v-model="form.fromDate" :max="today" />
          </div>
        </div>

        <div class="form-group">
          <label>Fecha de Fin</label>
          <div class="input-wrapper">
            <Calendar :size="14" class="input-icon" />
            <input type="date" v-model="form.toDate" :max="today" />
          </div>
        </div>
      </div>

      <button class="generate-btn" @click="generatePdf" :disabled="loading">
        <Download :size="16" v-if="!loading" />
        <span>{{ loading ? 'Generando PDF...' : 'Generar y Descargar Reporte' }}</span>
      </button>
    </div>

    <ErrorMessage v-if="error" :message="error" />

    <!-- Success -->
    <div v-if="generated" class="success-box">
      <div class="success-icon-wrapper">
        <CheckCircle2 :size="24" class="success-icon" />
      </div>
      <div class="success-content">
        <p class="success-title">Reporte generado correctamente</p>
        <p class="success-file">{{ fileName }}</p>
        <button class="download-btn" @click="downloadAgain">
          <Download :size="12" />
          <span>Descargar de nuevo</span>
        </button>
      </div>
    </div>

    <!-- Info box -->
    <div class="info-box glass-panel">
      <div class="info-title">
        <Info :size="14" class="info-icon" />
        <h3>¿Cómo funciona el proceso de generación?</h3>
      </div>
      <ol>
        <li>Selecciona la región y el rango de fechas para el análisis.</li>
        <li>El motor del backend compila todas las lecturas de sensores climáticos y sismicidad histórica en la base de datos PostgreSQL.</li>
        <li>Utilizando la librería <strong>iText</strong>, el servidor genera un documento PDF certificado y lo codifica en Base64.</li>
        <li>La respuesta viaja de forma segura encapsulada en el cuerpo XML de SOAP. El cliente frontend decodifica el Base64 y dispara la descarga en el navegador de manera inmediata.</li>
      </ol>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { SoapService }   from '../services/SoapService'
import { useDepartment } from '../composables/useDepartment'
import ErrorMessage      from '../components/ErrorMessage.vue'
import { FileText, Calendar, Download, Info, CheckCircle2 } from '@lucide/vue'

const { departments, selectedDepartment } = useDepartment()

const form = ref({
  city:     selectedDepartment.value.name,
  fromDate: new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
  toDate:   new Date().toISOString().split('T')[0]
})

watch(selectedDepartment, (newDept) => {
  form.value.city = newDept.name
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
.report-header   { display: flex; align-items: center; gap: 10px; margin-bottom: 6px; }
.header-icon     { color: #10b981; }
.report h1       { font-size: 22px; font-weight: 800; color: #ffffff; margin: 0; }
.subtitle        { color: #9ca3af; margin-bottom: 28px; font-size: 14px; line-height: 1.5; }

.report-form     { padding: 30px; display: flex; flex-direction: column; gap: 20px; margin-bottom: 24px; }
.form-row        { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.form-group      { display: flex; flex-direction: column; gap: 6px; }
.form-group label { font-size: 13px; font-weight: 600; color: #9ca3af; }
.form-group select,
.form-group input { width: 100%; padding: 10px 14px; border: 1px solid rgba(255, 255, 255, 0.08);
                   border-radius: 10px; font-size: 14px; background: #0f172a; color: #ffffff; outline: none; }
.form-group select:focus,
.form-group input:focus { border-color: #3b82f6; }

.input-wrapper   { position: relative; display: flex; align-items: center; }
.input-icon      { position: absolute; right: 14px; color: #6b7280; pointer-events: none; }

.generate-btn    { display: inline-flex; align-items: center; justify-content: center; gap: 8px;
                   padding: 14px; background: #10b981; color: #ffffff;
                   border: none; border-radius: 10px; font-size: 14px;
                   font-weight: 600; cursor: pointer; transition: all 0.2s;
                   box-shadow: 0 0 15px rgba(16, 185, 129, 0.2); }
.generate-btn:hover    { background: #059669; }
.generate-btn:disabled { opacity: 0.5; cursor: not-allowed; }

.success-box     { margin-bottom: 24px; background: rgba(16, 185, 129, 0.08); border: 1px solid rgba(16, 185, 129, 0.15);
                   border-radius: 14px; padding: 20px; display: flex; gap: 16px;
                   align-items: flex-start; }
.success-icon-wrapper { display: flex; align-items: center; justify-content: center;
                       width: 40px; height: 40px; border-radius: 50%; background: rgba(16, 185, 129, 0.1); }
.success-icon    { color: #10b981; }
.success-title   { font-weight: 700; color: #10b981; font-size: 14px; }
.success-file    { font-size: 13px; color: #9ca3af; margin-top: 4px; }
.download-btn    { display: inline-flex; align-items: center; gap: 6px; margin-top: 10px; padding: 8px 16px;
                   background: #10b981; color: #ffffff; border: none;
                   border-radius: 8px; cursor: pointer; font-size: 12px;
                   font-weight: 600; transition: all 0.2s; }
.download-btn:hover { background: #059669; }

.info-box        { padding: 22px; }
.info-title      { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.info-icon       { color: #3b82f6; }
.info-box h3     { font-size: 14px; font-weight: 700; color: #ffffff; margin: 0; }
.info-box ol     { padding-left: 20px; font-size: 13px; color: #9ca3af;
                   display: flex; flex-direction: column; gap: 8px; line-height: 1.6; }

@media (max-width: 600px) {
  .form-row { grid-template-columns: 1fr; }
}
</style>

