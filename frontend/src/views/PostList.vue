<script setup lang="ts">
import { computed, watchEffect } from 'vue'
import { useRoute } from 'vue-router'
import { useEntries } from '@aquila-cms/client'
import { PAGE_SIZE, formatDate, parsePage, titleOf, type Post } from '../post'

const route = useRoute()
const page = computed(() => parsePage(route.query.page))

const { data, total, loading, error } = useEntries<Post>('blog-post', () => ({
  limit: PAGE_SIZE,
  offset: (page.value - 1) * PAGE_SIZE,
  sort: '-publishedAt',
}))

const hasNewer = computed(() => page.value > 1)
const hasOlder = computed(() => page.value * PAGE_SIZE < (total.value ?? 0))

watchEffect(() => {
  document.title = 'Example Site'
})
</script>

<template>
  <section v-if="error" class="notice">
    <p>Couldn't load content</p>
    <p>{{ error.detail }}</p>
  </section>
  <p v-else-if="!data">Loading…</p>
  <p v-else-if="data.length === 0 && page === 1 && !total">No published posts yet.</p>
  <section v-else-if="data.length === 0">
    <p>No posts on this page.</p>
    <p><RouterLink to="/">← Back to the first page</RouterLink></p>
  </section>
  <template v-else>
    <article v-for="entry in data" :key="entry.id" class="post-summary">
      <img
        v-if="entry.data.cover"
        :src="entry.data.cover.url"
        :alt="entry.data.cover.altText ?? ''"
      />
      <div>
        <h2><RouterLink :to="`/posts/${encodeURIComponent(entry.slug)}`">{{ titleOf(entry.data) }}</RouterLink></h2>
        <p class="date">{{ formatDate(entry.publishedAt) }}</p>
        <p v-if="entry.data.summary">{{ entry.data.summary }}</p>
      </div>
    </article>
    <nav class="paging">
      <RouterLink v-if="hasNewer" :to="{ path: '/', query: { page: page - 1 } }">← Newer</RouterLink>
      <RouterLink v-if="hasOlder" :to="{ path: '/', query: { page: page + 1 } }">Older →</RouterLink>
    </nav>
  </template>
</template>
