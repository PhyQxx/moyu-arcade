<script setup lang="ts">
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import type { GameItem } from '~/types/game'
import { getLicenseBadgeClass } from '~/utils/gameFilter'
import { useBossKey } from '~/composables/useBossKey'

const props = withDefaults(
  defineProps<{
    game: GameItem | null
    mode?: 'modal' | 'inline'
    bundleReady?: boolean
  }>(),
  {
    mode: 'modal',
    bundleReady: false,
  },
)

const emit = defineEmits<{
  close: []
}>()

const { isOpen: bossOpen, handleKeydown: handleBossKeydown } = useBossKey()

const reloadSeed = ref(0)
const portraitMode = ref(false)
const shellRef = ref<HTMLElement | null>(null)
const iframeRef = ref<HTMLIFrameElement | null>(null)
let attachedWin: Window | null = null

watch(
  () => props.game?.slug,
  () => {
    portraitMode.value = props.game?.orientation === 'portrait'
    reloadSeed.value += 1
  },
  { immediate: true },
)

const shouldRenderIframe = computed(() => Boolean(props.game && props.bundleReady && !bossOpen.value))
const licenseClass = computed(() => (props.game ? getLicenseBadgeClass(props.game.licenseStatus) : 'lic-pending'))
const repoLabel = computed(() => (props.game ? props.game.sourceUrl.replace(/^https?:\/\/github\.com\//, 'github.com/') : ''))

function detachIframeListener() {
  if (!attachedWin) return
  try {
    attachedWin.removeEventListener('keydown', onIframeKeydown)
  } catch {
    // ignore cross-origin cleanup error
  }
  attachedWin = null
}

function onIframeKeydown(e: KeyboardEvent) {
  handleBossKeydown(e)
}

function handleIframeLoad() {
  detachIframeListener()
  const win = iframeRef.value?.contentWindow
  if (!win) return
  try {
    win.addEventListener('keydown', onIframeKeydown)
    attachedWin = win
  } catch {
    // cross-origin iframe cannot attach keydown listener
  }
}

watch(shouldRenderIframe, (visible) => {
  if (!visible) detachIframeListener()
})

onBeforeUnmount(() => {
  detachIframeListener()
})

function reloadGame() {
  reloadSeed.value += 1
}

function togglePortrait() {
  portraitMode.value = !portraitMode.value
}

function toggleFullscreen() {
  if (typeof document === 'undefined' || !shellRef.value) return
  if (!document.fullscreenElement) {
    void shellRef.value.requestFullscreen?.()
  } else {
    void document.exitFullscreen?.()
  }
}

function handleBackdropClick(e: MouseEvent) {
  if (props.mode === 'modal' && e.target === e.currentTarget) {
    emit('close')
  }
}
</script>

<template>
  <div
    v-if="game && (mode === 'inline' || !bossOpen)"
    :class="mode === 'modal' ? 'modal-backdrop' : undefined"
    :role="mode === 'modal' ? 'dialog' : undefined"
    :aria-modal="mode === 'modal' ? 'true' : undefined"
    :aria-label="mode === 'modal' ? `${game.name} 播放器` : undefined"
    @click="handleBackdropClick"
  >
    <div ref="shellRef" class="player-shell" :class="{ 'is-inline': mode === 'inline' }">
      <div class="player-bar">
        <div class="player-left">
          <button v-if="mode === 'modal'" type="button" class="btn" @click="emit('close')">
            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true">
              <path d="M19 12H5" />
              <path d="m12 19-7-7 7-7" />
            </svg>
            <span class="btn-label-hide">返回</span>
          </button>

          <div class="player-title">
            <span>{{ game.name }}</span>
            <span class="lic-pill" :class="licenseClass">{{ game.license }}</span>
          </div>
        </div>

        <div class="player-right">
          <button type="button" class="btn" title="重新开始" @click="reloadGame">
            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true">
              <path d="M3 12a9 9 0 1 0 3-6.7L3 8" />
              <path d="M3 3v5h5" />
            </svg>
            <span class="btn-label-hide">重开</span>
          </button>

          <button
            type="button"
            class="btn"
            :title="portraitMode ? '切换宽屏显示' : '切换竖屏预览'"
            @click="togglePortrait"
          >
            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true">
              <rect x="7" y="2" width="10" height="20" rx="2" />
              <path d="M12 18h.01" />
            </svg>
            <span class="btn-label-hide">{{ portraitMode ? '宽屏' : '竖屏' }}</span>
          </button>

          <button type="button" class="btn btn-icon" title="全屏" aria-label="全屏" @click="toggleFullscreen">
            <svg class="icon" viewBox="0 0 24 24" aria-hidden="true">
              <path d="M8 3H5a2 2 0 0 0-2 2v3" />
              <path d="M21 8V5a2 2 0 0 0-2-2h-3" />
              <path d="M3 16v3a2 2 0 0 0 2 2h3" />
              <path d="M16 21h3a2 2 0 0 0 2-2v-3" />
            </svg>
          </button>
        </div>
      </div>

      <div class="player-stage" :class="{ portrait: portraitMode }">
        <ClientOnly>
          <iframe
            v-if="shouldRenderIframe"
            :key="`${game.slug}-${reloadSeed}`"
            ref="iframeRef"
            class="player-frame"
            :src="game.entryUrl"
            :title="game.name"
            sandbox="allow-scripts allow-same-origin allow-pointer-lock allow-modals allow-forms"
            allow="fullscreen; autoplay"
            referrerpolicy="no-referrer"
            loading="lazy"
            @load="handleIframeLoad"
          />
          <div v-else-if="!bundleReady" class="player-fallback">
            <h3>{{ game.name }}</h3>
            <p>
              当前尚未检测到该游戏的本地静态构建产物（<code>{{ game.entryUrl }}</code>）。
              可运行下方脚本构建后刷新页面即可直接开玩。
            </p>
            <p>
              <code>./scripts/build-subgames.sh {{ game.slug }}</code>
            </p>
            <a class="btn btn-primary" :href="game.sourceUrl" target="_blank" rel="noopener noreferrer">
              前往 GitHub 查看源码
            </a>
          </div>
          <template #fallback>
            <div class="player-fallback">
              <p>正在准备沙箱播放器…</p>
            </div>
          </template>
        </ClientOnly>
      </div>

      <div class="player-foot">
        <div class="player-foot-meta">
          <span>作者：{{ game.author }}</span>
          <span>·</span>
          <a :href="game.sourceUrl" target="_blank" rel="noopener noreferrer">{{ repoLabel }}</a>
        </div>
        <div class="player-foot-meta">
          <NuxtLink :to="`/about?game=${game.slug}#report`" @click="emit('close')">报错反馈</NuxtLink>
          <span>·</span>
          <span>{{ bundleReady ? '独立沙箱运行' : '等待构建静态产物' }}</span>
        </div>
      </div>
    </div>
  </div>
</template>
