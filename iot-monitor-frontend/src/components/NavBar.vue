<template>
  <nav class="navbar">
    <router-link to="/" class="brand">
      🌍 IoT Monitor Lima
    </router-link>
    <div class="nav-links">
      <router-link to="/">           📡 Sensores    </router-link>
      <router-link to="/dashboard">  📊 Dashboard   </router-link>
      <router-link to="/predictions">🔮 Predicciones</router-link>
      <router-link to="/report">     📄 Reportes    </router-link>
    </div>
  </nav>
</template>

<style scoped>
.navbar          { display: flex; justify-content: space-between; align-items: center;
                   padding: 0 28px; height: 60px; background: #0f172a;
                   position: sticky; top: 0; z-index: 100;
                   box-shadow: 0 1px 3px rgba(0,0,0,0.3); }
.brand           { font-weight: 800; font-size: 17px; color: #f1f5f9;
                   text-decoration: none; letter-spacing: -0.02em; }
.nav-links       { display: flex; gap: 4px; }
.nav-links a     { color: #94a3b8; text-decoration: none; font-size: 13px;
                   font-weight: 500; padding: 8px 16px; border-radius: 8px;
                   transition: all 0.2s ease; }
.nav-links a:hover { color: #e2e8f0; background: #1e293b; }
.nav-links a.router-link-exact-active { color: #ffffff; background: #334155; }
@media (max-width: 640px) {
  .navbar        { flex-direction: column; height: auto; padding: 12px 16px; gap: 10px; }
  .nav-links     { gap: 2px; flex-wrap: wrap; justify-content: center; }
  .nav-links a   { font-size: 12px; padding: 6px 10px; }
}
</style>
