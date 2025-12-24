<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'

const teams = ref([])
const wallets = ref([])
const error = ref('')
const newTeam = ref({
  teamName: '',
  coachName: '',
  coachQq: '',
  initialBudget: 0
})
const editTeam = ref(null)
const adjustments = ref({})

const ensureAdjustment = (teamId) => {
  if (!adjustments.value[teamId]) {
    adjustments.value[teamId] = { amount: 0, reason: '' }
  }
  return adjustments.value[teamId]
}

const walletByTeamId = (teamId) => wallets.value.find((wallet) => wallet.teamId === teamId)

const fetchData = async () => {
  try {
    const [teamsRes, walletsRes] = await Promise.all([axios.get('/api/teams'), axios.get('/api/wallets')])
    teams.value = teamsRes.data
    wallets.value = walletsRes.data
    teams.value.forEach((team) => ensureAdjustment(team.id))
  } catch (err) {
    console.error('加载失败', err)
    error.value = '加载数据失败'
  }
}

const createTeam = async () => {
  error.value = ''
  try {
    await axios.post('/api/teams', newTeam.value)
    newTeam.value = { teamName: '', coachName: '', coachQq: '', initialBudget: 0 }
    fetchData()
  } catch (err) {
    console.error('创建失败', err)
    error.value = '创建球队失败'
  }
}

const startEdit = (team) => {
  editTeam.value = { ...team }
}

const cancelEdit = () => {
  editTeam.value = null
}

const saveEdit = async () => {
  if (!editTeam.value) return
  try {
    await axios.put(`/api/teams/${editTeam.value.id}`, editTeam.value)
    editTeam.value = null
    fetchData()
  } catch (err) {
    console.error('更新失败', err)
    error.value = '更新球队失败'
  }
}

const adjustWallet = async (teamId) => {
  const adjustment = adjustments.value[teamId]
  if (!adjustment) return
  try {
    await axios.post(`/api/wallets/${teamId}/adjust`, {
      amount: adjustment.amount,
      reason: adjustment.reason
    })
    adjustments.value[teamId] = { amount: 0, reason: '' }
    fetchData()
  } catch (err) {
    console.error('调整失败', err)
    error.value = '调整钱包失败'
  }
}

const formatFee = (value) => Number(value || 0).toLocaleString()

onMounted(() => {
  fetchData()
})
</script>

<template>
  <section class="teams">
    <header class="header">
      <div>
        <h1>球队管理</h1>
        <p>创建和管理球队及钱包</p>
      </div>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="card">
      <h2>新建球队</h2>
      <form class="form" @submit.prevent="createTeam">
        <input v-model="newTeam.teamName" placeholder="球队名称" required />
        <input v-model="newTeam.coachName" placeholder="教练名称" />
        <input v-model="newTeam.coachQq" placeholder="联系方式" />
        <input v-model.number="newTeam.initialBudget" type="number" min="0" placeholder="初始预算" />
        <button type="submit">创建</button>
      </form>
    </section>

    <section class="card" v-if="editTeam">
      <h2>编辑球队 #{{ editTeam.id }}</h2>
      <form class="form" @submit.prevent="saveEdit">
        <input v-model="editTeam.teamName" placeholder="球队名称" />
        <input v-model="editTeam.coachName" placeholder="教练名称" />
        <input v-model="editTeam.coachQq" placeholder="联系方式" />
        <div class="actions">
          <button type="submit">保存</button>
          <button type="button" class="ghost" @click="cancelEdit">取消</button>
        </div>
      </form>
    </section>

    <section class="card">
      <h2>球队和钱包</h2>
      <div class="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>名称</th>
              <th>教练</th>
              <th>可用</th>
              <th>冻结</th>
              <th>总额</th>
              <th>钱包调整</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="team in teams" :key="team.id">
              <td>{{ team.id }}</td>
              <td>{{ team.teamName }}</td>
              <td>{{ team.coachName }}</td>
              <td>{{ formatFee(walletByTeamId(team.id)?.available) }}</td>
              <td>{{ formatFee(walletByTeamId(team.id)?.reserved) }}</td>
              <td>
                {{ formatFee((walletByTeamId(team.id)?.available || 0) + (walletByTeamId(team.id)?.reserved || 0)) }}
              </td>
              <td class="adjust-cell">
                <input v-model.number="adjustments[team.id].amount" type="number" placeholder="调整金额" />
                <input v-model="adjustments[team.id].reason" type="text" placeholder="原因" />
                <button type="button" class="ghost" @click="adjustWallet(team.id)">调整</button>
              </td>
              <td class="actions">
                <button type="button" class="ghost" @click="startEdit(team)">编辑</button>
              </td>
            </tr>
            <tr v-if="!teams.length">
              <td colspan="8" class="empty">暂无数据</td>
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

.header h1 {
  margin: 0 0 0.4rem;
}

.header p {
  margin: 0;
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

.actions {
  display: flex;
  gap: 0.5rem;
}

.adjust-cell {
  display: grid;
  gap: 0.4rem;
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
}
</style>
