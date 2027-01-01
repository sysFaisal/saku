<script setup lang="ts">
defineProps<{
  icon: string
  color: string
  box?: string
  iconSize?: string
}>()
</script>

<template>
  <span
    class="chip"
    :class="box ?? 'size-10'"
    :style="{ backgroundColor: color + '1a', color: color }"
  >
    <UIcon :name="icon" :class="iconSize ?? 'size-5'" />
  </span>
</template>
