import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { __resetGameStoreForTest, STORAGE_KEYS, useGameStore } from '~/composables/useGameStore'
import { __resetAuthForTest, AUTH_TOKEN_KEY, useAuth } from '~/composables/useAuth'

function setApiBase(apiBase: string) {
  ;(globalThis as { useRuntimeConfig?: unknown }).useRuntimeConfig = () => ({
    public: { apiBase },
  })
}

describe('useGameStore', () => {
  beforeEach(() => {
    window.localStorage.clear()
    __resetAuthForTest()
    __resetGameStoreForTest()
    setApiBase('')
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    delete (globalThis as { useRuntimeConfig?: unknown }).useRuntimeConfig
  })

  it('toggles and persists favorites', () => {
    const store = useGameStore()
    store.hydrateLocalState()

    expect(store.isFavorite('life-restart')).toBe(false)
    store.toggleFavorite('life-restart')
    expect(store.isFavorite('life-restart')).toBe(true)
    expect(JSON.parse(window.localStorage.getItem(STORAGE_KEYS.favorites) || '[]')).toEqual(['life-restart'])

    store.toggleFavorite('life-restart')
    expect(store.isFavorite('life-restart')).toBe(false)
  })

  it('deduplicates, prepends, caps recent history at 8, and clears it', () => {
    const store = useGameStore()
    for (let i = 1; i <= 10; i++) {
      store.recordRecent(`game-${i}`)
    }
    expect(store.recent.value).toHaveLength(8)
    expect(store.recent.value[0]?.slug).toBe('game-10')
    expect(store.recent.value[7]?.slug).toBe('game-3')

    store.recordRecent('game-5')
    expect(store.recent.value).toHaveLength(8)
    expect(store.recent.value[0]?.slug).toBe('game-5')
    expect(store.recent.value.filter(r => r.slug === 'game-5')).toHaveLength(1)

    store.clearRecent()
    expect(store.recent.value).toEqual([])
    expect(window.localStorage.getItem(STORAGE_KEYS.recent)).toBe('[]')
  })

  it('recovers gracefully from corrupted localStorage JSON', () => {
    window.localStorage.setItem(STORAGE_KEYS.favorites, '{not-json')
    window.localStorage.setItem(STORAGE_KEYS.recent, '42')

    const store = useGameStore()
    expect(() => store.hydrateLocalState()).not.toThrow()
    expect(store.favorites.value).toEqual([])
    expect(store.recent.value).toEqual([])
  })

  it('fetches catalog from API and falls back to bundled data on network failure', async () => {
    setApiBase('http://localhost:8000')
    const store = useGameStore()
    const initialCount = store.publishedGames.value.length

    const fetchMock = vi.fn()
      .mockResolvedValueOnce({
        ok: true,
        json: async () => ({
          code: 0,
          message: 'ok',
          data: [
            {
              id: 99,
              slug: 'api-game',
              name: 'API 测试游戏',
              category: '文字模拟',
              tags: [],
              description: '来自后端',
              entryUrl: '/play/api-game/index.html',
              coverUrl: null,
              orientation: 'portrait',
              mobileReady: true,
              playersMode: '单人',
              author: 'tester',
              sourceUrl: 'https://github.com/example/api-game',
              license: 'MIT',
              licenseStatus: 'permissive',
              status: 'published',
              repoStars: 1,
              repoUpdatedAt: null,
              playCount: 5,
              likeCount: 2,
              sortOrder: 1,
            },
          ],
        }),
      })
      .mockRejectedValueOnce(new Error('offline'))
    vi.stubGlobal('fetch', fetchMock)

    await store.fetchCatalogFromApi()
    expect(store.publishedGames.value).toHaveLength(1)
    expect(store.publishedGames.value[0]?.slug).toBe('api-game')

    __resetGameStoreForTest()
    await store.fetchCatalogFromApi()
    expect(store.publishedGames.value).toHaveLength(initialCount)
  })

  it('syncs guest data, toggles cloud favorites, likes, and handles submission/report errors', async () => {
    setApiBase('http://localhost:8000')
    const auth = useAuth()
    auth.token.value = 'tok-123'
    auth.user.value = { id: 1, username: 'u1', nickname: '玩家1', role: 'USER' }
    window.localStorage.setItem(AUTH_TOKEN_KEY, 'tok-123')

    const store = useGameStore()
    const fetchMock = vi.fn(async (url: string, init?: RequestInit) => {
      if (url.endsWith('/api/v1/me/sync')) {
        return {
          ok: true,
          json: async () => ({
            code: 0,
            message: 'ok',
            data: {
              favorites: ['life-restart', 'react-tetris'],
              recent: [{ slug: 'handle', ts: 12345 }],
            },
          }),
        }
      }
      if (url.includes('/api/v1/me/favorites/')) {
        return { ok: true, json: async () => ({ code: 0, message: 'ok', data: null }) }
      }
      if (url.endsWith('/api/v1/games/life-restart/like')) {
        return {
          ok: true,
          json: async () => ({
            code: 0,
            message: 'ok',
            data: { slug: 'life-restart', likeCount: 7, liked: true },
          }),
        }
      }
      if (url.endsWith('/api/v1/submissions')) {
        return {
          ok: false,
          status: 400,
          json: async () => ({ code: 400, message: '仓库地址必须为合法的 https:// 链接', data: null }),
        }
      }
      if (url.endsWith('/api/v1/reports')) {
        return {
          ok: true,
          json: async () => ({ code: 0, message: 'ok', data: { id: 1 } }),
        }
      }
      throw new Error(`unexpected fetch: ${url} ${init?.method || 'GET'}`)
    })
    vi.stubGlobal('fetch', fetchMock)

    store.toggleFavorite('life-restart')
    store.recordRecent('handle')
    await store.syncGuestDataToCloud()
    expect(store.favorites.value).toEqual(['life-restart', 'react-tetris'])
    expect(store.recent.value).toEqual([{ slug: 'handle', ts: 12345 }])

    store.toggleFavorite('chinese-chess')
    store.toggleFavorite('chinese-chess')
    const favCalls = fetchMock.mock.calls.filter(([u]) => String(u).includes('/api/v1/me/favorites/chinese-chess'))
    expect(favCalls).toHaveLength(2)
    expect(favCalls[0]?.[1]?.method).toBe('PUT')
    expect(favCalls[1]?.[1]?.method).toBe('DELETE')
    expect((favCalls[0]?.[1]?.headers as Record<string, string>)?.Authorization).toBe('Bearer tok-123')

    const likeRes = await store.likeGame('life-restart')
    expect(likeRes.ok).toBe(true)
    expect(likeRes.likeCount).toBe(7)
    expect(store.getGameBySlug('life-restart')?.likeCount).toBe(7)

    const subRes = await store.submitGame({
      name: 'Demo',
      sourceUrl: 'http://bad.example.com',
      category: '文字模拟',
      license: 'MIT',
      note: '',
    })
    expect(subRes.ok).toBe(false)
    expect(subRes.mode).toBe('api')
    expect(subRes.message).toContain('https://')

    const repRes = await store.reportGame({
      gameSlug: 'handle',
      type: 'broken',
      content: '白屏',
    })
    expect(repRes.ok).toBe(true)
    expect(repRes.mode).toBe('api')
  })
})
