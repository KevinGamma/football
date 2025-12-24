<script setup>
import { onMounted, ref, watch } from 'vue'
import axios from 'axios'

const listings = ref([])
const players = ref([])
const teams = ref([])
const statusFilter = ref('ALL')
const error = ref('')
const newListing = ref({
  playerId: null,
  teamId: null,
  recommendedFee: 0,
  remark: ''
})

const listingStatusLabels = {
  ACTIVE: '活跃',
  SOLD: '已售出',
  REMOVED: '已撤销'
}

const positionLabels = {
  Forward: '前锋',
  Midfielder: '中场',
  Defender: '后卫',
  Goalkeeper: '门将'
}

const formatListingStatus = (value) => listingStatusLabels[value] || value || '-'
const formatPosition = (value) => positionLabels[value] || value || '-'

const fetchData = async () => {
  try {
    const [listingsRes, playersRes, teamsRes] = await Promise.all([
      axios.get('/api/listings/all', {
        params: statusFilter.value === 'ALL' ? {} : { status: statusFilter.value }
      }),
      axios.get('/api/players'),
      axios.get('/api/teams')
    ])
    listings.value = listingsRes.data.map((listing) => ({
      ...listing,
      editFee: listing.recommendedFee ?? 0,
      editRemark: listing.remark ?? ''
    }))
    players.value = playersRes.data
    teams.value = teamsRes.data
  } catch (err) {
    console.error('加载失败', err)
    error.value = '加载数据失败'
  }
}

const createListing = async () => {
  error.value = ''
  try {
    await axios.post('/api/listings', {
      playerId: newListing.value.playerId,
      teamId: newListing.value.teamId,
      recommendedFee: newListing.value.recommendedFee,
      remark: newListing.value.remark
    })
    newListing.value = { playerId: null, teamId: null, recommendedFee: 0, remark: '' }
    fetchData()
  } catch (err) {
    console.error('创建失败', err)
    error.value = '创建挂牌失败'
  }
}

const updateListing = async (listing) => {
  error.value = ''
  try {
    await axios.put(`/api/listings/${listing.id}`, {
      recommendedFee: listing.editFee,
      remark: listing.editRemark
    })
    fetchData()
  } catch (err) {
    console.error('更新失败', err)
    error.value = '更新挂牌失败'
  }
}

const removeListing = async (id) => {
  error.value = ''
  try {
    await axios.post(`/api/listings/${id}/remove`)
    fetchData()
  } catch (err) {
    console.error('撤销失败', err)
    error.value = '撤销挂牌失败'
  }
}

watch(statusFilter, () => {
  fetchData()
})

onMounted(() => {
  fetchData()
})
</script>

<template>
  <section class="listings">
    <header class="header">
      <div>
        <h1>挂牌管理</h1>
        <p>管理所有球员挂牌信息</p>
      </div>
      <div class="selector">
        <label for="statusSelect">状态</label>
        <select id="statusSelect" v-model="statusFilter">
          <option value="ALL">全部</option>
          <option value="ACTIVE">活跃</option>
          <option value="SOLD">已售出</option>
          <option value="REMOVED">已撤销</option>
        </select>
      </div>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="card">
      <h2>新建挂牌</h2>
      <form class="form" @submit.prevent="createListing">
        <select v-model="newListing.playerId" required>
          <option :value="null">选择球员</option>
          <option v-for="player in players" :key="player.id" :value="player.id">
            {{ player.name }} ({{ formatPosition(player.position) }})
          </option>
        </select>
        <select v-model="newListing.teamId" required>
          <option :value="null">选择球队</option>
          <option v-for="team in teams" :key="team.id" :value="team.id">
            {{ team.teamName }}
          </option>
        </select>
        <input v-model.number="newListing.recommendedFee" type="number" min="0" placeholder="推荐价格" />
        <input v-model="newListing.remark" type="text" placeholder="备注" />
        <button type="submit">创建</button>
      </form>
    </section>

    <section class="card">
      <h2>挂牌列表</h2>
      <div class="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>球员</th>
              <th>球队</th>
              <th>状态</th>
              <th>价格</th>
              <th>备注</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="listing in listings" :key="listing.id">
              <td>{{ listing.id }}</td>
              <td>{{ listing.player.name }}</td>
              <td>{{ listing.team.teamName }}</td>
              <td>{{ formatListingStatus(listing.status) }}</td>
              <td>
                <input v-model.number="listing.editFee" type="number" min="0" />
              </td>
              <td>
                <input v-model="listing.editRemark" type="text" />
              </td>
              <td class="actions">
                <button type="button" class="ghost" @click="updateListing(listing)">更新</button>
                <button type="button" class="ghost danger" @click="removeListing(listing.id)">撤销</button>
              </td>
            </tr>
            <tr v-if="!listings.length">
              <td colspan="7" class="empty">暂无数据</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </section>
</template>

<style scoped>
.listings {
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
