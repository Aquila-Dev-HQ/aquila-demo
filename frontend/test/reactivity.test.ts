import { describe, expect, it, vi } from 'vitest'
import { defineComponent, h } from 'vue'
import { flushPromises, mount } from '@vue/test-utils'
import { useEntries } from '@aquila-cms/client'

// End-to-end reactivity through the real client: the composable must update this app's component.
// It would catch a duplicate-Vue regression if the resolver ever produced one (see `dedupe` in vite.config.ts).
describe('client reactivity', () => {
  it('renders data fetched by the real useEntries', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => new Response(JSON.stringify({
      items: [{ id: 1, slug: 'a', publishedAt: '2026-12-14T10:00:00Z', updatedAt: '2026-12-14T10:00:00Z', data: {} }],
      total: 1,
    }), { status: 200, headers: { 'Content-Type': 'application/json' } })))

    const Probe = defineComponent({
      setup() {
        const { data } = useEntries('blog-post')
        return () => h('p', String(data.value?.length ?? 'none'))
      },
    })
    const wrapper = mount(Probe)
    await flushPromises()
    expect(wrapper.text()).toBe('1')
    vi.unstubAllGlobals()
  })
})
