<script setup>
import { ref } from 'vue'

defineProps({
  msg: String
})

const count = ref(0)
</script>

<template>
  <h1>{{ msg }}</h1>

  <div class="card">
    <button type="button" @click="count++">???? {{ count }}</button>
    <p>
      ??
      <code>components/HelloWorld.vue</code> ??? HMR
    </p>
  </div>

  <p>
    ??
    <a href="https://vuejs.org/guide/quick-start.html#local" target="_blank">create-vue</a>
    ????
  </p>
  <p>
    ???? IDE ???????
    <a
      href="https://vuejs.org/guide/scaling-up/tooling.html#ide-support"
      target="_blank"
      >Vue ????</a
    >?
  </p>
  <p class="read-the-docs">?? Vite ? Vue ??????</p>
</template>

<style scoped>
.read-the-docs {
  color: #888;
}
</style>
