<script setup>
import { onMounted, ref, watch } from 'vue'
import axios from 'axios'

const players = ref([])
const teams = ref([])
const ownerships = ref([])
const filterTeamId = ref(null)
const error = ref('')
const assignForm = ref({
  playerId: null,
  teamId: null,
  force: false
})

const fetchData = async () => {
  try {
    const [playersRes, teamsRes] = await Promise.all([axios.get('/api/players'), axios.get('/api/teams')])
    players.value = playersRes.data
    teams.value = teamsRes.data
  } catch (err) {
    console.error('加载失败', err)
    error.value = '加载数据失败'
  }
}

const fetchOwnerships = async () => {
  try {
    const params = {}
    if (filterTeamId.value) {
      params.teamId = filterTeamId.value
    }
    const response = await axios.get('/api/ownerships', { params })
    ownerships.value = response.data
  } catch (err) {
    console.error('加载失败', err)
    error.value = '加载归属失败'
  }
}

const assignPlayer = async () => {
  error.value = ''
  try {
    await axios.post('/api/ownerships/assign', assignForm.value)
    assignForm.value = { playerId: null, teamId: assignForm.value.teamId, force: false }
    fetchOwnerships()
  } catch (err) {
    console.error('分配失败', err)
    error.value = '分配球员失败'
  }
}

watch(filterTeamId, () => {
  fetchOwnerships()
})

onMounted(() => {
  fetchData()
  fetchOwnerships()
})
</script>

<template>
  <section class="ownerships">
    <header class="header">
      <div>
        <h1>归属管理</h1>
        <p>管理球员和球队的归属关系</p>
      </div>
      <div class="selector">
        <label for="teamFilter">筛选球队</label>
        <select id="teamFilter" v-model="filterTeamId">
          <option :value="null">全部球队</option>
          <option v-for="team in teams" :key="team.id" :value="team.id">
            {{ team.teamName }}
          </option>
        </select>
      </div>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="card">
      <h2>分配球员</h2>
      <form class="form" @submit.prevent="assignPlayer">
        <select v-model="assignForm.playerId" required>
          <option :value="null">选择球员</option>
          <option v-for="player in players" :key="player.id" :value="player.id">
            {{ player.name }}
          </option>
        </select>
        <select v-model="assignForm.teamId" required>
          <option :value="null">选择球队</option>
          <option v-for="team in teams" :key="team.id" :value="team.id">
            {{ team.teamName }}
          </option>
        </select>
        <label class="checkbox">
          <input v-model="assignForm.force" type="checkbox" />
          强制分配（覆盖现有归属）
        </label>
        <button type="submit">分配</button>
      </form>
    </section>

    <section class="card">
      <h2>归属列表</h2>
      <div class="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>球员</th>
              <th>球队</th>
              <th>锁定交易</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="ownership in ownerships" :key="ownership.id">
              <td>{{ ownership.player.name }}</td>
              <td>{{ ownership.team.teamName }}</td>
              <td>{{ ownership.lockedTradeId || '-' }}</td>
            </tr>
            <tr v-if="!ownerships.length">
              <td colspan="3" class="empty">暂无数据</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </section>
</template>

<style scoped>
.ownerships {
  display: grid;
  gap: 1.8rem;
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

.selector {
  display: grid;
  gap: 0.4rem;
}

.selector label {
  font-size: 0.85rem;
  color: var(--muted);
}

.card {
  background: var(--card);
  border: 1px solid var(--border);
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: var(--shadow);
}

.form {
  display: grid;
  gap: 0.8rem;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
}

.checkbox {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  font-size: 0.9rem;
  color: var(--muted);
}

.table-wrapper {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th,
td {
  padding: 0.7rem 0.8rem;
  text-align: left;
  border-bottom: 1px solid var(--border);
}

th {
  background: rgba(17, 24, 39, 0.04);
  font-weight: 600;
}

.error {
  color: #b42318;
  font-weight: 600;
}

.empty {
  text-align: center;
  color: var(--muted);
}
</style>
