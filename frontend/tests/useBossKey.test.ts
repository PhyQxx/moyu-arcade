import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { __resetAuthForTest, useAuth } from '~/composables/useAuth'
import { __resetBossKeyForTest, useBossKey } from '~/composables/useBossKey'
import { clonePreset } from '~/utils/bossPresets'

describe('useBossKey cloud sync', () => {
  beforeEach(() => {
    window.localStorage.clear()
    __resetAuthForTest()
    __resetBossKeyForTest()
    ;(globalThis as { useRuntimeConfig?: unknown }).useRuntimeConfig = () => ({
      public: { apiBase: 'http://localhost:8000' },
    })
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    delete (globalThis as { useRuntimeConfig?: unknown }).useRuntimeConfig
  })

  it('strips imageDataUrl and downgrades image mode when pushing to cloud', async () => {
    const auth = useAuth()
    auth.token.value = 'tok-boss'
    auth.user.value = { id: 1, username: 'boss', nickname: '老板', role: 'USER' }

    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({ code: 0, message: 'ok', data: {} }),
    })
    vi.stubGlobal('fetch', fetchMock)

    const boss = useBossKey()
    const next = clonePreset('dev')
    next.mode = 'image'
    next.tabTitle = '季度复盘'
    next.imageDataUrl = 'data:image/png;base64,private-screenshot'

    boss.saveConfig(next)
    await vi.waitFor(() => {
      expect(fetchMock).toHaveBeenCalledTimes(1)
    })

    const [url, init] = fetchMock.mock.calls[0] as [string, RequestInit]
    expect(url).toBe('http://localhost:8000/api/v1/me/boss-config')
    expect(init.method).toBe('PUT')
    expect((init.headers as Record<string, string>).Authorization).toBe('Bearer tok-boss')

    const rawBody = String(init.body)
    expect(rawBody).not.toContain('imageDataUrl')
    const parsed = JSON.parse(rawBody) as { mode: string; tabTitle: string }
    expect(parsed.mode).toBe('table')
    expect(parsed.tabTitle).toBe('季度复盘')
  })

  it('preserves local imageDataUrl when pulling remote text config', async () => {
    const auth = useAuth()
    auth.token.value = 'tok-boss'
    auth.user.value = { id: 1, username: 'boss', nickname: '老板', role: 'USER' }

    const boss = useBossKey()
    boss.config.value = {
      ...clonePreset('dev'),
      imageDataUrl: 'data:image/png;base64,local-keep',
    }

    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({
        code: 0,
        message: 'ok',
        data: {
          preset: 'finance',
          mode: 'doc',
          hotkey: 'Alt+B',
          tabTitle: '财务月报',
          heading: '月度预算',
          subtitle: '内部资料',
          docContent: '云端文档内容',
        },
      }),
    })
    vi.stubGlobal('fetch', fetchMock)

    await boss.syncBossConfigAfterLogin()
    expect(boss.config.value.tabTitle).toBe('财务月报')
    expect(boss.config.value.mode).toBe('doc')
    expect(boss.config.value.docContent).toBe('云端文档内容')
    expect(boss.config.value.imageDataUrl).toBe('data:image/png;base64,local-keep')
  })
})
