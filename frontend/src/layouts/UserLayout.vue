<script setup>
import { RouterLink, RouterView } from 'vue-router'
</script>

<template>
  <div class="layout user-layout">
    <header class="topbar">
      <div class="brand">
        <span class="brand-title">足球联赛</span>
        <span class="brand-tag">球队经理视图</span>
      </div>
      <nav class="nav">
        <RouterLink to="/user">交易看板</RouterLink>
        <RouterLink to="/user/club">我的球队</RouterLink>
        <RouterLink to="/user/players">球员列表</RouterLink>
        <RouterLink to="/user/teams">球队列表</RouterLink>
        <RouterLink to="/user/listings">当前挂牌</RouterLink>
        <RouterLink to="/user/my-listings">我的挂牌</RouterLink>
        <RouterLink to="/user/trade">发起交易</RouterLink>
        <RouterLink to="/">管理视图</RouterLink>
      </nav>
    </header>

    <main class="content">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.user-layout {
  --accent: #c26b2e;
  --accent-strong: #8c4a1d;
}

.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 2rem;
  padding: 1.25rem 2.5rem;
  background: var(--card);
  border-bottom: 1px solid var(--border);
  box-shadow: var(--shadow);
}

.brand {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.brand-title {
  font-size: 1.35rem;
  font-weight: 600;
  letter-spacing: 0.02em;
}

.brand-tag {
  font-size: 0.9rem;
  color: var(--muted);
}

.nav {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.nav a {
  color: var(--text);
  text-decoration: none;
  padding-bottom: 0.2rem;
  border-bottom: 2px solid transparent;
  font-weight: 600;
}

.nav a.router-link-active {
  color: var(--accent-strong);
  border-color: var(--accent-strong);
}

.content {
  padding: 2rem 2.5rem 3rem;
}

@media (max-width: 720px) {
  .topbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .content {
    padding: 1.5rem;
  }
}
</style>
