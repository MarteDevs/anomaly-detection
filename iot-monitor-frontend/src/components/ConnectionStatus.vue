<template>
  <div class="conn-status" :class="connected ? 'conn-ok' : 'conn-fail'">
    <span class="dot"></span>
    {{ connected ? 'SOAP conectado' : 'Sin conexión SOAP' }}
  </div>
</template>

<script setup>
defineProps({ connected: { type: Boolean, default: false } })
</script>

<style scoped>
.conn-status { display: inline-flex; align-items: center; gap: 8px;
               font-size: 12px; font-weight: 600; padding: 6px 16px;
               border-radius: 20px; }
.conn-ok     { background: #f0fdf4; color: #16a34a; }
.conn-fail   { background: #fef2f2; color: #dc2626; }
.dot         { width: 8px; height: 8px; border-radius: 50%;
               background: currentColor; animation: pulse 2s infinite; }
@keyframes pulse {
  0%, 100% { opacity: 1; }
  50%       { opacity: 0.3; }
}
</style>
