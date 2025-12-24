<script setup>
import { onMounted, ref, watch } from 'vue'
import axios from 'axios'
import { useTeamSelection } from '../../composables/useTeamSelection'

const teams = ref([])
const roster = ref([])
const loading = ref(false)
const rosterLoading = ref(false)
const error = ref('')

const { selectedTeamId } = useTeamSelection()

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

const fetchTeams = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await axios.get('/api/teams')
    teams.value = response.data
  } catch (err) {
    console.error('加载失败', err)
    error.value = '加载数据失败'
  } finally {
    loading.value = false
  }
}

const fetchRoster = async () => {
  if (!selectedTeamId.value) {
    roster.value = []
    return
  }
  rosterLoading.value = true
  try {
    const response = await axios.get(`/api/teams/${selectedTeamId.value}/roster`)
    roster.value = response.data
  } catch (err) {
    console.error('加载失败', err)
  } finally {
    rosterLoading.value = false
  }
}

watch(selectedTeamId, () => {
  fetchRoster()
})

onMounted(() => {
  fetchTeams()
  fetchRoster()
})
</script>

<template>
  <section class="teams">
    <header class="header">
      <div>
        <h1>球队</h1>
        <p>查看所有球队</p>
      </div>
      <button class="ghost" type="button" @click="fetchTeams" :disabled="loading">
        {{ loading ? '加载中...' : '刷新' }}
      </button>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="card">
      <h2>球队</h2>
      <div class="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>名称</th>
              <th>教练</th>
              <th>联系方式</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="team in teams" :key="team.id">
              <td>{{ team.id }}</td>
              <td>{{ team.teamName }}</td>
              <td>{{ team.coachName }}</td>
              <td>{{ team.coachQq }}</td>
            </tr>
            <tr v-if="!teams.length">
              <td colspan="4" class="empty">暂无数据</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <section class="card">
      <div class="roster-header">
        <div>
          <h2>阵容</h2>
          <p>查看球队的球员阵容</p>
        </div>
        <div class="selector">
          <label for="rosterTeamSelect">球队</label>
          <select id="rosterTeamSelect" v-model="selectedTeamId">
            <option :value="null">请选择球队</option>
            <option v-for="team in teams" :key="team.id" :value="team.id">
              {{ team.teamName }}
            </option>
          </select>
        </div>
      </div>

      <div class="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>姓名</th>
              <th>位置</th>
              <th>能力</th>
              <th>潜力</th>
              <th>状态</th>
              <th>锁定</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="entry in roster" :key="entry.id">
              <td>{{ entry.player.name }}</td>
              <td>{{ formatPosition(entry.player.position) }}</td>
              <td>{{ entry.player.ability }}</td>
              <td>{{ entry.player.potential }}</td>
              <td>{{ formatStatus(entry.player.status) }}</td>
              <td>{{ entry.lockedTradeId ? `交易 #${entry.lockedTradeId}` : '-' }}</td>
            </tr>
            <tr v-if="!roster.length && !rosterLoading">
              <td colspan="6" class="empty">请先选择球队</td>
            </tr>
            <tr v-if="rosterLoading">
              <td colspan="6" class="empty">加载中...</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </section>
</template>

<style scoped>
.teams {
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

.ghost {
  background: transparent;
  border: 1px solid var(--border);
  color: var(--text);
  padding: 0.5rem 1rem;
  border-radius: 999px;
  cursor: pointer;
  box-shadow: none;
}

.card {
  background: var(--card);
  border: 1px solid var(--border);
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: var(--shadow);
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
  padding: 0.75rem 0.9rem;
  text-align: left;
  border-bottom: 1px solid var(--border);
}

th {
  background: rgba(17, 24, 39, 0.04);
  font-weight: 600;
}

.roster-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 1.2rem;
  flex-wrap: wrap;
  margin-bottom: 1rem;
}

.roster-header p {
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

.error {
  color: #b42318;
  font-weight: 600;
}

.empty {
  text-align: center;
  color: var(--muted);
}
</style>
