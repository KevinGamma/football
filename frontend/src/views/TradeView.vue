<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import axios from 'axios'
import { useTeamSelection } from '../composables/useTeamSelection'

const { selectedTeamId } = useTeamSelection()

const tradeRequest = ref({
  fromTeamId: null,
  toTeamId: null,
  fee: 0,
  outPlayer1Id: null,
  outPlayer2Id: null,
  inPlayer1Id: null,
  inPlayer2Id: null
})

const teams = ref([])
const fromRoster = ref([])
const toRoster = ref([])
const myTrades = ref([])
const tradeStatusFilter = ref('ALL')
const error = ref('')

const tradeStatusLabels = {
  SUBMITTED: '待审',
  APPROVED: '通过',
  REJECTED: '拒绝'
}

const tradeErrorLabels = {
  INSUFFICIENT_AVAILABLE: '余额不足',
  PLAYER_LOCKED: '球员已锁定',
  PLAYER_FROZEN: '球员已冻结',
  PLAYER_OWNERSHIP_MISMATCH: '球员归属不匹配',
  TRADE_NOT_SUBMITTED: '交易未提交',
  FEE_NEGATIVE: '交易费用不能为负',
  OUT_PLAYER_REQUIRED: '需要卖出球员',
  TEAM_REQUIRED: '球队不能为空'
}

const formatTradeStatus = (value) => tradeStatusLabels[value] || value || '-'

const resolveTradeError = (err) => {
  const raw = err?.response?.data?.message || err?.response?.data || err?.message || ''
  if (typeof raw !== 'string' || !raw) return '交易提交失败'
  const [code, detail] = raw.split(':')
  const mapped = tradeErrorLabels[code]
  if (!mapped) return '交易提交失败'
  if (detail && detail.trim()) {
    return `${mapped}：${detail.trim()}`
  }
  return mapped
}

const fetchTeams = async () => {
  try {
    const response = await axios.get('/api/teams')
    teams.value = response.data
  } catch (err) {
    console.error('加载失败', err)
  }
}

const fetchRoster = async (teamId, targetRef) => {
  if (!teamId) {
    targetRef.value = []
    return
  }
  try {
    const response = await axios.get(`/api/teams/${teamId}/roster`)
    targetRef.value = response.data
  } catch (err) {
    console.error('加载失败', err)
  }
}

const fetchMyTrades = async () => {
  if (!selectedTeamId.value) {
    myTrades.value = []
    return
  }
  try {
    const params = {}
    if (tradeStatusFilter.value !== 'ALL') {
      params.status = tradeStatusFilter.value
    }
    const response = await axios.get(`/api/trades/team/${selectedTeamId.value}`, { params })
    myTrades.value = response.data
  } catch (err) {
    console.error('加载失败', err)
  }
}

const submitTrade = async () => {
  error.value = ''
  try {
    await axios.post('/api/trades', tradeRequest.value)
    tradeRequest.value = {
      fromTeamId: tradeRequest.value.fromTeamId,
      toTeamId: tradeRequest.value.toTeamId,
      fee: 0,
      outPlayer1Id: null,
      outPlayer2Id: null,
      inPlayer1Id: null,
      inPlayer2Id: null
    }
    fetchMyTrades()
  } catch (err) {
    console.error('提交失败', err)
    error.value = resolveTradeError(err)
  }
}

const formatPlayers = (trade) => {
  const outNames = [trade.outPlayer1, trade.outPlayer2].filter(Boolean).map((p) => p.name)
  const inNames = [trade.inPlayer1, trade.inPlayer2].filter(Boolean).map((p) => p.name)
  const outText = outNames.length ? outNames.join('、') : '-'
  const inText = inNames.length ? inNames.join('、') : '-'
  return `${outText} -> ${inText}`
}

const formatFee = (fee) => Number(fee || 0).toLocaleString()

const formatTime = (value) => {
  if (!value) return '-'
  return new Date(value).toLocaleString()
}

const availableFromPlayers = computed(() => fromRoster.value)
const availableToPlayers = computed(() => toRoster.value)

watch(
  () => tradeRequest.value.fromTeamId,
  (teamId) => {
    fetchRoster(teamId, fromRoster)
  }
)

watch(
  () => tradeRequest.value.toTeamId,
  (teamId) => {
    fetchRoster(teamId, toRoster)
  }
)

watch([selectedTeamId, tradeStatusFilter], () => {
  if (selectedTeamId.value) {
    tradeRequest.value.fromTeamId = selectedTeamId.value
  }
  fetchMyTrades()
})

onMounted(() => {
  fetchTeams()
  if (selectedTeamId.value && !tradeRequest.value.fromTeamId) {
    tradeRequest.value.fromTeamId = selectedTeamId.value
  }
  fetchRoster(tradeRequest.value.fromTeamId, fromRoster)
  fetchRoster(tradeRequest.value.toTeamId, toRoster)
  fetchMyTrades()
})
</script>

<template>
  <section class="trade">
    <header class="header">
      <div>
        <h1>发起交易</h1>
        <p>创建新的球员交易申请</p>
      </div>
      <div class="selector">
        <label for="myTeamSelect">我的球队</label>
        <select id="myTeamSelect" v-model="selectedTeamId">
          <option :value="null">请选择球队</option>
          <option v-for="team in teams" :key="team.id" :value="team.id">
            {{ team.teamName }}
          </option>
        </select>
      </div>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="card">
      <h2>创建交易申请</h2>
      <form class="form" @submit.prevent="submitTrade">
        <div class="field">
          <label>卖出方（我）</label>
          <select v-model="tradeRequest.fromTeamId" required>
            <option :value="null">请选择球队</option>
            <option v-for="team in teams" :key="team.id" :value="team.id">
              {{ team.teamName }}
            </option>
          </select>
        </div>

        <div class="field">
          <label>买入方</label>
          <select v-model="tradeRequest.toTeamId" required>
            <option :value="null">请选择球队</option>
            <option v-for="team in teams" :key="team.id" :value="team.id">
              {{ team.teamName }}
            </option>
          </select>
        </div>

        <div class="field">
          <label>交易费</label>
          <input v-model.number="tradeRequest.fee" type="number" min="0" />
        </div>

        <div class="field">
          <label>卖出球员 1</label>
          <select v-model="tradeRequest.outPlayer1Id" required>
            <option :value="null">选择球员</option>
            <option
              v-for="entry in availableFromPlayers"
              :key="entry.id"
              :value="entry.player.id"
              :disabled="entry.lockedTradeId || entry.player.status === 'FROZEN'"
            >
              {{ entry.player.name }} {{ entry.lockedTradeId ? '(已锁定)' : '' }}
            </option>
          </select>
        </div>

        <div class="field">
          <label>卖出球员 2（可选）</label>
          <select v-model="tradeRequest.outPlayer2Id">
            <option :value="null">无</option>
            <option
              v-for="entry in availableFromPlayers"
              :key="entry.id"
              :value="entry.player.id"
              :disabled="entry.lockedTradeId || entry.player.status === 'FROZEN'"
            >
              {{ entry.player.name }} {{ entry.lockedTradeId ? '(已锁定)' : '' }}
            </option>
          </select>
        </div>

        <div class="field">
          <label>买入球员 1（可选）</label>
          <select v-model="tradeRequest.inPlayer1Id">
            <option :value="null">无</option>
            <option
              v-for="entry in availableToPlayers"
              :key="entry.id"
              :value="entry.player.id"
              :disabled="entry.lockedTradeId || entry.player.status === 'FROZEN'"
            >
              {{ entry.player.name }} {{ entry.lockedTradeId ? '(已锁定)' : '' }}
            </option>
          </select>
        </div>

        <div class="field">
          <label>买入球员 2（可选）</label>
          <select v-model="tradeRequest.inPlayer2Id">
            <option :value="null">无</option>
            <option
              v-for="entry in availableToPlayers"
              :key="entry.id"
              :value="entry.player.id"
              :disabled="entry.lockedTradeId || entry.player.status === 'FROZEN'"
            >
              {{ entry.player.name }} {{ entry.lockedTradeId ? '(已锁定)' : '' }}
            </option>
          </select>
        </div>

        <button type="submit">提交交易</button>
      </form>
    </section>

    <section class="card">
      <div class="trade-header">
        <div>
          <h2>我的交易记录</h2>
          <p>查看和跟踪你提交的交易申请</p>
        </div>
        <div class="selector">
          <label for="statusSelect">状态</label>
          <select id="statusSelect" v-model="tradeStatusFilter">
            <option value="ALL">全部</option>
            <option value="SUBMITTED">待审</option>
            <option value="APPROVED">通过</option>
            <option value="REJECTED">拒绝</option>
          </select>
        </div>
      </div>

      <div class="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>卖出方</th>
              <th>买入方</th>
              <th>球员</th>
              <th>费用</th>
              <th>状态</th>
              <th>审核时间</th>
              <th>备注</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="trade in myTrades" :key="trade.id">
              <td>{{ trade.fromTeam.teamName }}</td>
              <td>{{ trade.toTeam.teamName }}</td>
              <td>{{ formatPlayers(trade) }}</td>
              <td>{{ formatFee(trade.fee) }}</td>
              <td>{{ formatTradeStatus(trade.status) }}</td>
              <td>{{ formatTime(trade.reviewedAt) }}</td>
              <td>{{ trade.reason || '-' }}</td>
            </tr>
            <tr v-if="!myTrades.length">
              <td colspan="7" class="empty">暂无数据</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </section>
</template>

<style scoped>
.trade {
  display: grid;
  gap: 2rem;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 1.5rem;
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
  gap: 1rem;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
}

.field {
  display: grid;
  gap: 0.4rem;
}

.trade-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 1.2rem;
  flex-wrap: wrap;
  margin-bottom: 1rem;
}

.trade-header p {
  margin: 0;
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
  font-weight: 600;
  background: rgba(17, 24, 39, 0.04);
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
