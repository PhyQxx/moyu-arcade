<script setup lang="ts">
import { computed } from 'vue'
import { useBossKey } from '~/composables/useBossKey'

const { isOpen, config, hotkeyLabel, setBossMode, openSettings } = useBossKey()

const isImageFull = computed(() => config.value.mode === 'image' && Boolean(config.value.imageDataUrl))
const headers = computed(() =>
  config.value.tableHeaders?.length ? config.value.tableHeaders : ['模块', '事项', '状态', '目标节点'],
)
const rows = computed(() => config.value.tableRows || [])

function handleEdit() {
  setBossMode(false)
  openSettings()
}
</script>

<template>
  <div v-if="isOpen" class="boss-overlay" :class="{ 'image-full': isImageFull }" role="region" aria-label="工作文档伪装界面">
    <div class="boss-wrap">
      <div v-if="isImageFull" class="boss-image-wrap">
        <img :src="config.imageDataUrl" alt="工作界面" />
        <button type="button" class="boss-image-exit" @click="setBossMode(false)">
          退出 ({{ hotkeyLabel }})
        </button>
      </div>

      <template v-else>
        <div class="boss-header">
          <div>
            <h2 @click="setBossMode(false)">{{ config.heading || '工作文档' }}</h2>
            <p>{{ config.subtitle }}</p>
          </div>
          <div style="display:flex;gap:8px;">
            <button type="button" class="boss-btn subtle" @click="handleEdit">编辑伪装</button>
            <button type="button" class="boss-btn" @click="setBossMode(false)">返回</button>
          </div>
        </div>

        <div v-if="config.mode === 'doc'" class="boss-doc">{{ config.docContent }}</div>

        <table v-else class="boss-table">
          <thead>
            <tr>
              <th v-for="(header, idx) in headers" :key="idx">{{ header }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(row, rIdx) in rows" :key="rIdx">
              <td>{{ row[0] || '' }}</td>
              <td>{{ row[1] || '' }}</td>
              <td><span class="boss-tag">{{ row[2] || '' }}</span></td>
              <td>{{ row[3] || '' }}</td>
            </tr>
          </tbody>
        </table>
      </template>
    </div>
  </div>
</template>
