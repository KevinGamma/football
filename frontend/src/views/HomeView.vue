<script setup>
import { RouterLink } from 'vue-router'
</script>

<template>
  <div class="landing">
    <section class="hero">
      <span class="kicker">足球联赛</span>
      <h1>交易管理系统</h1>
      <p>欢迎使用球员交易和球队管理系统，请选择你的角色</p>
    </section>

    <section class="cards">
      <RouterLink to="/admin" class="entry admin">
        <h2>管理员</h2>
        <p>管理球队、球员、交易和公告</p>
        <span class="cta">进入管理 →</span>
      </RouterLink>
      <RouterLink to="/user" class="entry user">
        <h2>球队经理</h2>
        <p>管理你的球队、发起交易、查看球员挂牌</p>
        <span class="cta">进入球队 →</span>
      </RouterLink>
    </section>
  </div>
</template>

<style scoped>
.landing {
  display: grid;
  gap: 2.5rem;
  padding: 2.5rem;
  min-height: 100vh;
}

.hero {
  max-width: 720px;
}

.kicker {
  text-transform: uppercase;
  letter-spacing: 0.2em;
  font-size: 0.75rem;
  color: var(--muted);
}

.hero h1 {
  font-size: clamp(2rem, 4vw, 3.2rem);
  margin: 0.6rem 0 0.8rem;
}

.hero p {
  font-size: 1.1rem;
  color: var(--muted);
}

.cards {
  display: grid;
  gap: 1.6rem;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
}

.entry {
  display: grid;
  gap: 0.6rem;
  padding: 1.6rem;
  border-radius: 18px;
  text-decoration: none;
  background: var(--card);
  border: 1px solid var(--border);
  box-shadow: var(--shadow);
  color: inherit;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.entry h2 {
  margin: 0;
  font-size: 1.3rem;
}

.entry p {
  margin: 0;
  color: var(--muted);
}

.entry .cta {
  font-weight: 600;
  color: inherit;
}

.entry:hover {
  transform: translateY(-4px);
  box-shadow: 0 24px 50px rgba(34, 24, 12, 0.18);
}

.entry.admin {
  border-left: 6px solid #1f7a6b;
}

.entry.user {
  border-left: 6px solid #c26b2e;
}

@media (max-width: 720px) {
  .landing {
    padding: 2rem 1.5rem 3rem;
  }
}
</style>
