<script setup lang="ts">
import { computed, ref } from 'vue'
import { filterGames } from '~/utils/gameFilter'
import { useGameStore } from '~/composables/useGameStore'

const {
  publishedGames,
  favorites,
  recent,
  searchQuery,
  isFavorite,
  toggleFavorite,
  clearRecent,
  isBundleReady,
  openGameModal,
} = useGameStore()

const category = ref('全部')
const mobileOnly = ref(false)
const permissiveOnly = ref(false)

const filteredList = computed(() =>
  filterGames(publishedGames.value, {
    category: category.value,
    search: searchQuery.value,
    mobileOnly: mobileOnly.value,
    permissiveOnly: permissiveOnly.value,
  }),
)

const permissiveCount = computed(
  () => publishedGames.value.filter(g => g.licenseStatus === 'permissive').length,
)

const recentGames = computed(() =>
  recent.value
    .map(record => publishedGames.value.find(g => g.slug === record.slug))
    .filter((g): g is NonNullable<typeof g> => Boolean(g)),
)

const favoriteGames = computed(() =>
  favorites.value
    .map(slug => publishedGames.value.find(g => g.slug === slug))
    .filter((g): g is NonNullable<typeof g> => Boolean(g)),
)

function gameDisplayIndex(slug: string): number {
  const idx = publishedGames.value.findIndex(g => g.slug === slug)
  return idx >= 0 ? idx : 0
}

function resetFilters() {
  category.value = '全部'
  searchQuery.value = ''
  mobileOnly.value = false
  permissiveOnly.value = false
}

useSeoMeta({
  title: '摸鱼小栈 · MoyuArcade — 中文开源网页小游戏大厅',
  description: '精选协议透明、免安装、即点即玩的中文开源网页小游戏。支持移动端适配、独立沙箱隔离与自定义老板键。',
  ogTitle: '摸鱼小栈 · MoyuArcade',
  ogDescription: '几款顺手的中文开源小游戏，打开即玩，无广告，协议透明。',
  ogType: 'website',
})

useHead({ titleTemplate: null })
</script>

<template>
  <div>
    <section class="intro">
      <div>
        <h1>几款顺手的中文开源小游戏</h1>
        <p>
          挑了些打开就能玩的经典与近几年热门作品，统一放在独立沙箱里运行。不用装插件，没有广告，也清楚标注了每款游戏的开源协议。
        </p>
      </div>
      <div class="intro-meta">
        <span><b>{{ publishedGames.length }}</b>已收录上线</span>
        <span class="meta-sep" />
        <span><b>{{ permissiveCount }}</b>宽松协议</span>
        <span class="meta-sep" />
        <span><b>{{ favoriteGames.length }}</b>已收藏</span>
      </div>
    </section>

    <FilterBar
      v-model:category="category"
      v-model:mobile-only="mobileOnly"
      v-model:permissive-only="permissiveOnly"
    />

    <section v-if="recentGames.length" class="shelf">
      <div class="shelf-head">
        <h2>
          <svg class="icon" style="width:13px;height:13px;" viewBox="0 0 24 24" aria-hidden="true">
            <circle cx="12" cy="12" r="9" />
            <path d="M12 7v5l3 2" />
          </svg>
          最近游玩
        </h2>
        <button type="button" @click="clearRecent">清空</button>
      </div>
      <div class="shelf-row">
        <button
          v-for="game in recentGames"
          :key="game.slug"
          type="button"
          class="shelf-item"
          @click="openGameModal(game.slug)"
        >
          <span class="idx mono">{{ String(gameDisplayIndex(game.slug) + 1).padStart(2, '0') }}</span>
          {{ game.name }}
        </button>
      </div>
    </section>

    <section v-if="favoriteGames.length" class="shelf">
      <div class="shelf-head">
        <h2>
          <svg class="icon" style="width:13px;height:13px;" viewBox="0 0 24 24" aria-hidden="true">
            <polygon points="12 3 14.9 8.9 21.5 9.8 16.7 14.4 17.8 21 12 17.8 6.2 21 7.3 14.4 2.5 9.8 9.1 8.9 12 3" />
          </svg>
          已收藏
        </h2>
      </div>
      <div class="shelf-row">
        <button
          v-for="game in favoriteGames"
          :key="game.slug"
          type="button"
          class="shelf-item"
          @click="openGameModal(game.slug)"
        >
          <span class="idx mono">{{ String(gameDisplayIndex(game.slug) + 1).padStart(2, '0') }}</span>
          {{ game.name }}
        </button>
      </div>
    </section>

    <section>
      <div class="section-head">
        <h2>{{ category === '全部' ? '全部已上线游戏' : category }}</h2>
        <span>{{ filteredList.length }} 款</span>
      </div>

      <div class="grid">
        <template v-if="filteredList.length">
          <GameCard
            v-for="game in filteredList"
            :key="game.slug"
            :game="game"
            :index="gameDisplayIndex(game.slug)"
            :is-favorite="isFavorite(game.slug)"
            :bundle-ready="isBundleReady(game.slug)"
            @play="openGameModal"
            @toggle-fav="toggleFavorite"
          />
        </template>
        <div v-else class="empty">
          <p style="margin-bottom:12px;">没有找到符合条件的游戏，可以清空搜索词或切换分类再看看。</p>
          <button type="button" class="btn" @click="resetFilters">重置筛选条件</button>
        </div>
      </div>
    </section>
  </div>
</template>
