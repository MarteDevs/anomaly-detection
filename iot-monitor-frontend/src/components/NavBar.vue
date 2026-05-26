<template>
  <nav class="navbar">
    <div class="brand-group">
      <router-link to="/" class="brand">
        <Globe :size="20" class="brand-icon" />
        <span>Sismoclima Perú</span>
      </router-link>
      <div class="dept-selector-wrapper">
        <select 
          :value="selectedDepartment.code" 
          @change="e => setDepartment(e.target.value)" 
          class="dept-select"
        >
          <option v-for="d in departments" :key="d.code" :value="d.code">
            {{ d.name }}
          </option>
        </select>
      </div>
    </div>
    <div class="nav-links">
      <router-link to="/">
        <Radio :size="15" class="nav-icon" />
        <span>Estaciones</span>
      </router-link>
      <router-link to="/dashboard">
        <BarChart3 :size="15" class="nav-icon" />
        <span>Dashboard</span>
      </router-link>
      <router-link to="/predictions">
        <Compass :size="15" class="nav-icon" />
        <span>Predicciones</span>
      </router-link>
      <router-link to="/sismicidad">
        <Activity :size="15" class="nav-icon" />
        <span>Sismicidad</span>
      </router-link>
      <router-link to="/report">
        <FileText :size="15" class="nav-icon" />
        <span>Reportes</span>
      </router-link>
    </div>
  </nav>
</template>

<script setup>
import { Globe, Radio, BarChart3, Compass, FileText, Activity } from '@lucide/vue'
import { useDepartment } from '../composables/useDepartment'
const { departments, selectedDepartment, setDepartment } = useDepartment()
</script>

<style scoped>
.navbar          { display: flex; justify-content: space-between; align-items: center;
                   padding: 0 28px; height: 60px; background: #0f172a;
                   position: sticky; top: 0; z-index: 100;
                   box-shadow: 0 1px 3px rgba(0,0,0,0.3); }
.brand-group     { display: flex; align-items: center; gap: 20px; }
.brand           { display: flex; align-items: center; gap: 8px;
                   font-weight: 800; font-size: 17px; color: #f1f5f9;
                   text-decoration: none; letter-spacing: -0.02em; }
.brand-icon      { color: #3b82f6; }
.dept-select     { background: #1e293b; color: #f8fafc; border: 1px solid #334155;
                   padding: 6px 12px; border-radius: 8px; font-size: 13px; font-weight: 600;
                   outline: none; cursor: pointer; transition: all 0.2s ease; }
.dept-select:hover { border-color: #3b82f6; background: #334155; }
.nav-links       { display: flex; gap: 6px; }
.nav-links a     { display: flex; align-items: center; gap: 6px;
                   color: #94a3b8; text-decoration: none; font-size: 13px;
                   font-weight: 500; padding: 8px 14px; border-radius: 8px;
                   transition: all 0.2s ease; }
.nav-links a:hover { color: #e2e8f0; background: #1e293b; }
.nav-links a.router-link-exact-active { color: #ffffff; background: #334155; }

@media (max-width: 768px) {
  .brand-group   { gap: 10px; }
}

@media (max-width: 640px) {
  .navbar        { flex-direction: column; height: auto; padding: 12px 16px; gap: 10px; }
  .brand-group   { flex-direction: column; width: 100%; align-items: center; gap: 8px; }
  .nav-links     { gap: 2px; flex-wrap: wrap; justify-content: center; }
  .nav-links a   { font-size: 12px; padding: 6px 10px; }
}
</style>
