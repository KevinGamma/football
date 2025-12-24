<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'

const trades = ref([])
const adminName = ref('')
const rejectReasons = ref({})
const error = ref('')

const fetchTrades = async () => {
  try {
    const response = await axios.get('/api/trades', { params: { status: 'SUBMITTED' } })
    trades.value = response.data
  } catch (err) {
    console.error('加载失败', err)
    error.value = '加载待审核交易失败'
  }
}

const approveTrade = async (tradeId) => {
  if (!adminName.value) {
    error.value = '请输入管理员名称'
    return
  }
  try {
    await axios.post(`/api/trades/${tradeId}/approve`, null, { params: { adminName: adminName.value } })
    fetchTrades()
  } catch (err) {
    console.error('审核失败', err)
    error.value = '审核交易失败'
  }
}

const rejectTrade = async (tradeId) => {
  if (!adminName.value) {
    error.value = '请输入管理员名称'
    return
  }
  const reason = rejectReasons.value[tradeId] || ''
  if (!reason.trim()) {
    error.value = '请输入拒绝原因'
    return
  }
  try {
    await axios.post(`/api/trades/${tradeId}/reject`, null, {
      params: { adminName: adminName.value, reason }
    })
    rejectReasons.value[tradeId] = ''
    fetchTrades()
  } catch (err) {
    console.error('拒绝失败', err)
    error.value = '拒绝交易失败'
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

onMounted(() => {
  fetchTrades()
})
</script>

<template>
  <section class="trades">
    <header class="header">
      <div>
        <h1>交易管理</h1>
        <p>审核待处理交易</p>
      </div>
      <div class="admin-field">
        <label for="adminName">管理员</label>
        <input id="adminName" v-model="adminName" placeholder="输入管理员名称" />
      </div>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="card">
      <div class="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>卖出方</th>
              <th>买入方</th>
              <th>球员</th>
              <th>交易费</th>
              <th>提交时间</th>
              <th>审核操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="trade in trades" :key="trade.id">
              <td>{{ trade.fromTeam.teamName }}</td>
              <td>{{ trade.toTeam.teamName }}</td>
              <td>{{ formatPlayers(trade) }}</td>
              <td>{{ formatFee(trade.fee) }}</td>
              <td>{{ formatTime(trade.createdAt) }}</td>
              <td class="actions">
                <button type="button" class="ghost" @click="approveTrade(trade.id)">通过</button>
                <div class="reject">
                  <input
                    v-model="rejectReasons[trade.id]"
                    type="text"
                    placeholder="拒绝原因"
                  />
                  <button type="button" class="ghost danger" @click="rejectTrade(trade.id)">拒绝</button>
                </div>
              </td>
            </tr>
            <tr v-if="!trades.length">
              <td colspan="6" class="empty">暂无待审核交易</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </section>
</template>

<style scoped>
.trades {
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

.admin-field {
  display: grid;
  gap: 0.4rem;
}

.admin-field label {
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
  display: grid;
  gap: 0.5rem;
}

.reject {
  display: grid;
  gap: 0.4rem;
}

.ghost {
  background: transparent;
  border: 1px solid var(--border);
  color: var(--text);
  box-shadow: none;
}

.ghost.danger {
  border-color: #f0b4aa;
  color: #a8372d;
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
