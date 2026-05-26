<template>
  <div class="not-found">
    <div class="nf-content">
      <span class="nf-code">404</span>
      <h1>Página no encontrada</h1>
      <p>La ruta que buscas no existe en el sistema de monitoreo.</p>
      <router-link to="/" class="nf-btn">← Volver al inicio</router-link>
    </div>
  </div>
</template>

<style scoped>
.not-found   { display: flex; justify-content: center; align-items: center;
               min-height: calc(100vh - 60px); padding: 24px; }
.nf-content  { text-align: center; }
.nf-code     { font-size: 100px; font-weight: 900; color: #e2e8f0;
               line-height: 1; letter-spacing: -0.05em; }
.nf-content h1 { font-size: 24px; font-weight: 700; color: #1e293b; margin-top: 8px; }
.nf-content p  { font-size: 14px; color: #64748b; margin-top: 8px; }
.nf-btn      { display: inline-block; margin-top: 24px; padding: 12px 24px;
               background: #0f172a; color: white; border-radius: 10px;
               font-weight: 600; font-size: 14px; text-decoration: none;
               transition: all 0.2s; }
.nf-btn:hover { background: #1e293b; }
</style>
