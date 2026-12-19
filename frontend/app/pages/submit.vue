<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { CATEGORIES, isValidHttpsUrl } from '~/utils/gameFilter'
import { useGameStore } from '~/composables/useGameStore'
import type { ActionReceipt } from '~/types/game'

const { submitGame } = useGameStore()

const categoryOptions = CATEGORIES.filter(c => c !== '全部')

const form = reactive({
  name: '',
  sourceUrl: '',
  category: categoryOptions[0] || '文字模拟',
  license: 'MIT',
  note: '',
})

const errorMsg = ref('')
const submitting = ref(false)
const receipt = ref<ActionReceipt | null>(null)
const copied = ref(false)

const sourceSnippet = computed(() => {
  const repoMatch = form.sourceUrl.trim().match(/^https:\/\/github\.com\/([^/]+\/[^/]+?)(?:\.git|\/)?$/)
  const repo = repoMatch?.[1] || 'owner/repo'
  const slug = repo.split('/')[1]?.toLowerCase().replace(/[^a-z0-9-]+/g, '-') || 'new-game'
  return JSON.stringify(
    {
      slug,
      repo,
      name: form.name.trim() || '示例小游戏',
      category: form.category,
      tags: [],
      orientation: 'portrait',
      mobileReady: true,
      playersMode: '单人',
      licenseStatus: /mit|apache|bsd/i.test(form.license) ? 'permissive' : 'pending',
      description: form.note.trim() || '一句话介绍这款游戏',
      sortOrder: 110,
    },
    null,
    2,
  )
})

async function handleSubmit() {
  errorMsg.value = ''
  receipt.value = null
  if (!form.name.trim()) {
    errorMsg.value = '请填写游戏名称。'
    return
  }
  if (!isValidHttpsUrl(form.sourceUrl)) {
    errorMsg.value = '仓库地址必须是以 https:// 开头的有效网址。'
    return
  }

  submitting.value = true
  try {
    const res = await submitGame({
      name: form.name.trim(),
      sourceUrl: form.sourceUrl.trim(),
      category: form.category,
      license: form.license.trim() || '待确认',
      note: form.note.trim(),
    })
    receipt.value = res
    if (!res.ok) {
      errorMsg.value = res.message
    }
  } finally {
    submitting.value = false
  }
}

async function copySnippet() {
  try {
    await navigator.clipboard.writeText(sourceSnippet.value)
    copied.value = true
    setTimeout(() => {
      copied.value = false
    }, 1800)
  } catch {
    copied.value = false
  }
}

useSeoMeta({
  title: '投稿开源小游戏',
  description: '欢迎推荐协议清晰、免后端纯前端可玩的中文开源网页小游戏。',
})
</script>

<template>
  <div class="page-section" style="max-width:720px;margin:0 auto;">
    <NuxtLink to="/" class="breadcrumb">
      <svg class="icon" style="width:14px;height:14px;" viewBox="0 0 24 24" aria-hidden="true">
        <path d="M19 12H5" />
        <path d="m12 19-7-7 7-7" />
      </svg>
      返回游戏大厅
    </NuxtLink>

    <div class="panel-card">
      <h1 style="font-size:22px;font-weight:700;margin-bottom:6px;">投稿开源小游戏</h1>
      <p style="margin-bottom:20px;">
        摸鱼小栈优先收录 <strong>MIT / Apache-2.0 / BSD</strong> 或明确允许署名的纯前端网页小游戏。未标明开源协议的项目会先记录为待确认状态，获得作者许可后再公开上线。
      </p>

      <form class="form-stack" @submit.prevent="handleSubmit">
        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="submitName">游戏名称 *</label>
            <input id="submitName" v-model="form.name" class="field-input" type="text" placeholder="例如：2048 摸鱼版" />
          </div>
          <div class="field-group">
            <label class="field-label" for="submitCategory">所属分类</label>
            <select id="submitCategory" v-model="form.category" class="field-select">
              <option v-for="cat in categoryOptions" :key="cat" :value="cat">{{ cat }}</option>
            </select>
          </div>
        </div>

        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="submitRepo">上游仓库地址（仅限 https://） *</label>
            <input id="submitRepo" v-model="form.sourceUrl" class="field-input" type="url" placeholder="https://github.com/owner/repo" />
          </div>
          <div class="field-group">
            <label class="field-label" for="submitLicense">开源协议</label>
            <input id="submitLicense" v-model="form.license" class="field-input" type="text" placeholder="MIT / Apache-2.0 / 待确认" />
          </div>
        </div>

        <div class="field-group">
          <label class="field-label" for="submitNote">推荐理由 / 一句话简介</label>
          <textarea
            id="submitNote"
            v-model="form.note"
            class="field-textarea"
            style="min-height:96px;"
            placeholder="介绍一下核心玩法、是否支持手机触控、有没有特殊构建说明…"
          />
        </div>

        <p v-if="errorMsg" class="notice notice-err">{{ errorMsg }}</p>

        <div style="display:flex;justify-content:flex-end;">
          <button type="submit" class="btn btn-primary" :disabled="submitting">
            {{ submitting ? '提交中…' : '提交投稿' }}
          </button>
        </div>
      </form>

      <div v-if="receipt && receipt.ok" style="margin-top:20px;display:flex;flex-direction:column;gap:12px;">
        <p class="notice notice-ok">{{ receipt.message }}</p>
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <span class="field-label">可合入 <code>scripts/sources.json</code> 的配置片段</span>
          <button type="button" class="btn" style="height:28px;font-size:12px;" @click="copySnippet">
            {{ copied ? '已复制' : '复制 JSON' }}
          </button>
        </div>
        <pre class="code-snippet mono">{{ sourceSnippet }}</pre>
      </div>
    </div>
  </div>
</template>
