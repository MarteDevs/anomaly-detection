<template>
  <div class="spinner-wrap">
    <div class="spinner"></div>
    <p v-if="message">{{ message }}</p>
  </div>
</template>

<script setup>
defineProps({ message: { type: String, default: '' } })
</script>

<style scoped>
.spinner-wrap { display: flex; flex-direction: column; align-items: center;
                justify-content: center; padding: 48px; gap: 16px; }
.spinner      { width: 40px; height: 40px; border: 3px solid #e2e8f0;
                border-top-color: #3b82f6; border-radius: 50%;
                animation: spin 0.7s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }
p             { color: #64748b; font-size: 14px; }
</style>
