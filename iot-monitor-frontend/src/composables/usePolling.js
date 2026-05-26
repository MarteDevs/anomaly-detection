import { ref, onMounted, onUnmounted } from 'vue'

export function usePolling(fn, intervalMs = 5000) {
  const isPolling = ref(false)
  let   timer     = null

  function start() {
    if (isPolling.value) return
    isPolling.value = true
    fn()
    timer = setInterval(fn, intervalMs)
  }

  function stop() {
    isPolling.value = false
    if (timer) clearInterval(timer)
  }

  onMounted(start)
  onUnmounted(stop)

  return { isPolling, start, stop }
}
