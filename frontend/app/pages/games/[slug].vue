<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { getLicenseBadgeClass } from '~/utils/gameFilter'
import { useGameStore } from '~/composables/useGameStore'
import { useAuth } from '~/composables/useAuth'

const route = useRoute()
const runtimeConfig = useRuntimeConfig()
const {
  publishedGames,
  getGameBySlug,
  isFavorite,
  toggleFavorite,
  isBundleReady,
  recordRecent,
  trackPlay,
  likeGame,
  openGameModal,
} = useGameStore()
const { hasApi } = useAuth()

const slug = computed(() => String(route.params.slug || ''))
const initialGame = getGameBySlug(slug.value)

if (!initialGame) {
  throw createError({
    statusCode: 404,
    statusMessage: '未找到该游戏或该游戏尚未公开上线',
  })
}

const game = computed(() => getGameBySlug(slug.value) || initialGame)
const likeNotice = ref('')
const liking = ref(false)

async function handleLike() {
  if (liking.value) return
  liking.value = true
  likeNotice.value = ''
  try {
    const res = await likeGame(game.value.slug)
    likeNotice.value = res.message
  } finally {
    liking.value = false
  }
}

const bundleReady = computed(() => isBundleReady(game.value.slug))
const licenseClass = computed(() => getLicenseBadgeClass(game.value.licenseStatus))
const relatedGames = computed(() =>
  publishedGames.value
    .filter(g => g.slug !== game.value.slug)
    .sort((a, b) => Number(b.category === game.value.category) - Number(a.category === game.value.category))
    .slice(0, 3),
)

const canonicalUrl = computed(() => {
  const base = (runtimeConfig.public.siteUrl || 'https://moyu-arcade.example.com').replace(/\/+$/, '')
  return `${base}/games/${game.value.slug}`
})

const jsonLd = computed(() =>
  JSON.stringify({
    '@context': 'https://schema.org',
    '@type': 'VideoGame',
    name: game.value.name,
    description: game.value.description,
    applicationCategory: 'Game',
    operatingSystem: 'Web',
    genre: game.value.category,
    url: canonicalUrl.value,
    author: {
      '@type': 'Person',
      name: game.value.author,
    },
    license: game.value.license,
    sameAs: game.value.sourceUrl,
  }),
)

useSeoMeta({
  title: initialGame.name,
  description: initialGame.description,
  ogTitle: `${initialGame.name} | 摸鱼小栈`,
  ogDescription: initialGame.description,
  ogType: 'website',
})

useHead({
  script: [
    {
      type: 'application/ld+json',
      innerHTML: jsonLd.value,
    },
  ],
})

onMounted(() => {
  recordRecent(game.value.slug)
  void trackPlay(game.value.slug)
})
</script>

<template>
  <div class="page-section">
    <NuxtLink to="/" class="breadcrumb">
      <svg class="icon" style="width:14px;height:14px;" viewBox="0 0 24 24" aria-hidden="true">
        <path d="M19 12H5" />
        <path d="m12 19-7-7 7-7" />
      </svg>
      返回游戏大厅
    </NuxtLink>

    <div class="detail-header">
      <div>
        <h1>{{ game.name }}</h1>
        <p>{{ game.description }}</p>
        <div class="detail-badges">
          <span class="lic-pill" :class="licenseClass">{{ game.license }}</span>
          <span class="tag-pill">{{ game.category }}</span>
          <span class="tag-pill">{{ game.playersMode }}</span>
          <span v-if="game.mobileReady" class="tag-pill">适配手机</span>
          <span v-for="tag in game.tags" :key="tag" class="tag-pill">{{ tag }}</span>
        </div>
      </div>

      <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
        <button v-if="hasApi" type="button" class="btn" :disabled="liking" @click="handleLike">
          赞<span v-if="game.likeCount != null" class="mono"> {{ game.likeCount }}</span>
        </button>
        <button type="button" class="btn" @click="toggleFavorite(game.slug)">
          <svg
            class="icon"
            style="width:15px;height:15px;"
            viewBox="0 0 24 24"
            :fill="isFavorite(game.slug) ? 'var(--accent)' : 'none'"
            :stroke="isFavorite(game.slug) ? 'var(--accent)' : 'currentColor'"
            aria-hidden="true"
          >
            <polygon points="12 3 14.9 8.9 21.5 9.8 16.7 14.4 17.8 21 12 17.8 6.2 21 7.3 14.4 2.5 9.8 9.1 8.9 12 3" />
          </svg>
          {{ isFavorite(game.slug) ? '已收藏' : '收藏' }}
        </button>
        <a class="btn" :href="game.sourceUrl" target="_blank" rel="noopener noreferrer">
          查看源码仓库
        </a>
        <span v-if="hasApi && game.playCount != null" style="font-size:12px;color:var(--text-tertiary);">
          游玩 {{ game.playCount }} 次
        </span>
      </div>
      <p v-if="likeNotice" style="font-size:12px;color:var(--accent);margin-top:6px;">{{ likeNotice }}</p>
    </div>

    <GamePlayer :game="game" mode="inline" :bundle-ready="bundleReady" />

    <div class="detail-meta-grid">
      <div class="panel-card">
        <h2>版权与开源信息</h2>
        <div class="info-list">
          <div class="info-row">
            <span>原作者</span>
            <span>{{ game.author }}</span>
          </div>
          <div class="info-row">
            <span>开源协议</span>
            <span><span class="lic-pill" :class="licenseClass">{{ game.license }}</span></span>
          </div>
          <div class="info-row">
            <span>GitHub Stars</span>
            <span class="mono">{{ game.repoStars || '—' }}</span>
          </div>
          <div class="info-row">
            <span>上游仓库</span>
            <a :href="game.sourceUrl" target="_blank" rel="noopener noreferrer">
              {{ game.sourceUrl.replace(/^https?:\/\/github\.com\//, '') }}
            </a>
          </div>
          <div class="info-row">
            <span>建议方向</span>
            <span>{{ game.orientation === 'portrait' ? '竖屏优先' : game.orientation === 'landscape' ? '横屏优先' : '横竖皆宜' }}</span>
          </div>
        </div>
      </div>

      <div class="panel-card">
        <h2>操作与隐私说明</h2>
        <p style="margin-bottom:10px;">
          本游戏运行在独立 <code>iframe</code> 沙箱内，仅保留读写游戏本地存档所需权限。点击上方「重开」可立即重建实例释放音频与键盘监听。
        </p>
        <p>
          如果遇到白屏、卡顿、手机端触控异常或您是原作者希望调整/移除收录，请前往
          <NuxtLink :to="`/about?game=${game.slug}#report`">报错与版权反馈</NuxtLink>
          提交信息。
        </p>
      </div>
    </div>

    <section v-if="relatedGames.length" style="margin-top:32px;">
      <div class="section-head">
        <h2>继续逛逛</h2>
        <NuxtLink to="/" style="font-size:12px;">全部游戏</NuxtLink>
      </div>
      <div class="grid">
        <GameCard
          v-for="(item, idx) in relatedGames"
          :key="item.slug"
          :game="item"
          :index="idx"
          :is-favorite="isFavorite(item.slug)"
          :bundle-ready="isBundleReady(item.slug)"
          @play="openGameModal"
          @toggle-fav="toggleFavorite"
        />
      </div>
    </section>
  </div>
</template>
