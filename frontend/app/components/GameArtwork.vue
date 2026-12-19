<script setup lang="ts">
defineProps<{
  slug: string
}>()
</script>

<template>
  <svg
    v-if="slug === 'life-restart'"
    class="artwork"
    viewBox="0 0 280 148"
    fill="none"
    aria-hidden="true"
  >
    <path d="M54 96 C95 96, 108 50, 152 50 C188 50, 200 72, 232 42" stroke="var(--art-ink)" stroke-width="2" />
    <path d="M54 96 C102 96, 124 112, 168 96 C194 86, 206 102, 226 102" stroke="var(--art-muted)" stroke-width="1.5" stroke-dasharray="4 4" />
    <circle cx="54" cy="96" r="5" fill="var(--art-ink)" />
    <circle cx="152" cy="50" r="4" fill="var(--surface)" stroke="var(--art-ink)" stroke-width="2" />
    <circle cx="232" cy="42" r="6" fill="var(--accent)" />
    <circle cx="168" cy="96" r="3.5" fill="var(--art-muted)" />
    <circle cx="226" cy="102" r="3.5" fill="var(--art-muted)" />
  </svg>

  <svg
    v-else-if="slug === 'handle'"
    class="artwork"
    viewBox="0 0 280 148"
    fill="none"
    aria-hidden="true"
  >
    <rect x="64" y="54" width="34" height="38" rx="4" stroke="var(--art-muted)" stroke-width="1.5" fill="var(--surface)" />
    <rect x="104" y="54" width="34" height="38" rx="4" stroke="var(--accent)" stroke-width="1.8" fill="var(--accent-soft)" />
    <rect x="144" y="54" width="34" height="38" rx="4" stroke="var(--art-ink)" stroke-width="1.5" fill="var(--surface)" />
    <rect x="184" y="54" width="34" height="38" rx="4" stroke="var(--ok)" stroke-width="1.8" fill="var(--ok-soft)" />
    <text x="81" y="79" text-anchor="middle" font-size="16" font-weight="600" fill="var(--art-ink)">一</text>
    <text x="121" y="79" text-anchor="middle" font-size="16" font-weight="600" fill="var(--accent)">心</text>
    <text x="161" y="79" text-anchor="middle" font-size="16" font-weight="600" fill="var(--art-ink)">一</text>
    <text x="201" y="79" text-anchor="middle" font-size="16" font-weight="600" fill="var(--ok)">意</text>
    <path d="M72 44h18M112 44h18M152 44h18M192 44h18" stroke="var(--art-muted)" stroke-width="1.5" stroke-linecap="round" />
  </svg>

  <svg
    v-else-if="slug === 'gobang'"
    class="artwork"
    viewBox="0 0 280 148"
    fill="none"
    aria-hidden="true"
  >
    <g stroke="var(--art-muted)" stroke-width="1">
      <path d="M90 36v76M115 36v76M140 36v76M165 36v76M190 36v76" />
      <path d="M78 48h124M78 73h124M78 98h124" />
    </g>
    <circle cx="115" cy="73" r="9" fill="var(--art-ink)" />
    <circle cx="140" cy="73" r="9" fill="var(--art-ink)" />
    <circle cx="165" cy="73" r="9" fill="var(--accent)" />
    <circle cx="140" cy="48" r="9" fill="var(--surface)" stroke="var(--art-ink)" stroke-width="1.5" />
    <circle cx="165" cy="98" r="9" fill="var(--surface)" stroke="var(--art-ink)" stroke-width="1.5" />
  </svg>

  <svg
    v-else-if="slug === 'chinese-chess'"
    class="artwork"
    viewBox="0 0 280 148"
    fill="none"
    aria-hidden="true"
  >
    <circle cx="140" cy="74" r="36" fill="var(--surface)" stroke="var(--accent)" stroke-width="2.2" />
    <circle cx="140" cy="74" r="30" stroke="var(--accent)" stroke-width="1" stroke-dasharray="2 2" />
    <text x="140" y="84" text-anchor="middle" font-size="28" font-weight="700" fill="var(--accent)">帥</text>
    <path d="M74 74h22M184 74h22" stroke="var(--art-muted)" stroke-width="1.5" />
  </svg>

  <svg
    v-else-if="slug === 'react-tetris'"
    class="artwork"
    viewBox="0 0 280 148"
    fill="none"
    aria-hidden="true"
  >
    <g stroke="var(--art-bg)" stroke-width="2">
      <rect x="108" y="42" width="22" height="22" rx="3" fill="var(--art-ink)" />
      <rect x="130" y="42" width="22" height="22" rx="3" fill="var(--art-ink)" />
      <rect x="152" y="42" width="22" height="22" rx="3" fill="var(--art-ink)" />
      <rect x="130" y="64" width="22" height="22" rx="3" fill="var(--accent)" />
      <rect x="86" y="86" width="22" height="22" rx="3" fill="var(--art-muted)" />
      <rect x="108" y="86" width="22" height="22" rx="3" fill="var(--art-muted)" />
      <rect x="130" y="86" width="22" height="22" rx="3" fill="var(--art-muted)" />
      <rect x="152" y="86" width="22" height="22" rx="3" fill="var(--art-ink)" opacity="0.28" />
      <rect x="174" y="86" width="22" height="22" rx="3" fill="var(--art-muted)" />
    </g>
  </svg>

  <svg
    v-else-if="slug === 'vue-xiuxiangame'"
    class="artwork"
    viewBox="0 0 280 148"
    fill="none"
    aria-hidden="true"
  >
    <path d="M68 106 L112 58 L138 82 L166 42 L212 106 Z" stroke="var(--art-ink)" stroke-width="1.6" fill="var(--surface)" />
    <path d="M166 42 L179 62 L164 60 L156 68 Z" fill="var(--accent)" opacity="0.88" />
    <path d="M56 106h168" stroke="var(--art-muted)" stroke-width="1.5" />
    <circle cx="96" cy="40" r="8" stroke="var(--art-muted)" stroke-width="1.5" />
  </svg>

  <svg
    v-else-if="slug === 'yulegeyu'"
    class="artwork"
    viewBox="0 0 280 148"
    fill="none"
    aria-hidden="true"
  >
    <rect x="102" y="54" width="44" height="48" rx="6" fill="var(--surface)" stroke="var(--art-muted)" stroke-width="1.5" />
    <rect x="118" y="44" width="44" height="48" rx="6" fill="var(--surface)" stroke="var(--art-ink)" stroke-width="1.5" />
    <rect x="134" y="34" width="44" height="48" rx="6" fill="var(--surface)" stroke="var(--accent)" stroke-width="1.8" />
    <path d="M148 58h16M156 50v16" stroke="var(--accent)" stroke-width="2" stroke-linecap="round" />
  </svg>

  <svg
    v-else-if="slug === 'daxigua'"
    class="artwork"
    viewBox="0 0 280 148"
    fill="none"
    aria-hidden="true"
  >
    <circle cx="106" cy="88" r="14" stroke="var(--art-muted)" stroke-width="1.6" fill="var(--surface)" />
    <circle cx="136" cy="80" r="22" stroke="var(--art-ink)" stroke-width="1.6" fill="var(--surface)" />
    <circle cx="176" cy="68" r="30" stroke="var(--accent)" stroke-width="2" fill="var(--accent-soft)" />
    <path d="M164 68c4 5 20 5 24 0" stroke="var(--accent)" stroke-width="1.6" stroke-linecap="round" />
  </svg>

  <svg
    v-else-if="slug === 'chinese-chess-pro'"
    class="artwork"
    viewBox="0 0 280 148"
    fill="none"
    aria-hidden="true"
  >
    <rect x="86" y="32" width="108" height="84" rx="4" stroke="var(--art-ink)" stroke-width="1.6" fill="var(--surface)" />
    <path d="M86 74h108" stroke="var(--art-muted)" stroke-width="1.2" />
    <path d="M113 32v84M140 32v84M167 32v84" stroke="var(--art-muted)" stroke-width="1" />
    <path d="M122 32l36 32M158 32l-36 32" stroke="var(--art-muted)" stroke-width="1" stroke-dasharray="3 3" />
    <circle cx="140" cy="54" r="10" fill="var(--accent)" />
    <circle cx="113" cy="92" r="10" fill="var(--art-ink)" />
  </svg>

  <svg
    v-else-if="slug === 'ddz-vue'"
    class="artwork"
    viewBox="0 0 280 148"
    fill="none"
    aria-hidden="true"
  >
    <rect x="98" y="42" width="44" height="62" rx="5" transform="rotate(-12 120 73)" fill="var(--surface)" stroke="var(--art-muted)" stroke-width="1.5" />
    <rect x="118" y="40" width="44" height="62" rx="5" fill="var(--surface)" stroke="var(--art-ink)" stroke-width="1.6" />
    <rect x="138" y="42" width="44" height="62" rx="5" transform="rotate(12 160 73)" fill="var(--surface)" stroke="var(--accent)" stroke-width="1.8" />
    <text x="160" y="79" text-anchor="middle" font-size="16" font-weight="700" fill="var(--accent)" transform="rotate(12 160 73)">A</text>
  </svg>

  <svg
    v-else
    class="artwork"
    viewBox="0 0 280 148"
    fill="none"
    aria-hidden="true"
  >
    <rect x="108" y="42" width="64" height="64" rx="12" fill="var(--surface)" stroke="var(--art-ink)" stroke-width="1.6" />
    <circle cx="140" cy="74" r="14" stroke="var(--accent)" stroke-width="2" fill="var(--accent-soft)" />
  </svg>
</template>
