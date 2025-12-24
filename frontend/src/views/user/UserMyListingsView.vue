<script setup>
import { onMounted, ref, watch } from 'vue'
import axios from 'axios'
import { useTeamSelection } from '../../composables/useTeamSelection'

const { selectedTeamId } = useTeamSelection()
const teams = ref([])
const roster = ref([])
const myListings = ref([])
const form = ref({
  playerId: null,
  recommendedFee: 0,
  remark: ''
})
const loading = ref(false)
const error = ref('')

const positionLabels = {
  Forward: '前锋',
  Midfielder: '中场',
  Defender: '后卫',
  Goalkeeper: '门将'
}

const formatPosition = (value) => positionLabels[value] || value || '-'

const fetchTeams = async () => {
  try {
    const response = await axios.get('/api/teams')
    teams.value = response.data
  } catch (err) {
    console.error('加载失败', err)
  }
}

const loadRoster = async () => {
  if (!selectedTeamId.value) {
    roster.value = []
    return
  }
  try {
    const response = await axios.get(`/api/teams/${selectedTeamId.value}/roster`)
    roster.value = response.data
  } catch (err) {
    console.error('加载失败', err)
  }
}

const loadListings = async () => {
  if (!selectedTeamId.value) {
    myListings.value = []
    return
  }
  try {
    const response = await axios.get(`/api/listings/team/${selectedTeamId.value}`, {
      params: { status: 'ACTIVE' }
    })
    myListings.value = response.data.map((listing) => ({
      ...listing,
      editFee: listing.recommendedFee ?? 0,
      editRemark: listing.remark ?? ''
    }))
  } catch (err) {
    console.error('加载失败', err)
  }
}

const refreshData = async () => {
  loading.value = true
  error.value = ''
  try {
    await Promise.all([loadRoster(), loadListings()])
  } catch (err) {
    error.value = '刷新数据失败'
  } finally {
    loading.value = false
  }
}

const submitListing = async () => {
  if (!selectedTeamId.value) return
  try {
    await axios.post('/api/listings', {
      playerId: form.value.playerId,
      teamId: selectedTeamId.value,
      recommendedFee: form.value.recommendedFee,
      remark: form.value.remark
    })
    form.value = { playerId: null, recommendedFee: 0, remark: '' }
    refreshData()
  } catch (err) {
    console.error('发布失败', err)
    error.value = '发布挂牌失败'
  }
}

const updateListing = async (listing) => {
  try {
    await axios.put(`/api/listings/${listing.id}`, {
      recommendedFee: listing.editFee,
      remark: listing.editRemark
    })
    refreshData()
  } catch (err) {
    console.error('更新失败', err)
    error.value = '更新挂牌失败'
  }
}

const removeListing = async (listingId) => {
  try {
    await axios.post(`/api/listings/${listingId}/remove`)
    refreshData()
  } catch (err) {
    console.error('撤销失败', err)
    error.value = '撤销挂牌失败'
  }
}

watch(selectedTeamId, () => {
  form.value.playerId = null
  refreshData()
})

onMounted(() => {
  fetchTeams()
  refreshData()
})
</script>

<template>
  <section class="listings">
    <header class="header">
      <div>
        <h1>我的挂牌</h1>
        <p>发布和管理你的球员挂牌</p>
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

    <section v-if="selectedTeamId" class="card">
      <h2>发布挂牌</h2>
      <form class="form" @submit.prevent="submitListing">
        <select v-model="form.playerId" required>
          <option :value="null">选择球员</option>
          <option
            v-for="entry in roster"
            :key="entry.id"
            :value="entry.player.id"
            :disabled="entry.lockedTradeId || entry.player.status === 'FROZEN'"
          >
            {{ entry.player.name }} · {{ formatPosition(entry.player.position) }}
            {{ entry.lockedTradeId ? '(已锁定)' : '' }}
            {{ entry.player.status === 'FROZEN' ? '(已冻结)' : '' }}
          </option>
        </select>
        <input v-model.number="form.recommendedFee" type="number" min="0" placeholder="推荐价格" />
        <input v-model="form.remark" type="text" placeholder="备注说明" maxlength="200" />
        <button type="submit">发布</button>
      </form>
    </section>

    <section v-if="selectedTeamId" class="card">
      <h2>我的挂牌</h2>
      <div class="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>球员</th>
              <th>价格</th>
              <th>备注</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="listing in myListings" :key="listing.id">
              <td>{{ listing.player.name }}</td>
              <td>
                <input v-model.number="listing.editFee" type="number" min="0" />
              </td>
              <td>
                <input v-model="listing.editRemark" type="text" maxlength="200" />
              </td>
              <td class="actions">
                <button type="button" class="ghost" @click="updateListing(listing)">更新</button>
                <button type="button" class="ghost danger" @click="removeListing(listing.id)">撤销</button>
              </td>
            </tr>
            <tr v-if="!myListings.length">
              <td colspan="4" class="empty">暂无数据</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <p v-else class="empty">请先选择一个球队</p>
  </section>
</template>

<style scoped>
.listings {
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
  font-weight: 600;
  background: rgba(17, 24, 39, 0.04);
}

.actions {
  display: flex;
  gap: 0.5rem;
}

.ghost {
  background: transparent;
  color: var(--text);
  border: 1px solid var(--border);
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
  color: var(--muted);
  text-align: center;
  padding: 0.8rem 0;
}
</style>
