import { ref } from 'vue'

export type ThemeMode = 'light' | 'dark'

const THEME_STORAGE_KEY = 'moyu_arcade_theme'

const theme = ref<ThemeMode>('light')

export function useTheme() {
  function applyTheme(next: ThemeMode) {
    theme.value = next
    if (typeof document !== 'undefined') {
      document.documentElement.setAttribute('data-theme', next)
    }
  }

  function initTheme() {
    if (typeof window === 'undefined') return
    try {
      const saved = window.localStorage.getItem(THEME_STORAGE_KEY)
      if (saved === 'dark' || saved === 'light') {
        applyTheme(saved)
        return
      }
    } catch {
      // ignore storage errors
    }
    applyTheme('light')
  }

  function toggleTheme() {
    const next: ThemeMode = theme.value === 'dark' ? 'light' : 'dark'
    applyTheme(next)
    if (typeof window !== 'undefined') {
      try {
        window.localStorage.setItem(THEME_STORAGE_KEY, next)
      } catch {
        // ignore storage errors
      }
    }
  }

  return {
    theme,
    initTheme,
    toggleTheme,
  }
}
