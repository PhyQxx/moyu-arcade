<script setup lang="ts">
import { ref } from 'vue'
import { useTheme } from '~/composables/useTheme'
import { useBossKey } from '~/composables/useBossKey'
import { useGameStore } from '~/composables/useGameStore'
import { useAuth } from '~/composables/useAuth'

const emit = defineEmits<{
  random: []
  resetHome: []
}>()

const route = useRoute()
const router = useRouter()
const { theme, toggleTheme } = useTheme()
const { hotkeyLabel, setBossMode, openSettings } = useBossKey()
const { searchQuery } = useGameStore()
const { hasApi, isLoggedIn, isAdmin, user, openAuthModal, logout } = useAuth()

const searchInputRef = ref<HTMLInputElement | null>(null)

function focusSearch() {
  searchInputRef.value?.focus()
}

function handleBrandClick() {
  searchQuery.value = ''
  emit('resetHome')
}

function handleSearchEnter() {
  if (route.path !== '/') {
    void router.push('/')
  }
}

defineExpose({ focusSearch })
</script>

<template>
  <header class="header">
    <div class="container header-inner">
      <NuxtLink to="/" class="brand" title="回到全部游戏" @click="handleBrandClick">
        <img class="brand-seal" src="/icon.svg" alt="" aria-hidden="true" width="28" height="28" />
        <div>
          <span class="brand-name">摸鱼小栈</span>
          <span class="brand-sub">MoyuArcade</span>
        </div>
      </NuxtLink>

      <div class="search-wrap">
        <span class="search-icon" aria-hidden="true">
          <svg class="icon" viewBox="0 0 24 24">
            <circle cx="11" cy="11" r="7" />
            <path d="m20 20-3.5-3.5" />
          </svg>
        </span>
        <input
          ref="searchInputRef"
          v-model="searchQuery"
          class="search-input"
          type="search"
          placeholder="搜索游戏、分类或作者"
          autocomplete="off"
          aria-label="搜索游戏"
          @keydown.enter="handleSearchEnter"
        />
        <span class="search-kbd mono">/</span>
      </div>

      <nav class="nav-links" aria-label="站点导航">
        <NuxtLink to="/submit" class="nav-link">投稿</NuxtLink>
        <NuxtLink to="/about" class="nav-link">关于</NuxtLink>
        <NuxtLink v-if="isAdmin" to="/admin" class="nav-link">管理</NuxtLink>
      </nav>

      <div class="header-actions">
        <ClientOnly>
          <template v-if="hasApi">
            <button
              v-if="!isLoggedIn"
              type="button"
              class="btn"
              title="登录以同步收藏与老板键文本配置"
              @click="openAuthModal"
            >
              登录
            </button>
            <button
              v-else
              type="button"
              class="btn"
              :title="`当前账号：${user?.username}，点击退出登录`"
              @click="logout"
            >
              <span class="btn-label-hide">{{ user?.nickname || user?.username }}</span>
              <span>退出</span>
            </button>
          </template>
        </ClientOnly>
        <button type="button" class="btn btn-primary" title="随机启动一款游戏 (R)" @click="emit('random')">
          <svg class="icon" viewBox="0 0 24 24" aria-hidden="true">
            <rect x="3" y="3" width="18" height="18" rx="3" />
            <circle cx="8.5" cy="8.5" r="1.2" fill="currentColor" stroke="none" />
            <circle cx="15.5" cy="15.5" r="1.2" fill="currentColor" stroke="none" />
            <circle cx="12" cy="12" r="1.2" fill="currentColor" stroke="none" />
          </svg>
          <span class="btn-label-hide">随机一局</span>
        </button>

        <button
          type="button"
          class="btn btn-icon"
          :title="theme === 'dark' ? '切换亮色主题' : '切换暗色主题'"
          :aria-label="theme === 'dark' ? '切换亮色主题' : '切换暗色主题'"
          @click="toggleTheme"
        >
          <svg v-if="theme === 'dark'" class="icon" viewBox="0 0 24 24" aria-hidden="true">
            <circle cx="12" cy="12" r="4" />
            <path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M6.3 17.7l-1.4 1.4M19.1 4.9l-1.4 1.4" />
          </svg>
          <svg v-else class="icon" viewBox="0 0 24 24" aria-hidden="true">
            <path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8Z" />
          </svg>
        </button>

        <button
          type="button"
          class="btn"
          :title="`老板键伪装 (${hotkeyLabel})`"
          @click="setBossMode(true)"
        >
          <svg class="icon" viewBox="0 0 24 24" aria-hidden="true">
            <rect x="3" y="7" width="18" height="13" rx="2" />
            <path d="M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" />
          </svg>
          <span class="btn-label-hide">老板键</span>
        </button>

        <button
          type="button"
          class="btn btn-icon"
          title="自定义老板键"
          aria-label="自定义老板键"
          @click="openSettings"
        >
          <svg class="icon" viewBox="0 0 24 24" aria-hidden="true">
            <circle cx="12" cy="12" r="3" />
            <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9c.26.604.852.997 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1Z" />
          </svg>
        </button>
      </div>
    </div>
  </header>
</template>
