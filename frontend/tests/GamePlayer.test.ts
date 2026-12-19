import { defineComponent } from 'vue'
import { mount } from '@vue/test-utils'
import { beforeEach, describe, expect, it } from 'vitest'
import GamePlayer from '~/components/GamePlayer.vue'
import { __resetBossKeyForTest, useBossKey } from '~/composables/useBossKey'
import type { GameItem } from '~/types/game'

const ClientOnlyStub = defineComponent({
  setup(_, { slots }) {
    return () => slots.default?.()
  },
})

const NuxtLinkStub = defineComponent({
  props: ['to'],
  template: '<a :href="to"><slot /></a>',
})

const mockGame: GameItem = {
  slug: 'life-restart',
  name: '人生重开模拟器',
  category: '文字模拟',
  tags: ['抽卡'],
  description: '抽天赋、配属性。',
  entryUrl: '/play/life-restart/index.html',
  coverUrl: null,
  orientation: 'portrait',
  mobileReady: true,
  playersMode: '单人',
  author: 'VickScarlet',
  sourceUrl: 'https://github.com/VickScarlet/lifeRestart',
  license: 'MIT',
  licenseStatus: 'permissive',
  status: 'published',
  repoStars: 1000,
  repoUpdatedAt: null,
  sortOrder: 10,
}

describe('GamePlayer', () => {
  beforeEach(() => {
    __resetBossKeyForTest()
  })

  it('renders sandboxed iframe with portrait class and destroys it on boss key', async () => {
    const wrapper = mount(GamePlayer, {
      props: { game: mockGame, mode: 'modal', bundleReady: true },
      global: {
        stubs: { ClientOnly: ClientOnlyStub, NuxtLink: NuxtLinkStub },
      },
    })

    const iframe = wrapper.find('iframe')
    expect(iframe.exists()).toBe(true)
    expect(iframe.attributes('src')).toBe('/play/life-restart/index.html')
    expect(iframe.attributes('sandbox')).toBe(
      'allow-scripts allow-same-origin allow-pointer-lock allow-modals allow-forms',
    )
    expect(iframe.attributes('allow')).toBe('fullscreen; autoplay')
    expect(wrapper.find('.player-stage').classes()).toContain('portrait')

    // Trigger boss key -> modal and iframe must unmount
    useBossKey().setBossMode(true)
    await wrapper.vm.$nextTick()
    expect(wrapper.find('iframe').exists()).toBe(false)
  })

  it('toggles portrait mode and reloads iframe on restart click', async () => {
    const wrapper = mount(GamePlayer, {
      props: { game: mockGame, mode: 'inline', bundleReady: true },
      global: {
        stubs: { ClientOnly: ClientOnlyStub, NuxtLink: NuxtLinkStub },
      },
    })

    const firstIframeEl = wrapper.find('iframe').element
    await wrapper.find('button[title="重新开始"]').trigger('click')
    expect(wrapper.find('iframe').element).not.toBe(firstIframeEl)

    expect(wrapper.find('.player-stage').classes()).toContain('portrait')
    await wrapper.find('button[title="切换宽屏显示"]').trigger('click')
    expect(wrapper.find('.player-stage').classes()).not.toContain('portrait')
  })

  it('shows fallback panel instead of broken iframe when bundle is not ready', () => {
    const wrapper = mount(GamePlayer, {
      props: { game: mockGame, mode: 'modal', bundleReady: false },
      global: {
        stubs: { ClientOnly: ClientOnlyStub, NuxtLink: NuxtLinkStub },
      },
    })

    expect(wrapper.find('iframe').exists()).toBe(false)
    expect(wrapper.find('.player-fallback').text()).toContain('./scripts/build-subgames.sh life-restart')
  })
})
