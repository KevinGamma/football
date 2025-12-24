<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import axios from 'axios'
import { useTeamSelection } from '../../composables/useTeamSelection'

const { selectedTeamId } = useTeamSelection()
const teams = ref([])
const wallet = ref(null)
const roster = ref([])
const ledgers = ref([])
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

const fetchTeams = async () => {
  try {
    const response = await axios.get('/api/teams')
    teams.value = response.data
  } catch (err) {
    console.error('加载失败', err)
    error.value = '加载数据失败'
  }
}

const fetchClubData = async () => {
  if (!selectedTeamId.value) return
  loading.value = true
  error.value = ''
  try {
    const [walletRes, rosterRes, ledgerRes] = await Promise.all([
      axios.get(`/api/wallets/${selectedTeamId.value}`),
      axios.get(`/api/teams/${selectedTeamId.value}/roster`),
      axios.get('/api/ledgers', { params: { teamId: selectedTeamId.value, limit: 50 } })
    ])
    wallet.value = walletRes.data
    roster.value = rosterRes.data
    ledgers.value = ledgerRes.data
  } catch (err) {
    console.error('获取数据失败', err)
    error.value = '获取数据失败'
  } finally {
    loading.value = false
  }
}

const totalBalance = computed(() => {
  if (!wallet.value) return 0
  return Number(wallet.value.available || 0) + Number(wallet.value.reserved || 0)
})

const lockedPlayers = computed(() => roster.value.filter((entry) => entry.lockedTradeId))

const formatFee = (value) => Number(value || 0).toLocaleString()

const formatTime = (value) => {
  if (!value) return '-'
  return new Date(value).toLocaleString()
}

const ledgerLabels = {
  RESERVE: '冻结',
  RELEASE: '解冻',
  TRANSFER_IN: '收入',
  TRANSFER_OUT: '支出',
  ADMIN_ADJUST: '管理员调整'
}

watch(selectedTeamId, () => {
  fetchClubData()
})

onMounted(() => {
  fetchTeams()
  fetchClubData()
})
</script>

<template>
  <section class="club">
    <header class="header">
      <div>
        <h1>我的球队</h1>
        <p>查看球队财务和球员信息</p>
      </div>
      <div class="selector">
        <label for="teamSelect">球队</label>
        <select id="teamSelect" v-model="selectedTeamId">
          <option :value="null">请选择球队</option>
          <option v-for="team in teams" :key="team.id" :value="team.id">
            {{ team.teamName }}
          </option>
        </select>
      </div>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <div v-if="selectedTeamId" class="grid">
      <section class="card wallet-card">
        <h2>财务状况</h2>
        <div class="wallet-grid">
          <div>
            <span class="label">可用</span>
            <strong>{{ formatFee(wallet?.available) }}</strong>
          </div>
          <div>
            <span class="label">冻结</span>
            <strong>{{ formatFee(wallet?.reserved) }}</strong>
          </div>
          <div>
            <span class="label">总额</span>
            <strong>{{ formatFee(totalBalance) }}</strong>
          </div>
        </div>
      </section>

      <section class="card">
        <h2>阵容</h2>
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
              <tr v-if="!roster.length">
                <td colspan="6" class="empty">暂无数据</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section class="card">
        <h2>锁定球员</h2>
        <ul class="locked-list" v-if="lockedPlayers.length">
          <li v-for="entry in lockedPlayers" :key="entry.id">
            {{ entry.player.name }}（交易 #{{ entry.lockedTradeId }}）
          </li>
        </ul>
        <p v-else class="empty">暂无锁定</p>
      </section>

      <section class="card">
        <h2>财务记录</h2>
        <div class="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>类型</th>
                <th>金额</th>
                <th>可用余额</th>
                <th>冻结余额</th>
                <th>交易</th>
                <th>时间</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="ledger in ledgers" :key="ledger.id">
                <td>{{ ledgerLabels[ledger.type] || ledger.type }}</td>
                <td>{{ formatFee(ledger.amount) }}</td>
                <td>{{ formatFee(ledger.afterAvailable) }}</td>
                <td>{{ formatFee(ledger.afterReserved) }}</td>
                <td>{{ ledger.trade?.id || '-' }}</td>
                <td>{{ formatTime(ledger.createdAt) }}</td>
              </tr>
              <tr v-if="!ledgers.length">
                <td colspan="6" class="empty">暂无数据</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </div>

    <p v-else class="empty">请先选择一个球队</p>
  </section>
</template>

<style scoped>
.club {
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

.grid {
  display: grid;
  gap: 1.5rem;
}

.card {
  background: var(--card);
  border: 1px solid var(--border);
  border-radius: 16px;
  padding: 1.5rem;
  box-shadow: var(--shadow);
}

.wallet-card {
  background: linear-gradient(135deg, #fff5e7 0%, #f3dcc2 100%);
}

.wallet-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 1rem;
}

.wallet-grid strong {
  display: block;
  font-size: 1.4rem;
  margin-top: 0.2rem;
}

.label {
  font-size: 0.85rem;
  color: var(--muted);
  text-transform: uppercase;
  letter-spacing: 0.08em;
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

.locked-list {
  margin: 0;
  padding-left: 1.2rem;
  color: var(--text);
}

.error {
  color: #b42318;
  font-weight: 600;
}

.empty {
  color: var(--muted);
  text-align: center;
  padding: 0.8rem 0;
}
</style>
