<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuth } from '../../composables/useAuth'

const { login, clearAuth } = useAuth()
const router = useRouter()

const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')

const submit = async () => {
  if (!username.value || !password.value) {
    error.value = '用户名和密码是必填项。'
    return
  }
  loading.value = true
  error.value = ''
  try {
    const data = await login({ username: username.value, password: password.value })
    if (data?.user?.role !== 'USER') {
      clearAuth()
      error.value = '该账号不是用户账号。'
      return
    }
    await router.push('/user')
  } catch (err) {
    error.value = err?.response?.data?.message || '登录失败。'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="auth-page">
    <div class="auth-card">
      <h1>用户登录</h1>
      <p class="subtle">登录以管理您的球队。</p>
      <form @submit.prevent="submit" class="auth-form">
        <label>
          用户名
          <input v-model="username" type="text" autocomplete="username" />
        </label>
        <label>
          密码
          <input v-model="password" type="password" autocomplete="current-password" />
        </label>
        <button type="submit" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>
      <p v-if="error" class="error">{{ error }}</p>
      <div class="links">
        <span>新用户？</span>
        <RouterLink to="/user/register">创建账号</RouterLink>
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
  width: min(420px, 92vw);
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

input {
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
