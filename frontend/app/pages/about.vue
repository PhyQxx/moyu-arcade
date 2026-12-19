<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { getLicenseBadgeClass } from '~/utils/gameFilter'
import { useGameStore } from '~/composables/useGameStore'
import type { ActionReceipt, ReportType } from '~/types/game'

const route = useRoute()
const { publishedGames, reportGame } = useGameStore()

const reportForm = reactive({
  gameSlug: '',
  type: 'broken' as ReportType,
  content: '',
  contact: '',
})

const errorMsg = ref('')
const submitting = ref(false)
const receipt = ref<ActionReceipt | null>(null)

onMounted(() => {
  const preselected = route.query.game
  if (typeof preselected === 'string') {
    reportForm.gameSlug = preselected
  }
})

async function handleReportSubmit() {
  errorMsg.value = ''
  receipt.value = null
  if (!reportForm.content.trim()) {
    errorMsg.value = '请简要描述遇到的问题或需要处理的事项。'
    return
  }

  submitting.value = true
  try {
    const res = await reportGame({
      gameSlug: reportForm.gameSlug || undefined,
      type: reportForm.type,
      content: reportForm.content.trim(),
      contact: reportForm.contact.trim() || undefined,
    })
    receipt.value = res
    if (res.ok) {
      reportForm.content = ''
      reportForm.contact = ''
    } else {
      errorMsg.value = res.message
    }
  } finally {
    submitting.value = false
  }
}

useSeoMeta({
  title: '开源致谢与协议说明',
  description: '查看摸鱼小栈收录游戏的开源协议清单、原作者署名信息，以及报错与版权下架反馈入口。',
})
</script>

<template>
  <div class="page-section" style="display:flex;flex-direction:column;gap:24px;">
    <div>
      <NuxtLink to="/" class="breadcrumb">
        <svg class="icon" style="width:14px;height:14px;" viewBox="0 0 24 24" aria-hidden="true">
          <path d="M19 12H5" />
          <path d="m12 19-7-7 7-7" />
        </svg>
        返回游戏大厅
      </NuxtLink>
      <h1 style="font-size:26px;font-weight:700;letter-spacing:-0.02em;margin-bottom:8px;">关于摸鱼小栈</h1>
      <p style="font-size:14px;color:var(--text-secondary);max-width:680px;">
        摸鱼小栈是一个面向国内玩家的中文开源网页小游戏汇总大厅，主打「免安装、即点即玩、移动端友好、协议透明」。所有游戏均以独立 <code>iframe</code> 沙箱运行，保留原作者署名与开源仓库入口。
      </p>
    </div>

    <div class="detail-meta-grid" style="margin-top:0;">
      <div class="panel-card">
        <h2>协议分级原则</h2>
        <p>
          公网大厅仅默认公开 <strong>MIT / Apache-2.0 / BSD</strong> 宽松协议以及明确要求署名的开源作品。对于上游仓库未标明协议（<code>pending</code>）的项目，仅作为草稿留档，获得作者授权许可后再上线。
        </p>
      </div>
      <div class="panel-card">
        <h2>隐私与本地存储</h2>
        <p>
          未登录状态下，收藏、最近游玩、主题偏好与老板键配置全部保存在浏览器本地 <code>localStorage</code>。您自行上传的老板键工作截图<strong>仅存本机浏览器，永不上传服务器</strong>。
        </p>
      </div>
    </div>

    <div class="panel-card">
      <h2>已上线游戏开源致谢清单</h2>
      <p style="margin-bottom:14px;">衷心感谢以下开源作者与维护者贡献的优质作品：</p>
      <div class="data-table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>游戏名称</th>
              <th>作者</th>
              <th>协议</th>
              <th>上游仓库</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="game in publishedGames" :key="game.slug">
              <td>
                <NuxtLink :to="`/games/${game.slug}`">{{ game.name }}</NuxtLink>
              </td>
              <td>{{ game.author }}</td>
              <td>
                <span class="lic-pill" :class="getLicenseBadgeClass(game.licenseStatus)">
                  {{ game.license }}
                </span>
              </td>
              <td>
                <a :href="game.sourceUrl" target="_blank" rel="noopener noreferrer">
                  {{ game.sourceUrl.replace(/^https?:\/\/github\.com\//, '') }}
                </a>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div id="report" class="panel-card">
      <h2>问题报错 / 版权移除反馈</h2>
      <p style="margin-bottom:16px;">
        若发现某款游戏白屏、手机触控异常，或您是原作者希望修改署名/下架作品，请在此提交。版权请求我们会在收到后第一时间响应下线。
      </p>

      <form class="form-stack" @submit.prevent="handleReportSubmit">
        <div class="field-row-2">
          <div class="field-group">
            <label class="field-label" for="reportGame">关联游戏（可选）</label>
            <select id="reportGame" v-model="reportForm.gameSlug" class="field-select">
              <option value="">站点整体 / 其他</option>
              <option v-for="game in publishedGames" :key="game.slug" :value="game.slug">
                {{ game.name }}
              </option>
            </select>
          </div>

          <div class="field-group">
            <label class="field-label" for="reportType">反馈类型</label>
            <select id="reportType" v-model="reportForm.type" class="field-select">
              <option value="broken">白屏 / 无法启动</option>
              <option value="mobile">手机端显示或触控异常</option>
              <option value="copyright">版权 / 署名 / 下架请求</option>
              <option value="other">其他建议</option>
            </select>
          </div>
        </div>

        <div class="field-group">
          <label class="field-label" for="reportContent">详细说明 *</label>
          <textarea
            id="reportContent"
            v-model="reportForm.content"
            class="field-textarea"
            style="min-height:100px;"
            placeholder="请描述出现问题的浏览器/设备，或版权核验说明…"
          />
        </div>

        <div class="field-group">
          <label class="field-label" for="reportContact">联系方式（可选）</label>
          <input
            id="reportContact"
            v-model="reportForm.contact"
            class="field-input"
            type="text"
            placeholder="邮箱或 GitHub 账号，便于回复处理结果"
          />
        </div>

        <p v-if="errorMsg" class="notice notice-err">{{ errorMsg }}</p>
        <p v-if="receipt && receipt.ok" class="notice notice-ok">{{ receipt.message }}</p>

        <div style="display:flex;justify-content:flex-end;">
          <button type="submit" class="btn btn-primary" :disabled="submitting">
            {{ submitting ? '提交中…' : '提交反馈' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>
