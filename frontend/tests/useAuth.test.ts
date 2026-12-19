import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { __resetAuthForTest, AUTH_TOKEN_KEY, useAuth } from '~/composables/useAuth'
import { __resetBossKeyForTest } from '~/composables/useBossKey'
import { __resetGameStoreForTest } from '~/composables/useGameStore'

describe('useAuth', () => {
  beforeEach(() => {
    window.localStorage.clear()
    __resetAuthForTest()
    __resetBossKeyForTest()
    __resetGameStoreForTest()
    ;(globalThis as { useRuntimeConfig?: unknown }).useRuntimeConfig = () => ({
      public: { apiBase: 'http://localhost:8000' },
    })
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    delete (globalThis as { useRuntimeConfig?: unknown }).useRuntimeConfig
  })

  it('persists token on login and triggers guest sync plus boss config sync', async () => {
    const fetchMock = vi.fn(async (url: string) => {
      if (url.endsWith('/api/v1/auth/login')) {
        return {
          ok: true,
          json: async () => ({
            code: 0,
            message: 'ok',
            data: {
              tokenName: 'Authorization',
              tokenValue: 'jwt-demo',
              user: { id: 2, username: 'alice', nickname: 'Alice', role: 'USER' },
            },
          }),
        }
      }
      if (url.endsWith('/api/v1/me/sync')) {
        return {
          ok: true,
          json: async () => ({ code: 0, message: 'ok', data: { favorites: ['handle'], recent: [] } }),
        }
      }
      if (url.endsWith('/api/v1/me/boss-config')) {
        return {
          ok: true,
          json: async () => ({ code: 0, message: 'ok', data: { mode: 'table', tabTitle: '周报' } }),
        }
      }
      return { ok: true, json: async () => ({ code: 0, message: 'ok', data: null }) }
    })
    vi.stubGlobal('fetch', fetchMock)

    const auth = useAuth()
    const res = await auth.login('alice', 'pass123')
    expect(res.ok).toBe(true)
    expect(window.localStorage.getItem(AUTH_TOKEN_KEY)).toBe('jwt-demo')
    expect(auth.isLoggedIn.value).toBe(true)

    const calledUrls = fetchMock.mock.calls.map(([u]) => String(u))
    expect(calledUrls).toContain('http://localhost:8000/api/v1/me/sync')
    expect(calledUrls).toContain('http://localhost:8000/api/v1/me/boss-config')
  })

  it('clears expired token when hydrateAuth receives 401', async () => {
    window.localStorage.setItem(AUTH_TOKEN_KEY, 'expired-tok')
    const fetchMock = vi.fn().mockResolvedValue({
      ok: false,
      status: 401,
      json: async () => ({ code: 401, message: '请先登录', data: null }),
    })
    vi.stubGlobal('fetch', fetchMock)

    const auth = useAuth()
    await auth.hydrateAuth()

    expect(auth.token.value).toBeNull()
    expect(auth.user.value).toBeNull()
    expect(window.localStorage.getItem(AUTH_TOKEN_KEY)).toBeNull()
  })
})
