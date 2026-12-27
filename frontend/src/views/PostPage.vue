<script setup lang="ts">
import { computed, watchEffect } from 'vue'
import { useRoute } from 'vue-router'
import { useEntry } from '@aquila/cms-client'
import { formatDate, titleOf, type Post } from '../post'

const route = useRoute()
const slug = computed(() => route.params.slug as string | undefined)

const { data, error } = useEntry<Post>('blog-post', () => slug.value)

watchEffect(() => {
  document.title = data.value ? titleOf(data.value.data) : 'Example Site'
})
</script>

<template>
  <RouterLink to="/">← All posts</RouterLink>
  <section v-if="error && error.status === 404" class="notice">
    <p>Post not found</p>
  </section>
  <section v-else-if="error" class="notice">
    <p>Couldn't load content</p>
    <p>{{ error.detail }}</p>
  </section>
  <p v-else-if="!data">Loading…</p>
  <article v-else>
    <h1>{{ titleOf(data.data) }}</h1>
    <p class="date">{{ formatDate(data.publishedAt) }}</p>
    <img
      v-if="data.data.cover"
      :src="data.data.cover.url"
      :alt="data.data.cover.altText ?? ''"
      :width="data.data.cover.width ?? undefined"
      :height="data.data.cover.height ?? undefined"
    />
    <!-- The server has already sanitised rich text, so rendering it as HTML is safe. -->
    <div class="post-body" v-html="data.data.body ?? ''"></div>
  </article>
</template>
