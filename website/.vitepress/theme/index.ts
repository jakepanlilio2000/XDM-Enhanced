import type { Theme } from 'vitepress'
import DefaultTheme from 'vitepress/theme'
import Layout from './Layout.vue'
import AppLink from './AppLink.vue'
import ScreenshotGallery from './ScreenshotGallery.vue'
import './custom.css'

export default {
  extends: DefaultTheme,
  Layout,
  enhanceApp({ app }) {
    app.component('AppLink', AppLink)
    app.component('ScreenshotGallery', ScreenshotGallery)
  }
} satisfies Theme

