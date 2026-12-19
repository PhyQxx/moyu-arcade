import { computed, ref } from 'vue'
import type { ApiEnvelope, BossConfig, BossSyncPayload } from '~/types/game'
import {
  clonePreset,
  formatHotkeyLabel,
  matchBossHotkey,
  stripBossPrivateFields,
} from '~/utils/bossPresets'
import { useGameStore } from '~/composables/useGameStore'
import { resolveApiBase, useAuth } from '~/composables/useAuth'

const BOSS_STORAGE_KEY = 'moyu_arcade_boss_config'

const isOpen = ref(false)
const settingsOpen = ref(false)
const config = ref<BossConfig>(clonePreset('dev'))
let savedTitle = '摸鱼小栈 · MoyuArcade'

function loadStoredConfig(): BossConfig {
  if (typeof window === 'undefined') return clonePreset('dev')
  try {
    const raw = window.localStorage.getItem(BOSS_STORAGE_KEY)
    if (!raw) return clonePreset('dev')
    const parsed = JSON.parse(raw) as Partial<BossConfig>
    if (!parsed || typeof parsed !== 'object') return clonePreset('dev')
    const fallback = clonePreset('dev')
    return {
      ...fallback,
      ...parsed,
      tableHeaders: Array.isArray(parsed.tableHeaders) ? parsed.tableHeaders : fallback.tableHeaders,
      tableRows: Array.isArray(parsed.tableRows) ? parsed.tableRows : fallback.tableRows,
    }
  } catch {
    return clonePreset('dev')
  }
}

function persistConfig(next: BossConfig) {
  if (typeof window === 'undefined') return
  try {
    window.localStorage.setItem(BOSS_STORAGE_KEY, JSON.stringify(next))
  } catch {
    // ignore storage errors
  }
}

export function __resetBossKeyForTest() {
  isOpen.value = false
  settingsOpen.value = false
  config.value = clonePreset('dev')
  savedTitle = '摸鱼小栈 · MoyuArcade'
}

export function useBossKey() {
  const hotkeyLabel = computed(() => formatHotkeyLabel(config.value.hotkey))

  function initBossKey() {
    config.value = loadStoredConfig()
    if (typeof document !== 'undefined' && document.title) {
      savedTitle = document.title
    }
  }

  function setBossMode(open: boolean) {
    if (open) {
      if (!isOpen.value && typeof document !== 'undefined') {
        savedTitle = document.title || savedTitle
      }
      isOpen.value = true
      settingsOpen.value = false
      useGameStore().closeGameModal()
      if (typeof document !== 'undefined') {
        document.title = config.value.tabTitle || '工作文档'
        document.body.style.overflow = 'hidden'
      }
    } else {
      isOpen.value = false
      if (typeof document !== 'undefined') {
        document.title = savedTitle
        if (!useGameStore().activeModalGame.value && !settingsOpen.value) {
          document.body.style.overflow = ''
        }
      }
    }
  }

  function openSettings() {
    settingsOpen.value = true
    if (typeof document !== 'undefined') {
      document.body.style.overflow = 'hidden'
    }
  }

  function closeSettings() {
    settingsOpen.value = false
    if (typeof document !== 'undefined' && !useGameStore().activeModalGame.value && !isOpen.value) {
      document.body.style.overflow = ''
    }
  }

  function saveConfig(next: BossConfig) {
    const cloned: BossConfig = {
      ...next,
      tableHeaders: [...(next.tableHeaders || [])],
      tableRows: (next.tableRows || []).map(row => [...row]),
    }
    config.value = cloned
    persistConfig(cloned)
    void pushBossConfigToCloud()
  }

  async function pushBossConfigToCloud(): Promise<void> {
    const apiBase = resolveApiBase()
    const auth = useAuth()
    if (!apiBase || !auth.isLoggedIn.value) return
    try {
      const payload = getCloudSyncPayload()
      await fetch(`${apiBase}/api/v1/me/boss-config`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          ...auth.authHeaders(),
        },
        body: JSON.stringify(payload),
      })
    } catch {
      // ignore cloud sync errors
    }
  }

  async function syncBossConfigAfterLogin(): Promise<void> {
    const apiBase = resolveApiBase()
    const auth = useAuth()
    if (!apiBase || !auth.isLoggedIn.value) return
    try {
      const res = await fetch(`${apiBase}/api/v1/me/boss-config`, {
        headers: auth.authHeaders(),
      })
      if (!res.ok) return
      const payload = (await res.json()) as ApiEnvelope<Partial<BossSyncPayload> | null>
      if (payload?.code === 0 && payload.data && typeof payload.data === 'object') {
        const remote = payload.data
        const localImage = config.value.imageDataUrl
        const merged: BossConfig = {
          ...config.value,
          ...remote,
          tableHeaders: Array.isArray(remote.tableHeaders) ? remote.tableHeaders : config.value.tableHeaders,
          tableRows: Array.isArray(remote.tableRows) ? remote.tableRows : config.value.tableRows,
          imageDataUrl: localImage,
        }
        config.value = merged
        persistConfig(merged)
      } else if (payload?.code === 0 && payload.data == null) {
        await pushBossConfigToCloud()
      }
    } catch {
      // ignore cloud sync errors
    }
  }

  function resetConfig() {
    const def = clonePreset('dev')
    saveConfig(def)
    return def
  }

  function getCloudSyncPayload(): BossSyncPayload {
    return stripBossPrivateFields(config.value)
  }

  function handleKeydown(e: KeyboardEvent): boolean {
    if (matchBossHotkey(e, config.value.hotkey)) {
      if (settingsOpen.value) {
        if (e.key === 'Escape') {
          e.preventDefault?.()
          closeSettings()
          return true
        }
        return false
      }
      const target = e.target as HTMLElement | null
      const inInput = Boolean(
        target && ['INPUT', 'TEXTAREA', 'SELECT'].includes(target.tagName),
      )
      if (inInput && !isOpen.value && config.value.hotkey !== 'Escape') {
        return false
      }
      e.preventDefault?.()
      setBossMode(!isOpen.value)
      return true
    }
    if (e.key === 'Escape' && settingsOpen.value) {
      e.preventDefault?.()
      closeSettings()
      return true
    }
    return false
  }

  return {
    isOpen,
    settingsOpen,
    config,
    hotkeyLabel,
    initBossKey,
    setBossMode,
    openSettings,
    closeSettings,
    saveConfig,
    resetConfig,
    pushBossConfigToCloud,
    syncBossConfigAfterLogin,
    getCloudSyncPayload,
    handleKeydown,
  }
}
