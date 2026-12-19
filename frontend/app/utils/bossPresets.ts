import type {
  BossConfig,
  BossHotkey,
  BossPresetKey,
  BossSyncPayload,
} from '~/types/game'

export const BOSS_PRESETS: Record<BossPresetKey, BossConfig> = {
  dev: {
    label: '研发 / IT',
    preset: 'dev',
    mode: 'table',
    hotkey: 'Escape',
    tabTitle: 'Q4 前端性能治理清单 - 内部文档',
    heading: 'Q4 前端与静态站性能治理清单',
    subtitle: '内部同步文档 · 更新于 2026-12-19',
    tableHeaders: ['模块', '事项', '状态', '目标节点'],
    tableRows: [
      ['构建分发', '静态资源 Brotli 压缩与缓存策略核验', '进行中', '本周五'],
      ['沙箱隔离', '子页面卸载时事件与音频释放测试', '联调中', '下周二'],
      ['依赖审计', '第三方开源组件 LICENSE 清单复核', '待确认', '月底前'],
      ['体验监控', '首屏渲染耗时与移动端触控巡检', '已完成', '已上线'],
    ],
    docContent: '',
  },
  pm: {
    label: '产品 / 运营',
    preset: 'pm',
    mode: 'table',
    hotkey: 'Escape',
    tabTitle: '用户增长周报与需求排期',
    heading: '本周需求评审与活动排期表',
    subtitle: '产品运营组 · 内部同步',
    tableHeaders: ['方向', '需求 / 活动', '进度', '上线时间'],
    tableRows: [
      ['拉新', '老带新邀请页文案 A/B 测试方案', '评审中', '本周四'],
      ['留存', '新手引导流程精简与埋点核对', '开发中', '下周三'],
      ['内容', '下周公众号专题排版与配图审核', '待确认', '下周一'],
      ['复盘', '上月活动渠道转化数据汇总', '已完成', '已归档'],
    ],
    docContent: '',
  },
  finance: {
    label: '财务 / 行政',
    preset: 'finance',
    mode: 'table',
    hotkey: 'Escape',
    tabTitle: '月度报销与预算核对表',
    heading: '12 月费用报销与预算核对明细',
    subtitle: '财务行政部 · 内部表格',
    tableHeaders: ['类别', '明细项', '核对状态', '截止日期'],
    tableRows: [
      ['差旅', '跨城拜访交通与住宿发票归档', '核对中', '本月 22 日'],
      ['采购', '办公耗材与设备续保合同确认', '待审批', '本月 25 日'],
      ['福利', '季度团建经费预算汇总表', '进行中', '月底前'],
      ['报表', '上月常规支出台账对账', '已完成', '已归档'],
    ],
    docContent: '',
  },
  doc: {
    label: '通用文档 / 学生',
    preset: 'doc',
    mode: 'doc',
    hotkey: 'Escape',
    tabTitle: '阶段性工作纪要 - 文档',
    heading: '阶段性会议纪要与重点事项整理',
    subtitle: '最后编辑：刚刚 · 仅本人与协作组可见',
    tableHeaders: ['模块', '事项', '状态', '节点'],
    tableRows: [['待办', '示例事项', '进行中', '本周']],
    docContent:
      '一、本周完成情况\n1. 完成了相关资料的检索、归档与交叉核对，整体进度符合预期。\n2. 梳理了当前存在的核心问题，并补充了两套可落地的备选方案。\n\n二、下周推进计划\n1. 周二前完成初稿修订，组织相关同学过一遍细节。\n2. 根据反馈补充数据支撑与参考依据，确保月底前顺利交付。\n\n三、待确认事项\n- 跨部门排期是否需要同步顺延一天，待周会进一步对齐。',
  },
}

export function clonePreset(key: BossPresetKey): BossConfig {
  const source = BOSS_PRESETS[key] || BOSS_PRESETS.dev
  return {
    ...source,
    tableHeaders: [...source.tableHeaders],
    tableRows: source.tableRows.map(row => [...row]),
  }
}

export function stripHtmlTags(input: string): string {
  return String(input ?? '').replace(/<[^>]*>/g, '')
}

export function stripBossPrivateFields(config: BossConfig): BossSyncPayload {
  return {
    preset: config.preset,
    mode: config.mode === 'image' ? 'table' : config.mode,
    hotkey: config.hotkey,
    tabTitle: stripHtmlTags(config.tabTitle),
    heading: stripHtmlTags(config.heading),
    subtitle: stripHtmlTags(config.subtitle),
    tableHeaders: (config.tableHeaders || []).map(h => stripHtmlTags(h)),
    tableRows: (config.tableRows || []).map(row => row.map(cell => stripHtmlTags(cell))),
    docContent: stripHtmlTags(config.docContent),
  }
}

export function matchBossHotkey(
  e: Pick<KeyboardEvent, 'key' | 'altKey' | 'ctrlKey' | 'metaKey' | 'shiftKey'>,
  hotkey: BossHotkey,
): boolean {
  const k = hotkey || 'Escape'
  if (k === 'Escape') return e.key === 'Escape'
  if (k === 'Alt+B') return e.altKey && e.key.toLowerCase() === 'b'
  if (k === 'Ctrl+Shift+X') return (e.ctrlKey || e.metaKey) && e.shiftKey && e.key.toLowerCase() === 'x'
  return false
}

export function formatHotkeyLabel(hotkey: BossHotkey): string {
  return hotkey === 'Escape' ? 'Esc' : hotkey
}
