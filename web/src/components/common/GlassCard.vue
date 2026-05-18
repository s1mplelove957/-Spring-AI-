<template>
  <div class="glass-card" :style="{ padding: padding, ...customStyle }">
    <slot />
  </div>
</template>

<script setup>
defineProps({
  padding: { type: String, default: '20px' },
  customStyle: { type: Object, default: () => ({}) },
})
</script>
