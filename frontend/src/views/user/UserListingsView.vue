<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const listings = ref([])
const loading = ref(false)
const error = ref('')

const fetchListings = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.get('/api/listings')
    listings.value = response.data
  } catch (err) {
    console.error('加载失败', err)
    error.value = '加载数据失败'
  } finally {
    loading.value = false
  }
}

const formatFee = (value) => Number(value || 0).toLocaleString()

onMounted(() => {
  fetchListings()
})
</script>

<template>
  <section class="listings">
    <header class="header">
      <div>
        <h1>当前挂牌</h1>
        <p>查看所有正在挂牌的球员</p>
      </div>
      <button class="ghost" type="button" @click="fetchListings" :disabled="loading">
        {{ loading ? '加载中...' : '刷新' }}
      </button>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <div class="table-wrapper">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>球员</th>
            <th>球队</th>
            <th>价格</th>
            <th>备注</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="listing in listings" :key="listing.id">
            <td>{{ listing.id }}</td>
            <td>{{ listing.player.name }}</td>
            <td>{{ listing.team.teamName }}</td>
            <td>{{ formatFee(listing.recommendedFee) }}</td>
            <td>{{ listing.remark || '-' }}</td>
          </tr>
          <tr v-if="!listings.length">
            <td colspan="5" class="empty">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<style scoped>
.listings {
  display: grid;
  gap: 1.5rem;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 1rem;
  flex-wrap: wrap;
}

.header h1 {
  margin: 0 0 0.4rem;
}

.header p {
  margin: 0;
  color: var(--muted);
}

.ghost {
  background: transparent;
  border: 1px solid var(--border);
  color: var(--text);
  padding: 0.5rem 1rem;
  border-radius: 999px;
  cursor: pointer;
  box-shadow: none;
}

.error {
  color: #b42318;
  font-weight: 600;
}

.table-wrapper {
  overflow-x: auto;
  background: var(--card);
  border-radius: 12px;
  border: 1px solid var(--border);
}

table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  padding: 0.75rem 0.9rem;
  text-align: left;
  border-bottom: 1px solid var(--border);
}

th {
  background: rgba(17, 24, 39, 0.04);
  font-weight: 600;
}

.empty {
  text-align: center;
  color: var(--muted);
}
</style>
