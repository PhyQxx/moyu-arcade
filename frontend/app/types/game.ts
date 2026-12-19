export type LicenseStatus = 'permissive' | 'attribution' | 'pending'

export type GameOrientation = 'portrait' | 'landscape' | 'any'

export type GameStatus = 'draft' | 'published' | 'hidden'

export interface GameItem {
  id?: number
  slug: string
  name: string
  category: string
  tags: string[]
  description: string
  entryUrl: string
  coverUrl: string | null
  orientation: GameOrientation
  mobileReady: boolean
  playersMode: string
  author: string
  sourceUrl: string
  license: string
  licenseStatus: LicenseStatus
  status: GameStatus
  repoStars: number
  repoUpdatedAt: string | null
  playCount?: number
  likeCount?: number
  sortOrder: number
}

export interface ApiEnvelope<T> {
  code: number
  message: string
  data: T
}

export interface UserProfile {
  id: number
  username: string
  nickname: string
  role: 'USER' | 'ADMIN' | string
}

export interface AuthTokenView {
  tokenName: string
  tokenValue: string
  user: UserProfile
}

export interface GameReportRecord {
  id: number
  gameId: number | null
  type: ReportType | string
  content: string
  contact?: string | null
  status: 'open' | 'resolved' | 'closed' | string
  createdAt?: string
}

export interface GameSubmissionRecord {
  id: number
  name: string
  sourceUrl: string
  category?: string
  license?: string
  note?: string
  userId?: number | null
  status: 'pending' | 'approved' | 'rejected' | string
  createdAt?: string
}

export interface RecentPlayRecord {
  slug: string
  ts: number
}

export type BossMode = 'table' | 'doc' | 'image'

export type BossHotkey = 'Escape' | 'Alt+B' | 'Ctrl+Shift+X'

export type BossPresetKey = 'dev' | 'pm' | 'finance' | 'doc'

export interface BossConfig {
  label?: string
  preset: BossPresetKey | 'custom'
  mode: BossMode
  hotkey: BossHotkey
  tabTitle: string
  heading: string
  subtitle: string
  tableHeaders: string[]
  tableRows: string[][]
  docContent: string
  imageDataUrl?: string
}

export interface BossSyncPayload {
  preset: BossPresetKey | 'custom'
  mode: BossMode
  hotkey: BossHotkey
  tabTitle: string
  heading: string
  subtitle: string
  tableHeaders: string[]
  tableRows: string[][]
  docContent: string
}

export interface GameSubmissionInput {
  name: string
  sourceUrl: string
  category: string
  license: string
  note: string
}

export type ReportType = 'broken' | 'copyright' | 'mobile' | 'other'

export interface GameReportInput {
  gameSlug?: string
  type: ReportType
  content: string
  contact?: string
}

export interface ActionReceipt {
  ok: boolean
  mode: 'api' | 'local'
  message: string
}
