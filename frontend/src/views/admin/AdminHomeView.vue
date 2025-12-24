<template>
  <section class="home">
    <div class="title">
      <h1>管理主页</h1>
      <p>欢迎使用交易管理系统</p>
    </div>

    <div class="grid">
      <div class="card">
        <h2>球员管理</h2>
        <p>查看和管理所有球员信息</p>
      </div>
      <div class="card">
        <h2>球队管理</h2>
        <p>管理所有球队</p>
      </div>
      <div class="card">
        <h2>交易管理</h2>
        <p>审核和处理交易申请</p>
      </div>
    </div>
  </section>
</template>

<style scoped>
.home {
  display: grid;
  gap: 2rem;
}

.title h1 {
  margin: 0 0 0.5rem;
  font-size: 2rem;
}

.title p {
  margin: 0;
  color: var(--muted);
}

.grid {
  display: grid;
  gap: 1.4rem;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
}

.card {
  padding: 1.5rem;
  border-radius: 16px;
  background: var(--card);
  border: 1px solid var(--border);
  box-shadow: var(--shadow);
}

.card h2 {
  margin: 0 0 0.5rem;
  font-size: 1.2rem;
}

.card p {
  margin: 0;
  color: var(--muted);
}
</style>
