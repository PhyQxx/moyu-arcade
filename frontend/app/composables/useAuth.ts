import { computed, ref } from 'vue'
import type { ApiEnvelope, AuthTokenView, UserProfile } from '~/types/game'
import { useGameStore } from '~/composables/useGameStore'
import { useBossKey } from '~/composables/useBossKey'

export const AUTH_TOKEN_KEY = 'moyu_arcade_token'

const tokenRef = ref<string | null>(null)
const userRef = ref<UserProfile | null>(null)
const authModalOpen = ref(false)
const authLoading = ref(false)

export function resolveApiBase(): string {
  try {
    const cfg = (globalThis as { useRuntimeConfig?: () => { public?: { apiBase?: string } } }).useRuntimeConfig?.()
    return (cfg?.public?.apiBase || '').replace(/\/+$/, '')
  } catch {
    return ''
  }
}

function readToken(): string | null {
  if (typeof window === 'undefined') return null
  try {
    return window.localStorage.getItem(AUTH_TOKEN_KEY)
  } catch {
    return null
  }
}

function writeToken(value: string | null) {
  if (typeof window === 'undefined') return
  try {
    if (value) {
      window.localStorage.setItem(AUTH_TOKEN_KEY, value)
    } else {
      window.localStorage.removeItem(AUTH_TOKEN_KEY)
    }
  } catch {
    // ignore storage errors
  }
}

export function __resetAuthForTest() {
  tokenRef.value = null
  userRef.value = null
  authModalOpen.value = false
  authLoading.value = false
}

export function useAuth() {
  const hasApi = computed(() => Boolean(resolveApiBase()))
  const isLoggedIn = computed(() => Boolean(tokenRef.value && userRef.value))
  const isAdmin = computed(() => userRef.value?.role === 'ADMIN')

  function authHeaders(): Record<string, string> {
    if (!tokenRef.value) return {}
    return { Authorization: `Bearer ${tokenRef.value}` }
  }

  function openAuthModal() {
    authModalOpen.value = true
  }

  function closeAuthModal() {
    authModalOpen.value = false
  }

  function clearSession() {
    tokenRef.value = null
    userRef.value = null
    writeToken(null)
  }

  async function hydrateAuth(): Promise<void> {
    const apiBase = resolveApiBase()
    const saved = readToken()
    if (!apiBase || !saved) return
    tokenRef.value = saved
    try {
      const res = await fetch(`${apiBase}/api/v1/auth/me`, {
        headers: { Authorization: `Bearer ${saved}` },
      })
      if (res.status === 401) {
        clearSession()
        return
      }
      if (!res.ok) return
      const payload = (await res.json()) as ApiEnvelope<UserProfile>
      if (payload?.code === 0 && payload.data) {
        userRef.value = payload.data
        await Promise.allSettled([
          useGameStore().pullMemberState(),
          useBossKey().syncBossConfigAfterLogin(),
        ])
      }
    } catch {
      // keep silent in offline mode
    }
  }

  async function submitAuth(
    endpoint: 'login' | 'register',
    body: Record<string, string>,
  ): Promise<{ ok: boolean; message: string }> {
    const apiBase = resolveApiBase()
    if (!apiBase) {
      return { ok: false, message: '当前为纯静态模式，未配置后端 API 地址。' }
    }
    authLoading.value = true
    try {
      const res = await fetch(`${apiBase}/api/v1/auth/${endpoint}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(body),
      })
      const payload = (await res.json().catch(() => null)) as ApiEnvelope<AuthTokenView> | null
      if (!res.ok || !payload || payload.code !== 0 || !payload.data) {
        return {
          ok: false,
          message: payload?.message || (endpoint === 'login' ? '登录失败' : '注册失败'),
        }
      }
      tokenRef.value = payload.data.tokenValue
      userRef.value = payload.data.user
      writeToken(payload.data.tokenValue)
      authModalOpen.value = false
      await Promise.allSettled([
        useGameStore().syncGuestDataToCloud(),
        useBossKey().syncBossConfigAfterLogin(),
      ])
      return { ok: true, message: endpoint === 'login' ? '登录成功' : '注册成功' }
    } catch {
      return { ok: false, message: '网络异常，请确认后端服务已启动。' }
    } finally {
      authLoading.value = false
    }
  }

  function login(username: string, password: string) {
    return submitAuth('login', { username: username.trim(), password })
  }

  function register(username: string, password: string, nickname: string) {
    return submitAuth('register', {
      username: username.trim(),
      password,
      nickname: nickname.trim(),
    })
  }

  async function logout(): Promise<void> {
    const apiBase = resolveApiBase()
    const current = tokenRef.value
    clearSession()
    if (!apiBase || !current) return
    try {
      await fetch(`${apiBase}/api/v1/auth/logout`, {
        method: 'POST',
        headers: { Authorization: `Bearer ${current}` },
      })
    } catch {
      // ignore logout network error
    }
  }

  return {
    token: tokenRef,
    user: userRef,
    hasApi,
    isLoggedIn,
    isAdmin,
    authModalOpen,
    authLoading,
    authHeaders,
    openAuthModal,
    closeAuthModal,
    clearSession,
    hydrateAuth,
    login,
    register,
    logout,
  }
}
