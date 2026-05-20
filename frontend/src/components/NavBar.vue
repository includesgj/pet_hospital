<template>
  <nav class="nav-bar">
    <router-link to="/pets" class="brand">宠医管理系统</router-link>
    <router-link to="/pets" :class="{ active: route.path.startsWith('/pets') }">宠物管理</router-link>
    <router-link to="/vaccines" :class="{ active: route.path.startsWith('/vaccines') }">疫苗管理</router-link>
    <router-link to="/appointments" :class="{ active: route.path.startsWith('/appointments') }">预约管理</router-link>
  </nav>
</template>

<script setup>
import { useRoute } from 'vue-router'

const route = useRoute()
</script>
