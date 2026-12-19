import { computed, ref } from 'vue'
import gamesRaw from '~/data/games.json'
import builtGamesRaw from '~/data/built-games.json'
import type {
  ActionReceipt,
  ApiEnvelope,
  GameItem,
  GameReportInput,
  GameSubmissionInput,
  RecentPlayRecord,
} from '~/types/game'
import { resolveApiBase, useAuth } from '~/composables/useAuth'

export const STORAGE_KEYS = {
  favorites: 'moyu_arcade_favorites',
  recent: 'moyu_arcade_recent',
  submissions: 'moyu_arcade_local_submissions',
  reports: 'moyu_arcade_local_reports',
} as const

const MAX_RECENT = 8

const allGamesRef = ref<GameItem[]>(gamesRaw as GameItem[])
const builtSlugsRef = ref<string[]>(builtGamesRaw as string[])
const favorites = ref<string[]>([])
const recent = ref<RecentPlayRecord[]>([])
const activeModalGame = ref<GameItem | null>(null)
const searchQuery = ref('')

function readJson<T>(key: string, fallback: T): T {
  if (typeof window === 'undefined') return fallback
  try {
    const raw = window.localStorage.getItem(key)
    if (!raw) return fallback
    const parsed = JSON.parse(raw)
    return parsed as T
  } catch {
    return fallback
  }
}

function writeJson(key: string, value: unknown) {
  if (typeof window === 'undefined') return
  try {
    window.localStorage.setItem(key, JSON.stringify(value))
  } catch {
    // ignore storage quota/privacy mode errors
  }
}

export function __resetGameStoreForTest() {
  allGamesRef.value = (gamesRaw as GameItem[]).map(g => ({ ...g }))
  favorites.value = []
  recent.value = []
  activeModalGame.value = null
  searchQuery.value = ''
}

export function useGameStore() {
  const allGames = computed(() => allGamesRef.value)
  const publishedGames = computed(() => allGamesRef.value.filter(g => g.status === 'published'))
  const builtSlugs = computed(() => new Set(builtSlugsRef.value))

  function updateGameStats(slug: string, patch: { playCount?: number; likeCount?: number }) {
    const idx = allGamesRef.value.findIndex(g => g.slug === slug)
    if (idx < 0) return
    const current = allGamesRef.value[idx]
    if (!current) return
    const next = [...allGamesRef.value]
    next[idx] = { ...current, ...patch }
    allGamesRef.value = next
    if (activeModalGame.value?.slug === slug) {
      activeModalGame.value = next[idx]
    }
  }

  async function fetchCatalogFromApi(): Promise<void> {
    const apiBase = resolveApiBase()
    if (!apiBase) return
    try {
      const res = await fetch(`${apiBase}/api/v1/games`)
      if (!res.ok) return
      const payload = (await res.json()) as ApiEnvelope<GameItem[]>
      if (payload?.code === 0 && Array.isArray(payload.data)) {
        allGamesRef.value = payload.data
      }
    } catch {
      // keep bundled games.json fallback
    }
  }

  function hydrateLocalState() {
    const savedFavs = readJson<unknown>(STORAGE_KEYS.favorites, [])
    favorites.value = Array.isArray(savedFavs)
      ? savedFavs.filter((s): s is string => typeof s === 'string')
      : []

    const savedRecent = readJson<unknown>(STORAGE_KEYS.recent, [])
    recent.value = Array.isArray(savedRecent)
      ? savedRecent
          .filter(
            (r): r is RecentPlayRecord =>
              Boolean(r) && typeof r === 'object' && typeof (r as RecentPlayRecord).slug === 'string',
          )
          .slice(0, MAX_RECENT)
      : []
  }

  function isFavorite(slug: string): boolean {
    return favorites.value.includes(slug)
  }

  function toggleFavorite(slug: string) {
    const idx = favorites.value.indexOf(slug)
    const adding = idx < 0
    if (adding) {
      favorites.value = [slug, ...favorites.value]
    } else {
      favorites.value = favorites.value.filter(s => s !== slug)
    }
    writeJson(STORAGE_KEYS.favorites, favorites.value)

    const apiBase = resolveApiBase()
    const auth = useAuth()
    if (apiBase && auth.isLoggedIn.value) {
      void fetch(`${apiBase}/api/v1/me/favorites/${encodeURIComponent(slug)}`, {
        method: adding ? 'PUT' : 'DELETE',
        headers: auth.authHeaders(),
      }).catch(() => {})
    }
  }

  function recordRecent(slug: string) {
    const next: RecentPlayRecord[] = [
      { slug, ts: Date.now() },
      ...recent.value.filter(r => r.slug !== slug),
    ].slice(0, MAX_RECENT)
    recent.value = next
    writeJson(STORAGE_KEYS.recent, next)
  }

  function clearRecent() {
    recent.value = []
    writeJson(STORAGE_KEYS.recent, [])

    const apiBase = resolveApiBase()
    const auth = useAuth()
    if (apiBase && auth.isLoggedIn.value) {
      void fetch(`${apiBase}/api/v1/me/recent`, {
        method: 'DELETE',
        headers: auth.authHeaders(),
      }).catch(() => {})
    }
  }

  async function pullMemberState(): Promise<void> {
    const apiBase = resolveApiBase()
    const auth = useAuth()
    if (!apiBase || !auth.isLoggedIn.value) return
    try {
      const [favRes, recRes] = await Promise.all([
        fetch(`${apiBase}/api/v1/me/favorites`, { headers: auth.authHeaders() }),
        fetch(`${apiBase}/api/v1/me/recent`, { headers: auth.authHeaders() }),
      ])
      if (favRes.ok) {
        const favJson = (await favRes.json()) as ApiEnvelope<string[]>
        if (favJson?.code === 0 && Array.isArray(favJson.data)) {
          favorites.value = favJson.data
          writeJson(STORAGE_KEYS.favorites, favorites.value)
        }
      }
      if (recRes.ok) {
        const recJson = (await recRes.json()) as ApiEnvelope<RecentPlayRecord[]>
        if (recJson?.code === 0 && Array.isArray(recJson.data)) {
          recent.value = recJson.data.slice(0, MAX_RECENT)
          writeJson(STORAGE_KEYS.recent, recent.value)
        }
      }
    } catch {
      // ignore network error
    }
  }

  async function syncGuestDataToCloud(): Promise<void> {
    const apiBase = resolveApiBase()
    const auth = useAuth()
    if (!apiBase || !auth.isLoggedIn.value) return
    try {
      const res = await fetch(`${apiBase}/api/v1/me/sync`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          ...auth.authHeaders(),
        },
        body: JSON.stringify({
          favorites: favorites.value,
          recent: recent.value,
        }),
      })
      if (!res.ok) return
      const payload = (await res.json()) as ApiEnvelope<{
        favorites: string[]
        recent: RecentPlayRecord[]
      }>
      if (payload?.code === 0 && payload.data) {
        favorites.value = Array.isArray(payload.data.favorites) ? payload.data.favorites : []
        recent.value = Array.isArray(payload.data.recent) ? payload.data.recent.slice(0, MAX_RECENT) : []
        writeJson(STORAGE_KEYS.favorites, favorites.value)
        writeJson(STORAGE_KEYS.recent, recent.value)
      }
    } catch {
      // ignore sync error
    }
  }

  function getGameBySlug(slug: string, includeDrafts = false): GameItem | undefined {
    const found = allGamesRef.value.find(g => g.slug === slug)
    if (!found) return undefined
    if (!includeDrafts && found.status !== 'published') return undefined
    return found
  }

  function isBundleReady(slug: string): boolean {
    return builtSlugsRef.value.includes(slug)
  }

  function openGameModal(slug: string) {
    const game = getGameBySlug(slug)
    if (!game) return
    activeModalGame.value = game
    recordRecent(slug)
    if (typeof document !== 'undefined') {
      document.body.style.overflow = 'hidden'
    }
    void trackPlay(slug)
  }

  function closeGameModal() {
    activeModalGame.value = null
    if (typeof document !== 'undefined') {
      document.body.style.overflow = ''
    }
  }

  async function trackPlay(slug: string): Promise<void> {
    const apiBase = resolveApiBase()
    if (!apiBase) return
    try {
      const auth = useAuth()
      const res = await fetch(`${apiBase}/api/v1/games/${encodeURIComponent(slug)}/play`, {
        method: 'POST',
        headers: auth.authHeaders(),
      })
      if (!res.ok) return
      const payload = (await res.json()) as ApiEnvelope<{ slug: string; playCount: number }>
      if (payload?.code === 0 && payload.data) {
        updateGameStats(slug, { playCount: payload.data.playCount })
      }
    } catch {
      // ignore telemetry network errors
    }
  }

  async function likeGame(
    slug: string,
  ): Promise<{ ok: boolean; liked: boolean; likeCount: number; message: string }> {
    const apiBase = resolveApiBase()
    if (!apiBase) {
      return { ok: false, liked: false, likeCount: 0, message: '纯静态模式下暂不支持点赞统计。' }
    }
    try {
      const auth = useAuth()
      const res = await fetch(`${apiBase}/api/v1/games/${encodeURIComponent(slug)}/like`, {
        method: 'POST',
        headers: auth.authHeaders(),
      })
      const payload = (await res.json().catch(() => null)) as ApiEnvelope<{
        slug: string
        likeCount: number
        liked: boolean
      }> | null
      if (!res.ok || !payload || payload.code !== 0 || !payload.data) {
        return {
          ok: false,
          liked: false,
          likeCount: 0,
          message: payload?.message || `点赞失败（HTTP ${res.status}）`,
        }
      }
      updateGameStats(slug, { likeCount: payload.data.likeCount })
      return {
        ok: true,
        liked: payload.data.liked,
        likeCount: payload.data.likeCount,
        message: payload.data.liked ? '感谢点赞！' : '24 小时内已点过赞。',
      }
    } catch {
      return { ok: false, liked: false, likeCount: 0, message: '网络异常，请稍后重试。' }
    }
  }

  async function submitGame(input: GameSubmissionInput): Promise<ActionReceipt> {
    const apiBase = resolveApiBase()
    if (apiBase) {
      const auth = useAuth()
      const res = await fetch(`${apiBase}/api/v1/submissions`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          ...auth.authHeaders(),
        },
        body: JSON.stringify(input),
      })
      if (!res.ok) {
        const errPayload = (await res.json().catch(() => null)) as ApiEnvelope<unknown> | null
        return {
          ok: false,
          mode: 'api',
          message: errPayload?.message || `提交失败（HTTP ${res.status}），请稍后重试。`,
        }
      }
      return { ok: true, mode: 'api', message: '投稿已提交，等待审核上架。' }
    }

    const existing = readJson<Array<GameSubmissionInput & { createdAt: string }>>(STORAGE_KEYS.submissions, [])
    const safeList = Array.isArray(existing) ? existing : []
    safeList.unshift({ ...input, createdAt: new Date().toISOString() })
    writeJson(STORAGE_KEYS.submissions, safeList.slice(0, 20))
    return {
      ok: true,
      mode: 'local',
      message: '当前为纯静态模式，投稿已暂存本地并生成下方 sources.json 片段，便于直接合入仓库。',
    }
  }

  async function reportGame(input: GameReportInput): Promise<ActionReceipt> {
    const apiBase = resolveApiBase()
    if (apiBase) {
      const auth = useAuth()
      const res = await fetch(`${apiBase}/api/v1/reports`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          ...auth.authHeaders(),
        },
        body: JSON.stringify(input),
      })
      if (!res.ok) {
        const errPayload = (await res.json().catch(() => null)) as ApiEnvelope<unknown> | null
        return {
          ok: false,
          mode: 'api',
          message: errPayload?.message || `反馈提交失败（HTTP ${res.status}），请稍后重试。`,
        }
      }
      return { ok: true, mode: 'api', message: '反馈已收到，我们会尽快核查处理。' }
    }

    const existing = readJson<Array<GameReportInput & { createdAt: string }>>(STORAGE_KEYS.reports, [])
    const safeList = Array.isArray(existing) ? existing : []
    safeList.unshift({ ...input, createdAt: new Date().toISOString() })
    writeJson(STORAGE_KEYS.reports, safeList.slice(0, 20))
    return {
      ok: true,
      mode: 'local',
      message: '当前为纯静态模式，反馈已记录在当前浏览器本地；如涉及版权下架，请直接通过仓库 Issue 联系站长。',
    }
  }

  return {
    allGames,
    publishedGames,
    builtSlugs,
    favorites,
    recent,
    activeModalGame,
    searchQuery,
    fetchCatalogFromApi,
    hydrateLocalState,
    isFavorite,
    toggleFavorite,
    recordRecent,
    clearRecent,
    pullMemberState,
    syncGuestDataToCloud,
    getGameBySlug,
    isBundleReady,
    openGameModal,
    closeGameModal,
    trackPlay,
    likeGame,
    submitGame,
    reportGame,
  }
}
