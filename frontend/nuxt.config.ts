import gamesData from './app/data/games.json'

const publishedGameRoutes = (gamesData as Array<{ slug: string; status: string }>)
  .filter(game => game.status === 'published')
  .map(game => `/games/${game.slug}`)

const siteUrl = process.env.NUXT_PUBLIC_SITE_URL || 'https://moyu-arcade.example.com'

export default defineNuxtConfig({
  compatibilityDate: '2025-07-01',
  devtools: { enabled: false },

  modules: ['@nuxtjs/seo', '@vite-pwa/nuxt'],

  css: ['~/assets/css/main.css'],

  site: {
    url: siteUrl,
    name: '摸鱼小栈 · MoyuArcade',
    description: '面向国内玩家的开源网页小游戏汇总平台，免安装、即点即玩、移动端友好、协议透明。',
    defaultLocale: 'zh-CN',
  },

  ogImage: { enabled: false },
  linkChecker: { enabled: false },

  robots: {
    groups: [
      {
        userAgent: ['*'],
        allow: ['/'],
        disallow: ['/admin'],
      },
    ],
  },

  sitemap: {
    urls: ['/', '/about', '/submit', ...publishedGameRoutes],
  },

  pwa: {
    registerType: 'autoUpdate',
    manifest: {
      name: '摸鱼小栈 · MoyuArcade',
      short_name: '摸鱼小栈',
      description: '面向国内玩家的开源网页小游戏汇总平台，免安装、即点即玩、协议透明。',
      lang: 'zh-CN',
      theme_color: '#f6f4ef',
      background_color: '#f6f4ef',
      display: 'standalone',
      start_url: '/',
      icons: [
        {
          src: '/icon.svg',
          sizes: 'any',
          type: 'image/svg+xml',
          purpose: 'any maskable',
        },
      ],
    },
    workbox: {
      globPatterns: ['**/*.{js,css,html,svg,png,webp,ico}'],
      globIgnores: ['play/**'],
      navigateFallback: '/',
      navigateFallbackDenylist: [/^\/api\//, /^\/play\//],
    },
    devOptions: {
      enabled: false,
    },
  },

  app: {
    head: {
      htmlAttrs: { lang: 'zh-CN' },
      title: '摸鱼小栈 · MoyuArcade',
      meta: [
        { charset: 'utf-8' },
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'theme-color', content: '#f6f4ef' },
      ],
      link: [
        { rel: 'icon', type: 'image/svg+xml', href: '/icon.svg' },
      ],
      script: [
        {
          innerHTML: "(function(){try{var t=localStorage.getItem('moyu_arcade_theme');if(t==='dark'||t==='light'){document.documentElement.setAttribute('data-theme',t);}else{document.documentElement.setAttribute('data-theme','light');}}catch(e){document.documentElement.setAttribute('data-theme','light');}})();",
          tagPosition: 'head',
        },
      ],
    },
  },

  runtimeConfig: {
    public: {
      apiBase: process.env.NUXT_PUBLIC_API_BASE || '',
      siteUrl,
    },
  },

  nitro: {
    prerender: {
      crawlLinks: true,
      routes: ['/', '/about', '/submit', ...publishedGameRoutes],
      ignore: ['/play'],
    },
  },
})
