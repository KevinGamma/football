<script setup>
import { RouterView } from 'vue-router'
import { onMounted, onUnmounted } from 'vue'

let eventSource = null

onMounted(() => {
  eventSource = new EventSource('/api/events/stream')

  eventSource.onmessage = (event) => {
    console.log('收到新事件:', event.data)
    alert('通知: ' + event.data)
  }

  eventSource.onerror = (error) => {
    console.error('EventSource 连接失败:', error)
    eventSource.close()
  }
})

onUnmounted(() => {
  if (eventSource) {
    eventSource.close()
  }
})
</script>

<template>
  <RouterView />
</template>
