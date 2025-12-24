<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { useAuth } from '../../composables/useAuth'

const { register, clearAuth } = useAuth()
const router = useRouter()

const username = ref('')
const password = ref('')
const teamId = ref(null)
const teams = ref([])
const loading = ref(false)
const error = ref('')

const loadTeams = async () => {
  try {
    const response = await axios.get('/api/teams')
    teams.value = response.data
  } catch (err) {
    console.error('Failed to load teams', err)
  }
}

const submit = async () => {
  if (!username.value || !password.value || !teamId.value) {
    error.value = '用户名、密码和球队是必填项。'
    return
  }
  loading.value = true
  error.value = ''
  try {
    const data = await register({
      username: username.value,
      password: password.value,
      teamId: Number(teamId.value)
    })
    if (data?.user?.role !== 'USER') {
      clearAuth()
      error.value = '注册失败。'
      return
    }
    await router.push('/user')
  } catch (err) {
    error.value = err?.response?.data?.message || '注册失败。'
  } finally {
    loading.value = false
  }
}

onMounted(loadTeams)
</script>

<template>
  <section class="auth-page">
    <div class="auth-card">
      <h1>创建用户账号</h1>
      <p class="subtle">每个用户必须关联一个球队。</p>
      <form @submit.prevent="submit" class="auth-form">
        <label>
          用户名
          <input v-model="username" type="text" autocomplete="username" />
        </label>
        <label>
          密码
          <input v-model="password" type="password" autocomplete="new-password" />
        </label>
        <label>
          球队
          <select v-model="teamId">
            <option :value="null">选择一个球队</option>
            <option v-for="team in teams" :key="team.id" :value="team.id">
              {{ team.teamName }}
            </option>
          </select>
        </label>
        <button type="submit" :disabled="loading">
          {{ loading ? '创建中...' : '创建账号' }}
        </button>
      </form>
      <p v-if="error" class="error">{{ error }}</p>
      <div class="links">
        <span>已有账号？</span>
        <RouterLink to="/user/login">登录</RouterLink>
      </div>
    </div>
  </section>
</template>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 2rem;
}

.auth-card {
  width: min(460px, 92vw);
  padding: 2rem;
  border-radius: 20px;
  background: var(--card);
  border: 1px solid var(--border);
  box-shadow: var(--shadow);
  display: grid;
  gap: 1.2rem;
}

.subtle {
  margin: 0;
  color: var(--muted);
}

.auth-form {
  display: grid;
  gap: 1rem;
}

label {
  display: grid;
  gap: 0.4rem;
  font-size: 0.9rem;
  color: var(--muted);
}

input,
select {
  padding: 0.6rem 0.8rem;
  border-radius: 10px;
  border: 1px solid var(--border);
  background: #fff;
}

button {
  padding: 0.7rem 1rem;
  border-radius: 999px;
  border: none;
  background: #c26b2e;
  color: #fff;
  font-weight: 600;
  cursor: pointer;
}

button:disabled {
  opacity: 0.7;
  cursor: default;
}

.error {
  color: #b42318;
  font-weight: 600;
  margin: 0;
}

.links {
  display: flex;
  gap: 0.5rem;
  font-size: 0.9rem;
  color: var(--muted);
}
</style>
