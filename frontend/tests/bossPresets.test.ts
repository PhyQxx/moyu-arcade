import { describe, expect, it } from 'vitest'
import {
  BOSS_PRESETS,
  clonePreset,
  matchBossHotkey,
  stripBossPrivateFields,
  stripHtmlTags,
} from '~/utils/bossPresets'

describe('clonePreset', () => {
  it('deep-clones preset headers and rows without mutating original', () => {
    const cloned = clonePreset('dev')
    cloned.tableRows[0]![1] = '修改后的事项'
    cloned.tableHeaders[0] = '新表头'

    expect(BOSS_PRESETS.dev.tableRows[0]![1]).not.toBe('修改后的事项')
    expect(BOSS_PRESETS.dev.tableHeaders[0]).toBe('模块')
  })
})

describe('stripHtmlTags & stripBossPrivateFields', () => {
  it('strips imageDataUrl and HTML tags before cloud sync', () => {
    const dirty = {
      ...clonePreset('doc'),
      mode: 'image' as const,
      tabTitle: '<script>alert(1)</script>工作周报',
      heading: '<b>周报</b>',
      subtitle: '<i>内部</i>',
      tableHeaders: ['<th>A</th>'],
      tableRows: [['<img src=x onerror=1>内容']],
      docContent: '<p>正文</p>',
      imageDataUrl: 'data:image/png;base64,secret_screenshot',
    }

    const payload = stripBossPrivateFields(dirty)

    expect('imageDataUrl' in payload).toBe(false)
    expect(payload.mode).toBe('table')
    expect(payload.tabTitle).toBe('alert(1)工作周报')
    expect(payload.heading).toBe('周报')
    expect(payload.subtitle).toBe('内部')
    expect(payload.tableHeaders).toEqual(['A'])
    expect(payload.tableRows).toEqual([['内容']])
    expect(payload.docContent).toBe('正文')
    expect(stripHtmlTags('<div>hello</div>')).toBe('hello')
  })
})

describe('matchBossHotkey', () => {
  const base = { key: '', altKey: false, ctrlKey: false, metaKey: false, shiftKey: false }

  it('matches Escape, Alt+B, and Ctrl/Meta+Shift+X', () => {
    expect(matchBossHotkey({ ...base, key: 'Escape' }, 'Escape')).toBe(true)
    expect(matchBossHotkey({ ...base, key: 'b', altKey: true }, 'Alt+B')).toBe(true)
    expect(matchBossHotkey({ ...base, key: 'B', altKey: true }, 'Alt+B')).toBe(true)
    expect(matchBossHotkey({ ...base, key: 'b' }, 'Alt+B')).toBe(false)
    expect(matchBossHotkey({ ...base, key: 'X', ctrlKey: true, shiftKey: true }, 'Ctrl+Shift+X')).toBe(true)
    expect(matchBossHotkey({ ...base, key: 'x', metaKey: true, shiftKey: true }, 'Ctrl+Shift+X')).toBe(true)
    expect(matchBossHotkey({ ...base, key: 'x', ctrlKey: true }, 'Ctrl+Shift+X')).toBe(false)
  })
})
