<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const players = ref([])
const loading = ref(false)
const error = ref('')

const positionLabels = {
  Forward: '前锋',
  Midfielder: '中场',
  Defender: '后卫',
  Goalkeeper: '门将'
}

const statusLabels = {
  NORMAL: '正常',
  FROZEN: '冻结'
}

const formatPosition = (value) => positionLabels[value] || value || '-'
const formatStatus = (value) => statusLabels[value] || value || '-'

const fetchPlayers = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.get('/api/players')
    players.value = response.data
  } catch (err) {
    console.error('加载失败', err)
    error.value = '加载数据失败'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchPlayers()
})
</script>

<template>
  <section class="players">
    <header class="header">
      <div>
        <h1>球员</h1>
        <p>查看所有球员的信息</p>
      </div>
      <button class="ghost" type="button" @click="fetchPlayers" :disabled="loading">
        {{ loading ? '加载中...' : '刷新' }}
      </button>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <div class="players-grid">
      <div v-for="player in players" :key="player.id" class="player-card">
        <div class="player-image">
          <img v-if="player.imageUrl" :src="player.imageUrl" :alt="player.name" />
          <div v-else class="placeholder-image">
            <span>{{ player.name ? player.name.charAt(0) : '?' }}</span>
          </div>
        </div>
        <div class="player-info">
          <div class="player-header">
            <h3 class="player-name">{{ player.name }}</h3>
            <span class="player-position">{{ formatPosition(player.position) }}</span>
          </div>
          <p class="player-desc">{{ player.description || '暂无描述' }}</p>
          <div class="player-stats">
            <div class="stat-item">
              <span class="stat-label">年龄</span>
              <span class="stat-value">{{ player.age }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">能力</span>
              <span class="stat-value">{{ player.ability }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">潜力</span>
              <span class="stat-value">{{ player.potential }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">状态</span>
              <span class="stat-value">{{ formatStatus(player.status) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
    <div v-if="!players.length && !loading" class="empty">暂无数据</div>
  </section>
</template>

<style scoped>
.players {
  display: grid;
  gap: 1.5rem;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 1rem;
}

.header h1 {
  margin: 0 0 0.4rem;
}

.header p {
  margin: 0;
  color: var(--muted);
}

.players-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 1.5rem;
}

.player-card {
  background: var(--card);
  border: 1px solid var(--border);
  border-radius: 16px;
  overflow: hidden;
  box-shadow: var(--shadow);
  transition: transform 0.2s;
}

.player-card:hover {
  transform: translateY(-4px);
}

.player-image {
  width: 100%;
  height: 200px;
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.player-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.placeholder-image {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e5e7eb;
  color: #9ca3af;
  font-size: 3rem;
  font-weight: 600;
}

.player-info {
  padding: 1.2rem;
}

.player-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 0.5rem;
}

.player-name {
  font-size: 1.1rem;
  font-weight: 600;
  margin: 0;
  color: var(--text);
}

.player-position {
  font-size: 0.75rem;
  color: var(--primary);
  background: rgba(59, 130, 246, 0.1);
  padding: 0.2rem 0.6rem;
  border-radius: 20px;
  font-weight: 500;
}

.player-desc {
  font-size: 0.85rem;
  color: var(--muted);
  margin: 0 0 1rem;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 2.6em;
}

.player-stats {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.8rem;
  padding-top: 1rem;
  border-top: 1px solid var(--border);
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.stat-label {
  font-size: 0.75rem;
  color: var(--muted);
}

.stat-value {
  font-weight: 600;
  color: var(--text);
}

.ghost {
  background: transparent;
  border: 1px solid var(--border);
  color: var(--text);
  box-shadow: none;
}

.error {
  color: #b42318;
  font-weight: 600;
}

.empty {
  text-align: center;
  color: var(--muted);
  padding: 2rem;
}
</style>
