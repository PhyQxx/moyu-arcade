import type { GameItem, LicenseStatus } from '~/types/game'

export const CATEGORIES = [
  '全部',
  '文字模拟',
  '成语益智',
  '逻辑益智',
  '消除合成',
  '传统棋牌',
  '怀旧街机',
  '多人联机',
] as const

export interface GameFilterOptions {
  category: string
  search: string
  mobileOnly: boolean
  permissiveOnly: boolean
  includeDrafts?: boolean
}

export function filterGames(games: GameItem[], options: GameFilterOptions): GameItem[] {
  const q = options.search.trim().toLowerCase()
  return games.filter((g) => {
    if (!options.includeDrafts && g.status !== 'published') return false
    if (options.category !== '全部' && g.category !== options.category) return false
    if (options.mobileOnly && !g.mobileReady) return false
    if (options.permissiveOnly && g.licenseStatus !== 'permissive') return false
    if (q) {
      const hay = [
        g.name,
        g.category,
        g.description,
        g.author,
        g.license,
        ...(g.tags || []),
      ]
        .join(' ')
        .toLowerCase()
      if (!hay.includes(q)) return false
    }
    return true
  })
}

export function getLicenseBadgeClass(status: LicenseStatus): 'lic-ok' | 'lic-attr' | 'lic-pending' {
  if (status === 'permissive') return 'lic-ok'
  if (status === 'attribution') return 'lic-attr'
  return 'lic-pending'
}

export function isValidHttpsUrl(raw: string): boolean {
  const value = raw.trim()
  if (!value) return false
  try {
    const parsed = new URL(value)
    return parsed.protocol === 'https:' && Boolean(parsed.hostname) && parsed.hostname.includes('.')
  } catch {
    return false
  }
}
