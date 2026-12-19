<script setup lang="ts">
import { ref, watch } from 'vue'
import { useAuth } from '~/composables/useAuth'

const { authModalOpen, authLoading, closeAuthModal, login, register } = useAuth()

const mode = ref<'login' | 'register'>('login')
const username = ref('')
const password = ref('')
const nickname = ref('')
const errorMsg = ref('')

watch(authModalOpen, (open) => {
  if (open) {
    errorMsg.value = ''
    password.value = ''
  }
})

async function handleSubmit() {
  errorMsg.value = ''
  if (!username.value.trim() || !password.value) {
    errorMsg.value = '请输入用户名和密码。'
    return
  }
  const res = mode.value === 'login'
    ? await login(username.value, password.value)
    : await register(username.value, password.value, nickname.value)
  if (!res.ok) {
    errorMsg.value = res.message
  }
}

function handleBackdrop(e: MouseEvent) {
  if (e.target === e.currentTarget) closeAuthModal()
}
</script>

<template>
  <div
    v-if="authModalOpen"
    class="modal-backdrop"
    role="dialog"
    aria-modal="true"
    aria-label="账号登录"
    @click="handleBackdrop"
  >
    <div class="settings-shell" style="max-width:420px;">
      <div class="settings-head">
        <h2>{{ mode === 'login' ? '登录摸鱼小栈' : '注册新账号' }}</h2>
        <button type="button" class="btn btn-icon" aria-label="关闭" @click="closeAuthModal">
          <svg class="icon" viewBox="0 0 24 24" aria-hidden="true">
            <path d="M18 6 6 18M6 6l12 12" />
          </svg>
        </button>
      </div>

      <form class="settings-body" @submit.prevent="handleSubmit">
        <div class="preset-row" style="grid-template-columns:1fr 1fr;">
          <button
            type="button"
            class="preset-btn"
            :class="{ active: mode === 'login' }"
            @click="mode = 'login'; errorMsg = ''"
          >
            账号登录
          </button>
          <button
            type="button"
            class="preset-btn"
            :class="{ active: mode === 'register' }"
            @click="mode = 'register'; errorMsg = ''"
          >
            注册账号
          </button>
        </div>

        <div class="field-group">
          <label class="field-label" for="authUser">用户名</label>
          <input
            id="authUser"
            v-model="username"
            class="field-input"
            type="text"
            autocomplete="username"
            placeholder="3-32 位字母、数字、_ 或 -"
          />
        </div>

        <div v-if="mode === 'register'" class="field-group">
          <label class="field-label" for="authNick">昵称（可选）</label>
          <input
            id="authNick"
            v-model="nickname"
            class="field-input"
            type="text"
            placeholder="用于页面展示"
          />
        </div>

        <div class="field-group">
          <label class="field-label" for="authPass">密码</label>
          <input
            id="authPass"
            v-model="password"
            class="field-input"
            type="password"
            autocomplete="current-password"
            placeholder="至少 6 位"
          />
        </div>

        <p style="font-size:12px;color:var(--text-tertiary);line-height:1.5;">
          登录后自动合并本地收藏、最近游玩及老板键文本配置；私人上传的工作截图始终仅存本机浏览器。
        </p>

        <p v-if="errorMsg" class="notice notice-err">{{ errorMsg }}</p>

        <div style="display:flex;justify-content:flex-end;gap:8px;">
          <button type="button" class="btn" @click="closeAuthModal">取消</button>
          <button type="submit" class="btn btn-primary" :disabled="authLoading">
            {{ authLoading ? '提交中…' : mode === 'login' ? '登录' : '注册并登录' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>
