<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { withBase } from 'vitepress'

export interface GalleryItem {
  src: string
  title: string
  caption: string
  category: string
  platform: 'desktop' | 'android' | 'extension'
  badge?: string
  metaLeft?: string
  metaRight?: string
  alt?: string
  framed?: boolean
}

export interface GalleryCategory {
  id: string
  label: string
}

const props = defineProps<{
  items: GalleryItem[]
  categories: GalleryCategory[]
  initialCategory?: string
}>()

const activeCategory = ref<string>(props.initialCategory || 'all')
const lightboxIndex = ref<number | null>(null)

const categoryCounts = computed(() => {
  const counts: Record<string, number> = { all: props.items.length }
  for (const item of props.items) {
    counts[item.category] = (counts[item.category] || 0) + 1
  }
  return counts
})

const filteredItems = computed(() => {
  if (activeCategory.value === 'all') return props.items
  return props.items.filter((item) => item.category === activeCategory.value)
})

const activeLightboxItem = computed(() => {
  if (lightboxIndex.value === null) return null
  return filteredItems.value[lightboxIndex.value] ?? null
})

function resolveUrl(path: string): string {
  if (/^(https?:)?\/\//.test(path)) return path
  return withBase(path)
}

function selectCategory(id: string) {
  activeCategory.value = id
  lightboxIndex.value = null
}

function openLightbox(index: number) {
  lightboxIndex.value = index
}

function closeLightbox() {
  lightboxIndex.value = null
}

function stepLightbox(delta: number) {
  if (lightboxIndex.value === null) return
  const total = filteredItems.value.length
  if (total === 0) return
  lightboxIndex.value = (lightboxIndex.value + delta + total) % total
}

function onKeydown(e: KeyboardEvent) {
  if (lightboxIndex.value === null) return
  if (e.key === 'Escape') {
    e.preventDefault()
    closeLightbox()
  } else if (e.key === 'ArrowRight') {
    e.preventDefault()
    stepLightbox(1)
  } else if (e.key === 'ArrowLeft') {
    e.preventDefault()
    stepLightbox(-1)
  }
}

watch(lightboxIndex, (val) => {
  if (typeof document === 'undefined') return
  document.body.style.overflow = val !== null ? 'hidden' : ''
})

onMounted(() => {
  if (typeof window !== 'undefined') {
    window.addEventListener('keydown', onKeydown)
  }
})

onBeforeUnmount(() => {
  if (typeof window !== 'undefined') {
    window.removeEventListener('keydown', onKeydown)
  }
  if (typeof document !== 'undefined') {
    document.body.style.overflow = ''
  }
})

function platformLabel(platform: GalleryItem['platform']): string {
  if (platform === 'android') return 'Android'
  if (platform === 'extension') return 'Extension'
  return 'Desktop'
}
</script>

<template>
  <div class="xdm-gallery">
    <div class="xdm-gallery-toolbar" role="tablist" aria-label="Screenshot categories">
      <button
        type="button"
        class="xdm-filter-pill"
        :class="{ active: activeCategory === 'all' }"
        :aria-pressed="activeCategory === 'all'"
        @click="selectCategory('all')"
      >
        <span>All Captures</span>
        <span class="xdm-filter-count">{{ categoryCounts.all || 0 }}</span>
      </button>

      <button
        v-for="cat in categories"
        :key="cat.id"
        type="button"
        class="xdm-filter-pill"
        :class="{ active: activeCategory === cat.id }"
        :aria-pressed="activeCategory === cat.id"
        @click="selectCategory(cat.id)"
      >
        <span>{{ cat.label }}</span>
        <span class="xdm-filter-count">{{ categoryCounts[cat.id] || 0 }}</span>
      </button>
    </div>

    <div class="xdm-gallery-summary">
      <span>
        Showing <strong>{{ filteredItems.length }}</strong> of <strong>{{ items.length }}</strong> verified runtime captures — click any screenshot to inspect full resolution.
      </span>
    </div>

    <div class="xdm-gallery-grid" :class="{ 'xdm-gallery-grid--mobile': activeCategory === 'android' }">
      <article
        v-for="(item, idx) in filteredItems"
        :key="item.src + '-' + idx"
        class="xdm-gallery-card"
        :class="[`xdm-gallery-card--${item.platform}`]"
      >
        <button
          type="button"
          class="xdm-gallery-thumb"
          :class="[`xdm-gallery-thumb--${item.platform}`]"
          :aria-label="`Inspect full resolution screenshot: ${item.title}`"
          @click="openLightbox(idx)"
        >
          <div :class="item.platform === 'android' ? 'xdm-phone-frame' : 'xdm-desktop-stage'">
            <img
              :src="resolveUrl(item.src)"
              :alt="item.alt || item.title"
              loading="lazy"
              decoding="async"
            />
          </div>
          <span class="xdm-zoom-hint" aria-hidden="true">Click to zoom</span>
        </button>

        <div class="xdm-gallery-body">
          <div class="xdm-gallery-badges">
            <span class="badge-pill badge-verified">{{ item.badge || 'Verified Runtime Capture' }}</span>
            <span
              class="xdm-platform-tag"
              :class="`xdm-platform-tag--${item.platform}`"
            >
              {{ platformLabel(item.platform) }}
            </span>
          </div>
          <h4>{{ item.title }}</h4>
          <p>{{ item.caption }}</p>
          <div class="xdm-gallery-meta">
            <span>{{ item.metaLeft || '' }}</span>
            <span>{{ item.metaRight || '' }}</span>
          </div>
        </div>
      </article>
    </div>

    <Teleport to="body">
      <div
        v-if="activeLightboxItem && lightboxIndex !== null"
        class="xdm-lightbox-backdrop"
        role="dialog"
        aria-modal="true"
        :aria-label="activeLightboxItem.title"
        @click.self="closeLightbox"
      >
        <div class="xdm-lightbox-shell">
          <header class="xdm-lightbox-header">
            <div class="xdm-lightbox-title-wrap">
              <span
                class="xdm-platform-tag"
                :class="`xdm-platform-tag--${activeLightboxItem.platform}`"
              >
                {{ platformLabel(activeLightboxItem.platform) }}
              </span>
              <strong>{{ activeLightboxItem.title }}</strong>
              <span class="xdm-lightbox-counter">
                {{ lightboxIndex + 1 }} / {{ filteredItems.length }}
              </span>
            </div>

            <div class="xdm-lightbox-actions">
              <a
                :href="resolveUrl(activeLightboxItem.src)"
                target="_blank"
                rel="noopener noreferrer"
                class="xdm-lightbox-btn"
              >
                Open Raw
              </a>
              <button
                type="button"
                class="xdm-lightbox-btn xdm-lightbox-close"
                aria-label="Close lightbox"
                @click="closeLightbox"
              >
                ✕
              </button>
            </div>
          </header>

          <div class="xdm-lightbox-stage">
            <button
              v-if="filteredItems.length > 1"
              type="button"
              class="xdm-lightbox-nav xdm-lightbox-prev"
              aria-label="Previous screenshot"
              @click="stepLightbox(-1)"
            >
              ‹
            </button>

            <img
              :src="resolveUrl(activeLightboxItem.src)"
              :alt="activeLightboxItem.alt || activeLightboxItem.title"
              class="xdm-lightbox-img"
              :class="{ 'xdm-lightbox-img--android': activeLightboxItem.platform === 'android' }"
            />

            <button
              v-if="filteredItems.length > 1"
              type="button"
              class="xdm-lightbox-nav xdm-lightbox-next"
              aria-label="Next screenshot"
              @click="stepLightbox(1)"
            >
              ›
            </button>
          </div>

          <footer class="xdm-lightbox-footer">
            <p>{{ activeLightboxItem.caption }}</p>
            <div class="xdm-lightbox-meta">
              <span v-if="activeLightboxItem.badge" class="badge-pill badge-verified">
                {{ activeLightboxItem.badge }}
              </span>
              <span v-if="activeLightboxItem.metaLeft">{{ activeLightboxItem.metaLeft }}</span>
              <span v-if="activeLightboxItem.metaRight">{{ activeLightboxItem.metaRight }}</span>
            </div>
          </footer>
        </div>
      </div>
    </Teleport>
  </div>
</template>
