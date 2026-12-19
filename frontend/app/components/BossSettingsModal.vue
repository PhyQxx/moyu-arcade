<script setup lang="ts">
import { ref, watch } from 'vue'
import type { BossConfig, BossHotkey, BossMode, BossPresetKey } from '~/types/game'
import { BOSS_PRESETS, clonePreset } from '~/utils/bossPresets'
import { useBossKey } from '~/composables/useBossKey'

const MAX_IMAGE_BYTES = 3 * 1024 * 1024

const { settingsOpen, config, closeSettings, saveConfig, setBossMode } = useBossKey()

const draft = ref<BossConfig>(clonePreset('dev'))
const imageError = ref('')

const presetEntries = Object.entries(BOSS_PRESETS) as Array<[BossPresetKey, BossConfig]>

watch(settingsOpen, (open) => {
  if (open) {
    draft.value = {
      ...config.value,
      tableHeaders: [...(config.value.tableHeaders || [])],
      tableRows: (config.value.tableRows || []).map(row => [...row]),
    }
    imageError.value = ''
  }
})

function applyPreset(key: BossPresetKey | 'custom') {
  imageError.value = ''
  if (key === 'custom') {
    draft.value.preset = 'custom'
    draft.value.mode = 'image'
    return
  }
  const keepImg = draft.value.imageDataUrl
  const keepKey = draft.value.hotkey
  const next = clonePreset(key)
  next.hotkey = keepKey
  if (keepImg) next.imageDataUrl = keepImg
  draft.value = next
}

function addRow() {
  draft.value.tableRows.push(['', '', '进行中', ''])
}

function removeRow(idx: number) {
  draft.value.tableRows.splice(idx, 1)
}

function updateRowCell(rowIdx: number, colIdx: number, value: string) {
  const row = draft.value.tableRows[rowIdx]
  if (row) row[colIdx] = value
}

function handleFileChange(e: Event) {
  imageError.value = ''
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  if (file.size > MAX_IMAGE_BYTES) {
    imageError.value = '截图体积超过 3MB，建议压缩后再上传以免超出浏览器本地存储上限。'
    input.value = ''
    return
  }
  const reader = new FileReader()
  reader.onload = () => {
    if (typeof reader.result === 'string') {
      draft.value.imageDataUrl = reader.result
    }
  }
  reader.readAsDataURL(file)
}

function handleReset() {
  imageError.value = ''
  draft.value = clonePreset('dev')
}

function handlePreview() {
  saveConfig(draft.value)
  setBossMode(true)
}

function handleSave() {
  saveConfig(draft.value)
  closeSettings()
}

function handleBackdropClick(e: MouseEvent) {
  if (e.target === e.currentTarget) closeSettings()
}
</script>

<template>
  <div v-if="settingsOpen" class="modal-backdrop" role="dialog" aria-modal="true" aria-label="自定义老板键" @click="handleBackdropClick">
    <div class="settings-shell">
      <div class="settings-head">
        <h2>自定义老板键</h2>
        <button type="button" class="btn btn-icon" aria-label="关闭" @click="closeSettings">
          <svg class="icon" viewBox="0 0 24 24" aria-hidden="true">
            <path d="M18 6 6 18M6 6l12 12" />
          </svg>
        </button>
      </div>

      <div class="settings-body">
        <div class="field-group">
          <span class="field-label">职业预设模板（点击一键套用）</span>
          <div class="preset-row">
            <button
              v-for="[key, preset] in presetEntries"
              :key="key"
              type="button"
              class="preset-btn"
              :class="{ active: draft.preset === key }"
              @click="applyPreset(key)"
            >
              {{ preset.label }}
            </button>
            <button
              type="button"
              class="preset-btn"
              :class="{ active: draft.preset === 'custom' }"
              @click="applyPreset('custom')"
            >
              自定义截图
            </button>
          </div>
        </div>

        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="bossModeSelect">伪装形式</label>
            <select
              id="bossModeSelect"
              v-model="draft.mode"
              class="field-select"
              @change="draft.mode = ($event.target as HTMLSelectElement).value as BossMode"
            >
              <option value="table">数据表格</option>
              <option value="doc">文档正文</option>
              <option value="image">本地截图（全屏）</option>
            </select>
          </div>

          <div class="field-group">
            <label class="field-label" for="bossHotkeySelect">触发快捷键</label>
            <select
              id="bossHotkeySelect"
              v-model="draft.hotkey"
              class="field-select"
              @change="draft.hotkey = ($event.target as HTMLSelectElement).value as BossHotkey"
            >
              <option value="Escape">Esc</option>
              <option value="Alt+B">Alt + B</option>
              <option value="Ctrl+Shift+X">Ctrl + Shift + X</option>
            </select>
          </div>
        </div>

        <div class="field-group">
          <label class="field-label" for="bossTabTitleInput">浏览器标签页标题（触发时自动替换）</label>
          <input
            id="bossTabTitleInput"
            v-model="draft.tabTitle"
            class="field-input"
            type="text"
            placeholder="例如：Q4 周报 - 在线协作"
          />
        </div>

        <div v-if="draft.mode !== 'image'" class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="bossHeadingInput">页面标题</label>
            <input id="bossHeadingInput" v-model="draft.heading" class="field-input" type="text" />
          </div>
          <div class="field-group">
            <label class="field-label" for="bossSubtitleInput">副标题 / 更新信息</label>
            <input id="bossSubtitleInput" v-model="draft.subtitle" class="field-input" type="text" />
          </div>
        </div>

        <div v-if="draft.mode === 'table'" class="field-group">
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <span class="field-label">表格内容（可增删改）</span>
            <button type="button" class="btn" style="height:26px;font-size:12px;padding:0 8px;" @click="addRow">
              + 添加一行
            </button>
          </div>

          <div class="row-editor">
            <div v-for="(row, idx) in draft.tableRows" :key="idx" class="row-edit-item">
              <input
                class="field-input"
                :value="row[0] || ''"
                placeholder="模块"
                @input="updateRowCell(idx, 0, ($event.target as HTMLInputElement).value)"
              />
              <input
                class="field-input"
                :value="row[1] || ''"
                placeholder="事项内容"
                @input="updateRowCell(idx, 1, ($event.target as HTMLInputElement).value)"
              />
              <input
                class="field-input"
                :value="row[2] || ''"
                placeholder="状态"
                @input="updateRowCell(idx, 2, ($event.target as HTMLInputElement).value)"
              />
              <input
                class="field-input"
                :value="row[3] || ''"
                placeholder="节点"
                @input="updateRowCell(idx, 3, ($event.target as HTMLInputElement).value)"
              />
              <button type="button" class="row-del-btn" title="删除行" aria-label="删除行" @click="removeRow(idx)">
                ×
              </button>
            </div>
          </div>
        </div>

        <div v-if="draft.mode === 'doc'" class="field-group">
          <label class="field-label" for="bossDocInput">文档正文</label>
          <textarea
            id="bossDocInput"
            v-model="draft.docContent"
            class="field-textarea"
            placeholder="粘贴你的会议纪要、方案草稿或学习笔记…"
          />
        </div>

        <div v-if="draft.mode === 'image'" class="field-group">
          <span class="field-label">上传工作界面截图（仅存当前浏览器，绝不上传服务器）</span>
          <div class="upload-box">
            <input type="file" accept="image/*" style="font-size:12px;" @change="handleFileChange" />
            <div class="field-hint" style="margin-top:6px;">
              建议上传你平时常用的 Excel / 文档 / 系统截图（小于 3MB），按老板键即可全屏替换。
            </div>
            <p v-if="imageError" class="notice notice-err" style="margin-top:10px;text-align:left;">
              {{ imageError }}
            </p>
            <img v-if="draft.imageDataUrl" :src="draft.imageDataUrl" class="upload-preview" alt="截图预览" />
          </div>
        </div>
      </div>

      <div class="settings-foot">
        <button type="button" class="btn" @click="handleReset">恢复默认</button>
        <div style="display:flex;gap:8px;">
          <button type="button" class="btn" @click="handlePreview">预览伪装</button>
          <button type="button" class="btn btn-primary" @click="handleSave">保存配置</button>
        </div>
      </div>
    </div>
  </div>
</template>
