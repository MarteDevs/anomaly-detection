<template>
  <div class="error-box">
    <span class="error-icon">⚠️</span>
    <div>
      <p class="error-title">Error</p>
      <p class="error-msg">{{ message }}</p>
    </div>
  </div>
</template>

<script setup>
defineProps({ message: { type: String, required: true } })
</script>

<style scoped>
.error-box   { display: flex; gap: 14px; align-items: flex-start;
               background: #fef2f2; border: 1px solid #fecaca;
               border-radius: 12px; padding: 18px; }
.error-icon  { font-size: 22px; }
.error-title { font-weight: 600; font-size: 14px; color: #dc2626; }
.error-msg   { font-size: 13px; color: #991b1b; margin-top: 2px; }
</style>
