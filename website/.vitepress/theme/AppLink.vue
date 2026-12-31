<script setup lang="ts">
import { computed } from 'vue'
import { withBase } from 'vitepress'

const props = defineProps<{
  href: string
}>()

const resolvedHref = computed(() => {
  if (/^(https?:|mailto:|tel:|#)/.test(props.href)) {
    return props.href
  }
  return withBase(props.href)
})
</script>

<template>
  <a :href="resolvedHref"><slot /></a>
</template>
