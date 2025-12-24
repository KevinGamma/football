import { computed, ref } from 'vue'
import axios from 'axios'

const STORAGE_KEY = 'football.auth'

const loadStored = () => {
  if (typeof window === 'undefined') return null
  const raw = window.localStorage.getItem(STORAGE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch (err) {
    console.error('Failed to parse auth storage', err)
    return null
  }
}

const authState = ref(loadStored())

const applyToken = (token) => {
  if (token) {
    axios.defaults.headers.common.Authorization = `Bearer ${token}`
  } else {
    delete axios.defaults.headers.common.Authorization
  }
}

applyToken(authState.value?.token)

const persist = (value) => {
  if (typeof window === 'undefined') return
  if (!value) {
    window.localStorage.removeItem(STORAGE_KEY)
  } else {
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(value))
  }
}

const setAuth = (value) => {
  authState.value = value
  persist(value)
  applyToken(value?.token)
}

const clearAuth = () => {
  authState.value = null
  persist(null)
  applyToken(null)
}

const login = async (payload) => {
  const response = await axios.post('/api/auth/login', payload)
  setAuth(response.data)
  return response.data
}

const register = async (payload) => {
  const response = await axios.post('/api/auth/register', payload)
  setAuth(response.data)
  return response.data
}

const logout = async () => {
  try {
    await axios.post('/api/auth/logout')
  } finally {
    clearAuth()
  }
}

export const initAuth = () => {
  applyToken(authState.value?.token)
}

export const useAuth = () => {
  const isAuthenticated = computed(() => !!authState.value?.token)
  const role = computed(() => authState.value?.user?.role || '')
  const isAdmin = computed(() => role.value === 'ADMIN')
  const isUser = computed(() => role.value === 'USER')
  const teamId = computed(() => authState.value?.user?.teamId ?? null)

  return {
    auth: authState,
    isAuthenticated,
    isAdmin,
    isUser,
    teamId,
    login,
    register,
    logout,
    setAuth,
    clearAuth
  }
}
