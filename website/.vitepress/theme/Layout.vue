<script setup lang="ts">
import DefaultTheme from 'vitepress/theme'
import { withBase } from 'vitepress'

const { Layout } = DefaultTheme
</script>

<template>
  <Layout>
    <template #not-found>
      <div class="vp-doc" style="max-width: 720px; margin: 3rem auto; padding: 0 1.5rem;">
        <h1>404 — Page Not Found</h1>
        <p>The page you are looking for may have been moved, renamed, or is temporarily unavailable.</p>

        <div class="card-box" style="margin: 2rem 0; text-align: center; padding: 2.5rem 1.5rem;">
          <div style="font-size: 3rem; margin-bottom: 1rem;">🔍</div>
          <h2 style="margin-top: 0;">Looking for something specific?</h2>
          <p style="color: var(--vp-c-text-2); max-width: 500px; margin: 0 auto 1.5rem auto;">
            Use the search button in the top navigation bar or navigate directly to one of our core sections below.
          </p>
          <div style="display: flex; justify-content: center; flex-wrap: wrap; gap: 0.75rem;">
            <a :href="withBase('/')" class="btn-primary">Return Home</a>
            <a :href="withBase('/downloads')" class="btn-secondary">Download Releases</a>
            <a :href="withBase('/docs/')" class="btn-secondary">Documentation</a>
            <a :href="withBase('/troubleshooting')" class="btn-secondary">Troubleshooting</a>
          </div>
        </div>

        <hr />

        <h2>Helpful Resources</h2>
        <ul>
          <li><strong>Latest Release:</strong> <a :href="withBase('/releases')">XDM Enhanced v1.2.0</a></li>
          <li><strong>Browser Extensions:</strong> <a :href="withBase('/extensions')">Chrome &amp; Firefox Setup</a></li>
          <li><strong>Plugin Platform:</strong> <a :href="withBase('/developer/plugins')">Plugin API v2 Specification</a></li>
          <li><strong>Report an Issue:</strong> <a href="https://github.com/jakepanlilio2000/XDM-Enhanced/issues" target="_blank" rel="noopener noreferrer">GitHub Issue Tracker</a></li>
        </ul>
      </div>
    </template>
  </Layout>
</template>
