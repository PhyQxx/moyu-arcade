import { describe, expect, it } from 'vitest'
import type { GameItem } from '~/types/game'
import { filterGames, getLicenseBadgeClass, isValidHttpsUrl } from '~/utils/gameFilter'

const sampleGames: GameItem[] = [
  {
    slug: 'life-restart',
    name: '人生重开模拟器',
    category: '文字模拟',
    tags: ['梗文化', '抽卡'],
    description: '抽天赋、配属性。',
    entryUrl: '/play/life-restart/index.html',
    coverUrl: null,
    orientation: 'portrait',
    mobileReady: true,
    playersMode: '单人',
    author: 'VickScarlet',
    sourceUrl: 'https://github.com/VickScarlet/lifeRestart',
    license: 'MIT',
    licenseStatus: 'permissive',
    status: 'published',
    repoStars: 1000,
    repoUpdatedAt: null,
    sortOrder: 10,
  },
  {
    slug: 'vue-xiuxiangame',
    name: '我的文字修仙全靠刷',
    category: '文字模拟',
    tags: ['修仙挂机'],
    description: '文字修仙挂机游戏。',
    entryUrl: '/play/vue-xiuxiangame/index.html',
    coverUrl: null,
    orientation: 'portrait',
    mobileReady: false,
    playersMode: '单人',
    author: 'setube',
    sourceUrl: 'https://github.com/setube/vue-xiuxiangame',
    license: '自定义(须署名)',
    licenseStatus: 'attribution',
    status: 'published',
    repoStars: 500,
    repoUpdatedAt: null,
    sortOrder: 20,
  },
  {
    slug: 'gobang',
    name: '五子棋 AI',
    category: '传统棋牌',
    tags: ['人机对战'],
    description: '待确认协议游戏。',
    entryUrl: '/play/gobang/index.html',
    coverUrl: null,
    orientation: 'any',
    mobileReady: true,
    playersMode: '单人',
    author: 'lihongxun945',
    sourceUrl: 'https://github.com/lihongxun945/gobang',
    license: '待确认',
    licenseStatus: 'pending',
    status: 'draft',
    repoStars: 200,
    repoUpdatedAt: null,
    sortOrder: 30,
  },
]

describe('filterGames', () => {
  it('hides draft games by default', () => {
    const result = filterGames(sampleGames, {
      category: '全部',
      search: '',
      mobileOnly: false,
      permissiveOnly: false,
    })
    expect(result.map(g => g.slug)).toEqual(['life-restart', 'vue-xiuxiangame'])
  })

  it('includes drafts when explicitly requested', () => {
    const result = filterGames(sampleGames, {
      category: '传统棋牌',
      search: '',
      mobileOnly: false,
      permissiveOnly: false,
      includeDrafts: true,
    })
    expect(result.map(g => g.slug)).toEqual(['gobang'])
  })

  it('filters by category, mobileReady, and permissiveOnly', () => {
    const result = filterGames(sampleGames, {
      category: '文字模拟',
      search: '',
      mobileOnly: true,
      permissiveOnly: true,
    })
    expect(result.map(g => g.slug)).toEqual(['life-restart'])
  })

  it('matches search case-insensitively across name, author, license, and tags', () => {
    expect(
      filterGames(sampleGames, {
        category: '全部',
        search: 'vickscarlet',
        mobileOnly: false,
        permissiveOnly: false,
      }).map(g => g.slug),
    ).toEqual(['life-restart'])

    expect(
      filterGames(sampleGames, {
        category: '全部',
        search: 'mit',
        mobileOnly: false,
        permissiveOnly: false,
      }).map(g => g.slug),
    ).toEqual(['life-restart'])

    expect(
      filterGames(sampleGames, {
        category: '全部',
        search: '修仙挂机',
        mobileOnly: false,
        permissiveOnly: false,
      }).map(g => g.slug),
    ).toEqual(['vue-xiuxiangame'])
  })
})

describe('getLicenseBadgeClass', () => {
  it('maps statuses to CSS badge classes', () => {
    expect(getLicenseBadgeClass('permissive')).toBe('lic-ok')
    expect(getLicenseBadgeClass('attribution')).toBe('lic-attr')
    expect(getLicenseBadgeClass('pending')).toBe('lic-pending')
  })
})

describe('isValidHttpsUrl', () => {
  it('accepts valid https URLs and rejects http/javascript/invalid URLs', () => {
    expect(isValidHttpsUrl('https://github.com/antfu/handle')).toBe(true)
    expect(isValidHttpsUrl('http://github.com/antfu/handle')).toBe(false)
    expect(isValidHttpsUrl('javascript:alert(1)')).toBe(false)
    expect(isValidHttpsUrl('not-a-url')).toBe(false)
    expect(isValidHttpsUrl('https://localhost')).toBe(false)
  })
})
