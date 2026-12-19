<script setup lang="ts">
import { computed } from 'vue'
import type { GameItem } from '~/types/game'
import { getLicenseBadgeClass } from '~/utils/gameFilter'

const props = defineProps<{
  game: GameItem
  index: number
  isFavorite: boolean
  bundleReady: boolean
}>()

const emit = defineEmits<{
  play: [slug: string]
  toggleFav: [slug: string]
}>()

const displayIndex = computed(() => String(props.index + 1).padStart(2, '0'))
const licenseClass = computed(() => getLicenseBadgeClass(props.game.licenseStatus))
</script>

<template>
  <article class="card">
    <div class="card-art" @click="emit('play', game.slug)">
      <span class="art-index mono">{{ displayIndex }}</span>
      <button
        type="button"
        class="fav-btn"
        :class="{ active: isFavorite }"
        :title="isFavorite ? '取消收藏' : '收藏'"
        :aria-label="isFavorite ? '取消收藏' : '收藏'"
        @click.stop="emit('toggleFav', game.slug)"
      >
        <svg class="icon" style="width:15px;height:15px;" viewBox="0 0 24 24" aria-hidden="true">
          <polygon points="12 3 14.9 8.9 21.5 9.8 16.7 14.4 17.8 21 12 17.8 6.2 21 7.3 14.4 2.5 9.8 9.1 8.9 12 3" />
        </svg>
      </button>

      <img
        v-if="game.coverUrl"
        :src="game.coverUrl"
        :alt="game.name"
        class="cover-img"
        loading="lazy"
      />
      <GameArtwork v-else :slug="game.slug" />

      <span class="demo-dot" :class="{ 'is-pending': !bundleReady }">
        {{ bundleReady ? '可即点即玩' : '待构建产物' }}
      </span>
    </div>

    <div class="card-body">
      <div class="card-head">
        <h3 class="card-title" @click="emit('play', game.slug)">{{ game.name }}</h3>
        <span class="card-cat">{{ game.category }}</span>
      </div>
      <p class="card-desc">{{ game.description }}</p>

      <div class="card-foot">
        <div class="card-license">
          <span class="lic-pill" :class="licenseClass">{{ game.license }}</span>
          <span>{{ game.playersMode }}</span>
        </div>

        <div class="card-actions">
          <NuxtLink :to="`/games/${game.slug}`" class="detail-link">详情</NuxtLink>
          <button
            type="button"
            class="play-link"
            :class="{ 'is-demo': bundleReady }"
            @click="emit('play', game.slug)"
          >
            {{ bundleReady ? '开始玩' : '查看' }}
            <svg class="icon" style="width:14px;height:14px;" viewBox="0 0 24 24" aria-hidden="true">
              <path d="M5 12h14" />
              <path d="m13 6 6 6-6 6" />
            </svg>
          </button>
        </div>
      </div>
    </div>
  </article>
</template>
