<script setup lang="ts">
import { CATEGORIES } from '~/utils/gameFilter'

defineProps<{
  category: string
  mobileOnly: boolean
  permissiveOnly: boolean
}>()

const emit = defineEmits<{
  'update:category': [value: string]
  'update:mobileOnly': [value: boolean]
  'update:permissiveOnly': [value: boolean]
}>()
</script>

<template>
  <section class="filter-bar">
    <div class="tabs" role="tablist" aria-label="游戏分类">
      <button
        v-for="cat in CATEGORIES"
        :key="cat"
        type="button"
        class="tab"
        :class="{ active: category === cat }"
        role="tab"
        :aria-selected="category === cat"
        @click="emit('update:category', cat)"
      >
        {{ cat }}
      </button>
    </div>

    <div class="toggles">
      <label class="toggle">
        <input
          type="checkbox"
          :checked="mobileOnly"
          @change="emit('update:mobileOnly', ($event.target as HTMLInputElement).checked)"
        />
        适配手机
      </label>
      <label class="toggle">
        <input
          type="checkbox"
          :checked="permissiveOnly"
          @change="emit('update:permissiveOnly', ($event.target as HTMLInputElement).checked)"
        />
        仅看 MIT / Apache
      </label>
    </div>
  </section>
</template>
