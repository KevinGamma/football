<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'

const players = ref([])
const newPlayer = ref({
  name: '',
  age: 18,
  position: 'Forward',
  ability: 50,
  potential: 70,
  description: ''
})
const editPlayer = ref(null)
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

const fetchPlayers = async () => {
  try {
    const response = await axios.get('/api/players')
    players.value = response.data
  } catch (err) {
    console.error('加载失败', err)
    error.value = '加载数据失败'
  }
}

const createPlayer = async () => {
  error.value = ''
  try {
    await axios.post('/api/players', newPlayer.value)
    newPlayer.value = { name: '', age: 18, position: 'Forward', ability: 50, potential: 70, description: '' }
    fetchPlayers()
  } catch (err) {
    console.error('创建失败', err)
    error.value = '创建球员失败'
  }
}

const startEdit = (player) => {
  editPlayer.value = { ...player }
}

const cancelEdit = () => {
  editPlayer.value = null
}

const saveEdit = async () => {
  if (!editPlayer.value) return
  try {
    await axios.put(`/api/players/${editPlayer.value.id}`, editPlayer.value)
    editPlayer.value = null
    fetchPlayers()
  } catch (err) {
    console.error('更新失败', err)
    error.value = '更新球员失败'
  }
}

const uploadImage = async (event) => {
  const file = event.target.files[0]
  if (!file || !editPlayer.value) return

  const formData = new FormData()
  formData.append('file', file)

  try {
    const res = await axios.post(`/api/players/${editPlayer.value.id}/image`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    editPlayer.value.imageUrl = res.data.imageUrl
    fetchPlayers()
  } catch (err) {
    console.error('上传图片失败', err)
    error.value = '上传图片失败'
  }
}

const toggleStatus = async (player) => {
  const nextStatus = player.status === 'FROZEN' ? 'NORMAL' : 'FROZEN'
  try {
    await axios.post(`/api/players/${player.id}/status`, null, { params: { status: nextStatus } })
    fetchPlayers()
  } catch (err) {
    console.error('更新失败', err)
    error.value = '更新状态失败'
  }
}

onMounted(() => {
  fetchPlayers()
})
</script>

<template>
  <section class="players">
    <header class="header">
      <div>
        <h1>球员管理</h1>
        <p>创建和管理球员</p>
      </div>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="card">
      <h2>新建球员</h2>
      <form class="form" @submit.prevent="createPlayer">
        <input v-model="newPlayer.name" placeholder="姓名" required />
        <input v-model.number="newPlayer.age" type="number" min="0" placeholder="年龄" />
        <select v-model="newPlayer.position">
          <option value="Forward">前锋</option>
          <option value="Midfielder">中场</option>
          <option value="Defender">后卫</option>
          <option value="Goalkeeper">门将</option>
        </select>
        <input v-model.number="newPlayer.ability" type="number" min="0" placeholder="能力" />
        <input v-model.number="newPlayer.potential" type="number" min="0" placeholder="潜力" />
        <input v-model="newPlayer.description" type="text" placeholder="描述" />
        <button type="submit">创建</button>
      </form>
    </section>

    <section class="card" v-if="editPlayer">
      <h2>编辑球员 #{{ editPlayer.id }}</h2>
      <form class="form" @submit.prevent="saveEdit">
        <div class="full-width">
          <label style="display: block; margin-bottom: 0.5rem; font-size: 0.9rem; color: var(--muted);">球员照片</label>
          <div style="display: flex; align-items: center; gap: 1rem;">
            <img
              v-if="editPlayer.imageUrl"
              :src="editPlayer.imageUrl"
              alt="Player"
              style="width: 60px; height: 60px; object-fit: cover; border-radius: 50%; border: 1px solid var(--border);"
            />
            <input type="file" @change="uploadImage" accept="image/*" />
          </div>
        </div>
        <input v-model="editPlayer.name" placeholder="姓名" />
        <input v-model.number="editPlayer.age" type="number" min="0" placeholder="年龄" />
        <select v-model="editPlayer.position">
          <option value="Forward">前锋</option>
          <option value="Midfielder">中场</option>
          <option value="Defender">后卫</option>
          <option value="Goalkeeper">门将</option>
        </select>
        <input v-model.number="editPlayer.ability" type="number" min="0" placeholder="能力" />
        <input v-model.number="editPlayer.potential" type="number" min="0" placeholder="潜力" />
        <input v-model="editPlayer.description" type="text" placeholder="描述" />
        <div class="actions">
          <button type="submit">保存</button>
          <button type="button" class="ghost" @click="cancelEdit">取消</button>
        </div>
      </form>
    </section>

    <section class="card">
      <h2>球员列表</h2>
      <div class="table-wrapper">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>照片</th>
              <th>姓名</th>
              <th>年龄</th>
              <th>位置</th>
              <th>能力</th>
              <th>潜力</th>
              <th>描述</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="player in players" :key="player.id">
              <td>{{ player.id }}</td>
              <td>
                <img
                  v-if="player.imageUrl"
                  :src="player.imageUrl"
                  alt="Player"
                  style="width: 32px; height: 32px; object-fit: cover; border-radius: 50%;"
                />
                <span v-else>-</span>
              </td>
              <td>{{ player.name }}</td>
              <td>{{ player.age }}</td>
              <td>{{ formatPosition(player.position) }}</td>
              <td>{{ player.ability }}</td>
              <td>{{ player.potential }}</td>
              <td>{{ player.description || '-' }}</td>
              <td>{{ formatStatus(player.status) }}</td>
              <td class="actions">
                <button type="button" class="ghost" @click="startEdit(player)">编辑</button>
                <button type="button" class="ghost" @click="toggleStatus(player)">
                  {{ player.status === 'FROZEN' ? '解冻' : '冻结' }}
                </button>
              </td>
            </tr>
            <tr v-if="!players.length">
              <td colspan="10" class="empty">暂无数据</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </section>
</template>

<style scoped>
.players {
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

.full-width {
  grid-column: 1 / -1;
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

.error {
  color: #b42318;
  font-weight: 600;
}

.empty {
  text-align: center;
  color: var(--muted);
}
</style>
