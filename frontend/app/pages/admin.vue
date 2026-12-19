<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import type { ApiEnvelope, GameItem, GameReportRecord, GameSubmissionRecord } from '~/types/game'
import { resolveApiBase, useAuth } from '~/composables/useAuth'
import { useGameStore } from '~/composables/useGameStore'

const { hasApi, isAdmin, authHeaders, openAuthModal } = useAuth()
const { fetchCatalogFromApi } = useGameStore()

const tab = ref<'games' | 'submissions' | 'reports'>('games')
const games = ref<GameItem[]>([])
const submissions = ref<GameSubmissionRecord[]>([])
const reports = ref<GameReportRecord[]>([])
const notice = ref('')
const loading = ref(false)

async function loadAll() {
  const apiBase = resolveApiBase()
  if (!apiBase || !isAdmin.value) return
  loading.value = true
  notice.value = ''
  try {
    const [gRes, sRes, rRes] = await Promise.all([
      fetch(`${apiBase}/api/v1/admin/moyu/games`, { headers: authHeaders() }),
      fetch(`${apiBase}/api/v1/admin/moyu/submissions`, { headers: authHeaders() }),
      fetch(`${apiBase}/api/v1/admin/moyu/reports`, { headers: authHeaders() }),
    ])
    if (gRes.ok) {
      const p = (await gRes.json()) as ApiEnvelope<GameItem[]>
      if (p.code === 0 && Array.isArray(p.data)) games.value = p.data
    }
    if (sRes.ok) {
      const p = (await sRes.json()) as ApiEnvelope<GameSubmissionRecord[]>
      if (p.code === 0 && Array.isArray(p.data)) submissions.value = p.data
    }
    if (rRes.ok) {
      const p = (await rRes.json()) as ApiEnvelope<GameReportRecord[]>
      if (p.code === 0 && Array.isArray(p.data)) reports.value = p.data
    }
  } finally {
    loading.value = false
  }
}

async function setGameStatus(id: number | undefined, status: string) {
  const apiBase = resolveApiBase()
  if (!apiBase || id == null) return
  const res = await fetch(`${apiBase}/api/v1/admin/moyu/games/${id}/status`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...authHeaders() },
    body: JSON.stringify({ status }),
  })
  if (res.ok) {
    notice.value = `已切换游戏状态为 ${status}，前台目录缓存已同步刷新。`
    await loadAll()
    await fetchCatalogFromApi()
  }
}

async function refreshCache() {
  const apiBase = resolveApiBase()
  if (!apiBase) return
  const res = await fetch(`${apiBase}/api/v1/admin/moyu/games/cache/refresh`, {
    method: 'POST',
    headers: authHeaders(),
  })
  if (res.ok) {
    notice.value = '目录与热门榜缓存已刷新。'
    await fetchCatalogFromApi()
  }
}

async function setSubmissionStatus(id: number, status: string) {
  const apiBase = resolveApiBase()
  if (!apiBase) return
  const res = await fetch(`${apiBase}/api/v1/admin/moyu/submissions/${id}/status`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...authHeaders() },
    body: JSON.stringify({ status }),
  })
  if (res.ok) {
    notice.value = `投稿 #${id} 已标记为 ${status}`
    await loadAll()
  }
}

async function setReportStatus(id: number, status: string) {
  const apiBase = resolveApiBase()
  if (!apiBase) return
  const res = await fetch(`${apiBase}/api/v1/admin/moyu/reports/${id}/status`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...authHeaders() },
    body: JSON.stringify({ status }),
  })
  if (res.ok) {
    notice.value = `反馈 #${id} 已标记为 ${status}`
    await loadAll()
  }
}

watch(isAdmin, (ok) => {
  if (ok) void loadAll()
})

onMounted(() => {
  if (isAdmin.value) void loadAll()
})

useSeoMeta({
  title: '运营管理后台',
  robots: 'noindex, nofollow',
})
</script>

<template>
  <ClientOnly>
    <div class="page-section" style="display:flex;flex-direction:column;gap:20px;">
      <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;">
        <div>
          <h1 style="font-size:24px;font-weight:700;margin-bottom:4px;">运营管理后台</h1>
          <p style="font-size:13px;color:var(--text-secondary);">管理游戏上下架、缓存刷新、玩家投稿与报错反馈。</p>
        </div>
        <button v-if="isAdmin" type="button" class="btn" @click="refreshCache">刷新目录缓存</button>
      </div>

      <div v-if="!hasApi" class="panel-card">
        <p>当前为纯静态模式（未配置 <code>NUXT_PUBLIC_API_BASE</code>），请连接后端服务后再访问运营管理台。</p>
      </div>

      <div v-else-if="!isAdmin" class="panel-card" style="display:flex;align-items:center;justify-content:space-between;gap:12px;flex-wrap:wrap;">
        <p>该页面仅限管理员账号（<code>ADMIN</code>）访问。</p>
        <button type="button" class="btn btn-primary" @click="openAuthModal">管理员登录</button>
      </div>

      <template v-else>
        <div style="display:flex;gap:8px;flex-wrap:wrap;">
          <button type="button" class="btn" :class="{ 'btn-primary': tab === 'games' }" @click="tab = 'games'">
            游戏目录 ({{ games.length }})
          </button>
          <button type="button" class="btn" :class="{ 'btn-primary': tab === 'submissions' }" @click="tab = 'submissions'">
            玩家投稿 ({{ submissions.length }})
          </button>
          <button type="button" class="btn" :class="{ 'btn-primary': tab === 'reports' }" @click="tab = 'reports'">
            报错与版权反馈 ({{ reports.length }})
          </button>
        </div>

        <p v-if="notice" class="notice notice-ok">{{ notice }}</p>
        <p v-if="loading" style="font-size:13px;color:var(--text-tertiary);">正在加载数据…</p>

        <div v-if="tab === 'games'" class="panel-card data-table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                <th>游戏</th>
                <th>分类</th>
                <th>状态</th>
                <th>游玩 / 点赞</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="g in games" :key="g.slug">
                <td>{{ g.name }} <span class="mono" style="font-size:11px;color:var(--text-tertiary);">({{ g.slug }})</span></td>
                <td>{{ g.category }}</td>
                <td>{{ g.status }}</td>
                <td class="mono">{{ g.playCount ?? 0 }} / {{ g.likeCount ?? 0 }}</td>
                <td style="display:flex;gap:6px;flex-wrap:wrap;">
                  <button type="button" class="btn" style="height:28px;font-size:12px;" @click="setGameStatus(g.id, 'published')">上架</button>
                  <button type="button" class="btn" style="height:28px;font-size:12px;" @click="setGameStatus(g.id, 'hidden')">下架</button>
                  <button type="button" class="btn" style="height:28px;font-size:12px;" @click="setGameStatus(g.id, 'draft')">草稿</button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="tab === 'submissions'" class="panel-card data-table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                <th>#</th>
                <th>名称</th>
                <th>仓库地址</th>
                <th>协议</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="s in submissions" :key="s.id">
                <td class="mono">{{ s.id }}</td>
                <td>{{ s.name }}</td>
                <td><a :href="s.sourceUrl" target="_blank" rel="noopener noreferrer">{{ s.sourceUrl }}</a></td>
                <td>{{ s.license }}</td>
                <td>{{ s.status }}</td>
                <td style="display:flex;gap:6px;">
                  <button type="button" class="btn" style="height:28px;font-size:12px;" @click="setSubmissionStatus(s.id, 'approved')">通过</button>
                  <button type="button" class="btn" style="height:28px;font-size:12px;" @click="setSubmissionStatus(s.id, 'rejected')">驳回</button>
                </td>
              </tr>
              <tr v-if="!submissions.length"><td colspan="6" style="color:var(--text-tertiary);">暂无投稿记录</td></tr>
            </tbody>
          </table>
        </div>

        <div v-else class="panel-card data-table-wrap">
          <table class="data-table">
            <thead>
              <tr>
                <th>#</th>
                <th>类型</th>
                <th>内容</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="r in reports" :key="r.id">
                <td class="mono">{{ r.id }}</td>
                <td>{{ r.type }}</td>
                <td>{{ r.content }}</td>
                <td>{{ r.status }}</td>
                <td style="display:flex;gap:6px;">
                  <button type="button" class="btn" style="height:28px;font-size:12px;" @click="setReportStatus(r.id, 'resolved')">已解决</button>
                  <button type="button" class="btn" style="height:28px;font-size:12px;" @click="setReportStatus(r.id, 'closed')">关闭</button>
                </td>
              </tr>
              <tr v-if="!reports.length"><td colspan="5" style="color:var(--text-tertiary);">暂无反馈记录</td></tr>
            </tbody>
          </table>
        </div>
      </template>
    </div>
  </ClientOnly>
</template>
