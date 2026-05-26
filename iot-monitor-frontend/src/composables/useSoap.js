import { ref } from 'vue'
import { SoapService } from '../services/SoapService'
import { useToast }    from 'vue-toastification'

export function useSoap() {
  const data    = ref(null)
  const loading = ref(false)
  const error   = ref(null)
  const toast   = useToast()

  async function execute(soapFn) {
    loading.value = true
    error.value   = null
    try {
      data.value = await soapFn()
    } catch (err) {
      error.value = err.message || 'Error al conectar con el servicio SOAP'
      toast.error(error.value)
      console.error('[SOAP Error]', err)
    } finally {
      loading.value = false
    }
  }

  return { data, loading, error, execute }
}
