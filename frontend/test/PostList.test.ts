import { beforeEach, describe, expect, it, vi } from 'vitest'
import { ref } from 'vue'
import { flushPromises, mount } from '@vue/test-utils'
import { createMemoryHistory, createRouter } from 'vue-router'

const mocks = vi.hoisted(() => ({ useEntries: vi.fn() }))
vi.mock('@aquila/cms-client', () => ({ useEntries: mocks.useEntries }))

import PostList from '../src/views/PostList.vue'

const state = {
  data: ref<unknown>(null),
  total: ref<number | null>(null),
  loading: ref(false),
  error: ref<unknown>(null),
}

function entry(slug: string, data: Record<string, unknown>) {
  return { id: 1, slug, publishedAt: '2026-12-14T10:00:00Z', updatedAt: '2026-12-14T10:00:00Z', data }
}

async function mountAt(path: string) {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'posts', component: PostList },
      { path: '/posts/:slug', name: 'post', component: { template: '<p />' } },
    ],
  })
  await router.push(path)
  await router.isReady()
  const wrapper = mount(PostList, { global: { plugins: [router] } })
  await flushPromises()
  return wrapper
}

beforeEach(() => {
  state.data.value = null
  state.total.value = null
  state.loading.value = false
  state.error.value = null
  mocks.useEntries.mockReset()
  mocks.useEntries.mockImplementation(() => ({ ...state, refresh: vi.fn() }))
})

describe('PostList', () => {
  it('callsUseEntriesWithPaging', async () => {
    await mountAt('/?page=3')
    const [apiId, query] = mocks.useEntries.mock.calls[0]
    expect(apiId).toBe('blog-post')
    expect(query()).toEqual({ limit: 10, offset: 20, sort: '-publishedAt' })

    mocks.useEntries.mockClear()
    await mountAt('/?page=abc')
    expect(mocks.useEntries.mock.calls[0][1]().offset).toBe(0)
  })

  it('rendersPosts', async () => {
    state.data.value = [
      entry('first', {
        title: 'First', summary: 'A summary',
        cover: { id: 1, url: '/media/1.png', altText: 'Alt one', width: 10, height: 10, mimeType: 'image/png' },
        body: null,
      }),
      entry('second', { title: null, summary: null, cover: null, body: null }),
    ]
    state.total.value = 2
    const wrapper = await mountAt('/')
    const links = wrapper.findAll('a[href^="/posts/"]')
    const first = links.find((l) => l.text() === 'First')!
    expect(first.attributes('href')).toBe('/posts/first')
    expect(wrapper.text()).toContain('14 Dec 2026')
    expect(wrapper.text()).toContain('A summary')
    const imgs = wrapper.findAll('img')
    expect(imgs).toHaveLength(1)
    expect(imgs[0].attributes('src')).toBe('/media/1.png')
    expect(imgs[0].attributes('alt')).toBe('Alt one')
    const second = links.find((l) => l.text() === 'Untitled')!
    expect(second.attributes('href')).toBe('/posts/second')
  })

  it('pagingLinks', async () => {
    state.data.value = [entry('a', { title: 'A', summary: null, cover: null, body: null })]
    state.total.value = 25
    let wrapper = await mountAt('/?page=2')
    expect(wrapper.find('a[href="/?page=1"]').text()).toBe('← Newer')
    expect(wrapper.find('a[href="/?page=3"]').text()).toBe('Older →')

    wrapper = await mountAt('/?page=1')
    expect(wrapper.text()).not.toContain('Newer')
    expect(wrapper.text()).toContain('Older →')

    wrapper = await mountAt('/?page=3')
    expect(wrapper.text()).toContain('← Newer')
    expect(wrapper.text()).not.toContain('Older')
  })

  it('notFoundShowsTheGenericError', async () => {
    state.error.value = { status: 404, detail: 'nope' }
    const wrapper = await mountAt('/')
    expect(wrapper.text()).toContain("Couldn't load content")
    expect(wrapper.text()).toContain('nope')
    expect(wrapper.text()).not.toContain('content type yet')
  })

  it('noPostsMessage', async () => {
    state.data.value = []
    state.total.value = 0
    const wrapper = await mountAt('/')
    expect(wrapper.text()).toContain('No published posts yet.')
  })

  it('pageBeyondTheEndLinksBack', async () => {
    state.data.value = []
    state.total.value = 25
    const wrapper = await mountAt('/?page=9')
    expect(wrapper.text()).not.toContain('No published posts yet.')
    expect(wrapper.text()).toContain('No posts on this page.')
    expect(wrapper.find('a[href="/"]').text()).toBe('← Back to the first page')
  })

  it('otherErrorMessage', async () => {
    state.error.value = { status: 500, detail: 'Boom' }
    const wrapper = await mountAt('/')
    expect(wrapper.text()).toContain("Couldn't load content")
    expect(wrapper.text()).toContain('Boom')
  })
})
