<script setup>
import { onMounted, ref } from 'vue'
import axios from 'axios'

const announcements = ref([])
const form = ref({
  content: '',
  createdBy: ''
})
const error = ref('')

const fetchAnnouncements = async () => {
  try {
    const response = await axios.get('/api/announcements', { params: { limit: 20 } })
    announcements.value = response.data
  } catch (err) {
    console.error('加载失败', err)
    error.value = '加载数据失败'
  }
}

const createAnnouncement = async () => {
  if (!form.value.content.trim()) {
    error.value = '公告内容不能为空'
    return
  }
  error.value = ''
  try {
    await axios.post('/api/announcements', form.value)
    form.value = { content: '', createdBy: form.value.createdBy }
    fetchAnnouncements()
  } catch (err) {
    console.error('创建失败', err)
    error.value = '创建公告失败'
  }
}

const formatTime = (value) => {
  if (!value) return '-'
  return new Date(value).toLocaleString()
}

onMounted(() => {
  fetchAnnouncements()
})
</script>

<template>
  <section class="announcements">
    <header class="header">
      <div>
        <h1>管理公告</h1>
        <p>创建和管理系统公告</p>
      </div>
    </header>

    <p v-if="error" class="error">{{ error }}</p>

    <section class="card">
      <h2>创建公告</h2>
      <form class="form" @submit.prevent="createAnnouncement">
        <input v-model="form.createdBy" placeholder="创建者" />
        <textarea v-model="form.content" rows="4" placeholder="公告内容" required></textarea>
        <button type="submit">发布</button>
      </form>
    </section>

    <section class="card">
      <h2>历史公告</h2>
      <div class="list">
        <article v-for="announcement in announcements" :key="announcement.id" class="item">
          <div class="meta">
            <span>{{ announcement.createdBy || '匿名' }}</span>
            <span>{{ formatTime(announcement.createdAt) }}</span>
          </div>
          <p>{{ announcement.content }}</p>
        </article>
        <p v-if="!announcements.length" class="empty">暂无公告</p>
      </div>
    </section>
  </section>
</template>

<style scoped>
.announcements {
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
}

textarea {
  resize: vertical;
}

.list {
  display: grid;
  gap: 1rem;
}

.item {
  padding: 1rem;
  border-radius: 12px;
  border: 1px solid var(--border);
  background: rgba(255, 255, 255, 0.6);
}

.item p {
  margin: 0.4rem 0 0;
}

.meta {
  display: flex;
  justify-content: space-between;
  gap: 1rem;
  font-size: 0.85rem;
  color: var(--muted);
}

.error {
  color: #b42318;
  font-weight: 600;
}

.empty {
  color: var(--muted);
  text-align: center;
}
</style>
