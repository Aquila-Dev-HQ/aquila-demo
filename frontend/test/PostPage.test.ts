import { beforeEach, describe, expect, it, vi } from 'vitest'
import { ref } from 'vue'
import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'

const mocks = vi.hoisted(() => ({ useEntry: vi.fn() }))
vi.mock('@aquila-cms/client', () => ({ useEntry: mocks.useEntry }))

import PostPage from '../src/views/PostPage.vue'

const state = {
  data: ref<unknown>(null),
  loading: ref(false),
  error: ref<unknown>(null),
}

async function mountAt(path: string) {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'posts', component: { template: '<p />' } },
      { path: '/posts/:slug', name: 'post', component: PostPage },
    ],
  })
  await router.push(path)
  await router.isReady()
  const wrapper = mount(PostPage, { global: { plugins: [router] } })
  await flushPromises()
  return wrapper
}

function post(data: Record<string, unknown>) {
  return { id: 1, slug: 'hello', publishedAt: '2026-12-14T10:00:00Z', updatedAt: '2026-12-14T10:00:00Z', data }
}

beforeEach(() => {
  state.data.value = null
  state.loading.value = false
  state.error.value = null
  mocks.useEntry.mockReset()
  mocks.useEntry.mockImplementation(() => ({ ...state, refresh: vi.fn() }))
})

describe('PostPage', () => {
  it('rendersPost', async () => {
    state.data.value = post({
      title: 'Hello world', summary: null,
      cover: { id: 1, url: '/media/1.png', altText: 'A cover', width: 800, height: 600, mimeType: 'image/png' },
      body: '<p class="x">Body <strong>text</strong></p>',
    })
    const wrapper = await mountAt('/posts/hello')
    expect(wrapper.find('h1').text()).toBe('Hello world')
    expect(wrapper.text()).toContain('14 Dec 2026')
    const img = wrapper.get('img')
    expect(img.attributes('src')).toBe('/media/1.png')
    expect(img.attributes('alt')).toBe('A cover')
    expect(img.attributes('width')).toBe('800')
    expect(img.attributes('height')).toBe('600')
    expect(wrapper.get('article p.x strong').text()).toBe('text')
    expect(wrapper.get('a[href="/"]').text()).toBe('← All posts')
  })

  it('nullFields', async () => {
    state.data.value = post({ title: null, summary: null, cover: null, body: null })
    const wrapper = await mountAt('/posts/hello')
    expect(wrapper.find('h1').text()).toBe('Untitled')
    expect(wrapper.find('img').exists()).toBe(false)
    expect(wrapper.find('.post-body').text()).toBe('')
  })

  it('notFound', async () => {
    state.error.value = { status: 404, detail: 'x' }
    const wrapper = await mountAt('/posts/missing')
    expect(wrapper.text()).toContain('Post not found')
    expect(wrapper.find('a[href="/"]').exists()).toBe(true)
  })

  it('passesSlug', async () => {
    await mountAt('/posts/hello')
    const [apiId, slug] = mocks.useEntry.mock.calls[0]
    expect(apiId).toBe('blog-post')
    expect(slug()).toBe('hello')
  })

  it('slugIsUndefinedWhenRouteHasNoSlug', async () => {
    const router = createRouter({
      history: createMemoryHistory(),
      routes: [
        { path: '/', component: { template: '<p />' } },
        { path: '/posts/:slug', component: PostPage },
      ],
    })
    await router.push('/posts/hello')
    await router.isReady()
    mount(PostPage, { global: { plugins: [router] } })
    await flushPromises()
    await router.push('/')
    await flushPromises()
    const slug = mocks.useEntry.mock.calls[0][1]
    expect(slug()).toBeUndefined()
  })
})
