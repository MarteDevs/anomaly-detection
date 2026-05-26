<template>
  <NavBar />
  <main class="main-content">
    <router-view v-slot="{ Component }">
      <transition name="page-fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </main>
</template>

<script setup>
import NavBar from './components/NavBar.vue'
</script>

