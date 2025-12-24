<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import axios from 'axios'
import { useAuth } from '../../composables/useAuth'

const listings = ref([])
const pendingTrades = ref([])
const latestTrades = ref([])
const wallets = ref([])
const announcements = ref([])
const loading = ref(false)
const error = ref('')
const lastUpdated = ref('')

let eventSource = null
const { auth } = useAuth()

const tradeStatusLabels = {
  SUBMITTED: '待审',
  APPROVED: '通过',
  REJECTED: '拒绝'
}

const formatTradeStatus = (value) => tradeStatusLabels[value] || value || '-'

const fetchBoard = async () => {
  loading.value = true
  error.value = ''
  try {
    const [listingRes, pendingRes, latestRes, walletRes, announcementRes] = await Promise.all([
      axios.get('/api/listings'),
      axios.get('/api/trades', { params: { status: 'SUBMITTED' } }),
      axios.get('/api/trades/latest'),
      axios.get('/api/wallets'),
      axios.get('/api/announcements', { params: { limit: 6 } })
    ])
    listings.value = listingRes.data
    pendingTrades.value = pendingRes.data
    latestTrades.value = latestRes.data
    wallets.value = walletRes.data
    announcements.value = announcementRes.data
    lastUpdated.value = new Date().toLocaleTimeString()
  } catch (err) {
    console.error('获取数据失败:', err)
    error.value = '获取数据失败,请稍后重试'
  } finally {
    loading.value = false
  }
}

const formatPlayers = (trade) => {
  const outNames = [trade.outPlayer1, trade.outPlayer2].filter(Boolean).map((p) => p.name)
  const inNames = [trade.inPlayer1, trade.inPlayer2].filter(Boolean).map((p) => p.name)
  const outText = outNames.length ? outNames.join('、') : '无'
  const inText = inNames.length ? inNames.join('、') : '无'
  return `${outText} -> ${inText}`
}

const formatFee = (fee) => {
  if (fee == null) return '-'
  return Number(fee).toLocaleString()
}

const formatTime = (value) => {
  if (!value) return '-'
  return new Date(value).toLocaleString()
}

const toNumber = (value) => Number(value || 0)

const rankedWallets = computed(() => {
  return [...wallets.value]
    .map((wallet) => {
      const available = toNumber(wallet.available)
      const reserved = toNumber(wallet.reserved)
      return {
        ...wallet,
        total: available + reserved
      }
    })
    .sort((a, b) => b.total - a.total)
})

const tickerTrades = computed(() => {
  if (!latestTrades.value.length) return []
  return [...latestTrades.value, ...latestTrades.value]
})

const bindLiveUpdates = () => {
  const token = auth.value?.token
  const url = token ? `/api/events/stream?token=${encodeURIComponent(token)}` : '/api/events/stream'
  eventSource = new EventSource(url)
  const refresh = () => fetchBoard()
  eventSource.addEventListener('trade_submitted', refresh)
  eventSource.addEventListener('trade_approved', refresh)
  eventSource.addEventListener('trade_rejected', refresh)
  eventSource.addEventListener('listing_created', refresh)
  eventSource.addEventListener('listing_updated', refresh)
  eventSource.addEventListener('listing_removed', refresh)
  eventSource.addEventListener('wallet_updated', refresh)
  eventSource.addEventListener('announcement_created', refresh)
  eventSource.onerror = () => {
    eventSource.close()
  }
}

onMounted(() => {
  fetchBoard()
  bindLiveUpdates()
})

onUnmounted(() => {
  if (eventSource) {
    eventSource.close()
  }
})
</script>

<template>
  <section class="board">
    <header class="board-header">
      <div>
        <span class="kicker">实时更新</span>
        <h1>交易看板</h1>
        <p>查看最新的球员挂牌、交易和财务信息</p>
      </div>
      <div class="actions">
        <button type="button" class="ghost" @click="fetchBoard" :disabled="loading">
          {{ loading ? '加载中...' : '立即刷新' }}
        </button>
        <span class="updated">最后更新:{{ lastUpdated || '-' }}</span>
      </div>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <div class="grid">
      <section class="card announcement-card">
        <div class="card-title">
          <h2>系统公告</h2>
          <span class="badge">{{ announcements.length }} 条</span>
        </div>
        <div class="announcement-list">
          <article v-for="announcement in announcements" :key="announcement.id" class="announcement">
            <div class="announcement-meta">
              <span class="announcement-author">{{ announcement.createdBy || '匿名' }}</span>
              <span class="announcement-time">{{ formatTime(announcement.createdAt) }}</span>
            </div>
            <p class="announcement-content">{{ announcement.content }}</p>
          </article>
          <p v-if="!announcements.length" class="empty">暂无公告</p>
        </div>
      </section>

      <section class="card">
        <div class="card-title">
          <h2>当前球员挂牌</h2>
          <span class="badge">{{ listings.length }} 个</span>
        </div>
        <div class="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>球员</th>
                <th>球队</th>
                <th>推荐价格</th>
                <th>备注</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="listing in listings" :key="listing.id">
                <td>{{ listing.player.name }}</td>
                <td>{{ listing.team.teamName }}</td>
                <td>{{ formatFee(listing.recommendedFee) }}</td>
                <td>{{ listing.remark || '-' }}</td>
              </tr>
              <tr v-if="!listings.length">
                <td colspan="4" class="empty">暂无数据</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section class="card">
        <div class="card-title">
          <h2>待审核交易</h2>
          <span class="badge">{{ pendingTrades.length }} 个</span>
        </div>
        <div class="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>卖出方</th>
                <th>买入方</th>
                <th>交易球员</th>
                <th>交易费用</th>
                <th>状态</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="trade in pendingTrades" :key="trade.id">
                <td>{{ trade.fromTeam.teamName }}</td>
                <td>{{ trade.toTeam.teamName }}</td>
                <td>{{ formatPlayers(trade) }}</td>
                <td>{{ formatFee(trade.fee) }}</td>
                <td>{{ formatTradeStatus(trade.status) }}</td>
              </tr>
              <tr v-if="!pendingTrades.length">
                <td colspan="5" class="empty">暂无待审核交易</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section class="card">
        <div class="card-title">
          <h2>财务排行榜</h2>
          <span class="badge">{{ rankedWallets.length }} 个</span>
        </div>
        <div class="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>球队</th>
                <th>可用</th>
                <th>冻结</th>
                <th>总额</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="wallet in rankedWallets" :key="wallet.teamId">
                <td>{{ wallet.team?.teamName || '未知' }}</td>
                <td>{{ formatFee(wallet.available) }}</td>
                <td>{{ formatFee(wallet.reserved) }}</td>
                <td>{{ formatFee(wallet.total) }}</td>
              </tr>
              <tr v-if="!rankedWallets.length">
                <td colspan="4" class="empty">暂无数据</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <section class="card ticker-card">
        <div class="card-title">
          <h2>交易跑马灯</h2>
          <span class="badge">{{ latestTrades.length }} 条</span>
        </div>
        <div class="ticker">
          <div v-if="!latestTrades.length" class="empty">暂无交易</div>
          <div v-else class="ticker-track">
            <div class="ticker-item" v-for="(trade, index) in tickerTrades" :key="`${trade.id}-${index}`">
              <span class="teams">{{ trade.fromTeam.teamName }} ⇄ {{ trade.toTeam.teamName }}</span>
              <span class="players">{{ formatPlayers(trade) }}</span>
              <span class="fee">费用{{ formatFee(trade.fee) }}</span>
              <span class="time">{{ formatTime(trade.reviewedAt) }}</span>
            </div>
          </div>
        </div>
      </section>
    </div>
  </section>
</template>

<style scoped>
.board {
  display: grid;
  gap: 2rem;
}

.board-header {
  display: flex;
  justify-content: space-between;
  gap: 2rem;
  flex-wrap: wrap;
}

.kicker {
  text-transform: uppercase;
  letter-spacing: 0.25em;
  font-size: 0.7rem;
  color: var(--muted);
}

.board-header h1 {
  margin: 0.4rem 0 0.8rem;
  font-size: clamp(2rem, 4vw, 3rem);
}

.board-header p {
  margin: 0;
  color: var(--muted);
}

.actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.6rem;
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

.updated {
  font-size: 0.85rem;
  color: var(--muted);
}

.error {
  color: #b42318;
  font-weight: 600;
}

.grid {
  display: grid;
  gap: 1.6rem;
}

.card {
  background: var(--card);
  border: 1px solid var(--border);
  border-radius: 18px;
  padding: 1.4rem 1.6rem;
  box-shadow: var(--shadow);
}

.announcement-card {
  background: linear-gradient(135deg, #fffaf2 0%, #f3e4cf 100%);
}

.announcement-list {
  display: grid;
  gap: 1rem;
}

.announcement {
  padding: 0.9rem 1rem;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.7);
  border: 1px solid rgba(227, 216, 200, 0.7);
}

.announcement-meta {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  font-size: 0.85rem;
  color: var(--muted);
  margin-bottom: 0.4rem;
}

.announcement-author {
  font-weight: 600;
  color: #8c4a1d;
}

.announcement-content {
  margin: 0;
  color: #2a221a;
  line-height: 1.6;
}

.card-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.card-title h2 {
  margin: 0;
  font-size: 1.25rem;
}

.badge {
  background: rgba(31, 27, 22, 0.08);
  color: var(--text);
  padding: 0.2rem 0.7rem;
  border-radius: 999px;
  font-size: 0.8rem;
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
  border-bottom: 1px solid var(--border);
  text-align: left;
}

th {
  font-weight: 600;
  background: rgba(17, 24, 39, 0.04);
}

.empty {
  text-align: center;
  color: var(--muted);
  padding: 1rem 0;
}

.ticker-card {
  background: linear-gradient(120deg, #fffaf2 0%, #f6ead6 100%);
}

.ticker {
  position: relative;
  overflow: hidden;
  height: 180px;
}

.ticker-track {
  display: flex;
  flex-direction: column;
  gap: 0.8rem;
  animation: scroll 18s linear infinite;
}

.ticker-item {
  display: grid;
  grid-template-columns: 1.2fr 1.8fr 0.6fr 1fr;
  gap: 0.8rem;
  font-size: 0.95rem;
}

.teams {
  font-weight: 600;
}

.players {
  color: var(--muted);
}

.fee {
  font-weight: 600;
}

.time {
  color: var(--muted);
  text-align: right;
}

@keyframes scroll {
  from {
    transform: translateY(0);
  }
  to {
    transform: translateY(-50%);
  }
}

@media (max-width: 960px) {
  .ticker-item {
    grid-template-columns: 1fr;
    gap: 0.2rem;
  }

  .time {
    text-align: left;
  }
}

@media (max-width: 720px) {
  .actions {
    align-items: flex-start;
  }
}
</style>
