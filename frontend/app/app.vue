<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useTheme } from '~/composables/useTheme'
import { useGameStore } from '~/composables/useGameStore'
import { useBossKey } from '~/composables/useBossKey'
import { useAuth } from '~/composables/useAuth'

const headerRef = ref<{ focusSearch: () => void } | null>(null)
const route = useRoute()
const router = useRouter()

const { initTheme } = useTheme()
const {
  publishedGames,
  activeModalGame,
  fetchCatalogFromApi,
  hydrateLocalState,
  isBundleReady,
  openGameModal,
  closeGameModal,
  searchQuery,
} = useGameStore()
const { hydrateAuth } = useAuth()
const {
  isOpen: bossOpen,
  settingsOpen,
  hotkeyLabel,
  initBossKey,
  handleKeydown: handleBossKeydown,
} = useBossKey()

function handleRandom() {
  const readyPool = publishedGames.value.filter(g => isBundleReady(g.slug))
  const pool = readyPool.length ? readyPool : publishedGames.value
  if (!pool.length) return
  const pick = pool[Math.floor(Math.random() * pool.length)]
  if (pick) openGameModal(pick.slug)
}

function handleResetHome() {
  searchQuery.value = ''
  if (route.path !== '/') {
    void router.push('/')
  }
}

function onGlobalKeydown(e: KeyboardEvent) {
  if (handleBossKeydown(e)) return
  const activeTag = document.activeElement?.tagName
  const inInput = Boolean(activeTag && ['INPUT', 'TEXTAREA', 'SELECT'].includes(activeTag))
  if (inInput) return
  if (e.key === '/') {
    e.preventDefault()
    headerRef.value?.focusSearch()
  } else if (
    e.key.toLowerCase() === 'r' &&
    !e.metaKey &&
    !e.ctrlKey &&
    !e.altKey &&
    !activeModalGame.value &&
    !bossOpen.value &&
    !settingsOpen.value
  ) {
    handleRandom()
  }
}

onMounted(() => {
  initTheme()
  hydrateLocalState()
  initBossKey()
  void fetchCatalogFromApi()
  void hydrateAuth()
  document.addEventListener('keydown', onGlobalKeydown)
})

onBeforeUnmount(() => {
  document.removeEventListener('keydown', onGlobalKeydown)
})
</script>

<template>
  <div>
    <HeaderBar ref="headerRef" @random="handleRandom" @reset-home="handleResetHome" />

    <main class="container">
      <NuxtPage />

      <footer class="footer">
        <div class="footer-links">
          <span>摸鱼小栈 · MoyuArcade</span>
          <NuxtLink to="/submit">投稿游戏</NuxtLink>
          <NuxtLink to="/about">协议与致谢</NuxtLink>
          <NuxtLink to="/about#report">报错 / 版权下架</NuxtLink>
        </div>
        <div class="kbd-hint">
          <span><kbd>/</kbd>搜索</span>
          <span><kbd>R</kbd>随机</span>
          <span><kbd>{{ hotkeyLabel }}</kbd>老板键</span>
        </div>
      </footer>
    </main>

    <GamePlayer
      :game="activeModalGame"
      mode="modal"
      :bundle-ready="activeModalGame ? isBundleReady(activeModalGame.slug) : false"
      @close="closeGameModal"
    />

    <BossOverlay />
    <BossSettingsModal />
    <AuthModal />
  </div>
</template>
