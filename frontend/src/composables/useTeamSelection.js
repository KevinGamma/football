import { computed, ref, watch } from 'vue'
import { useAuth } from './useAuth'

const STORAGE_KEY = 'football.selectedTeamId'

export const useTeamSelection = () => {
  const { auth } = useAuth()
  const storedTeamId = ref(null)

  if (typeof window !== 'undefined') {
    const stored = window.localStorage.getItem(STORAGE_KEY)
    if (stored) {
      const parsed = Number(stored)
      storedTeamId.value = Number.isNaN(parsed) ? null : parsed
    }
  }

  watch(auth, (value) => {
    if (value?.user?.role === 'USER') {
      storedTeamId.value = value.user.teamId ?? null
    }
  }, { immediate: true })

  watch(storedTeamId, (value) => {
    if (typeof window === 'undefined') return
    if (auth.value?.user?.role === 'USER') return
    if (value == null) {
      window.localStorage.removeItem(STORAGE_KEY)
    } else {
      window.localStorage.setItem(STORAGE_KEY, String(value))
    }
  })

  const selectedTeamId = computed({
    get: () => {
      if (auth.value?.user?.role === 'USER') {
        return auth.value.user.teamId ?? null
      }
      return storedTeamId.value
    },
    set: (value) => {
      if (auth.value?.user?.role === 'USER') {
        storedTeamId.value = auth.value.user.teamId ?? null
      } else {
        storedTeamId.value = value
      }
    }
  })

  return { selectedTeamId }
}
