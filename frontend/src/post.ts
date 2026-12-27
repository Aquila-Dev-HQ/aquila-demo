import type { CmsMedia } from '@aquila/cms-client'

/** The fields of the example site's `blog-post` content type. Any of them may be null. */
export interface Post {
  title: string | null
  summary: string | null
  cover: CmsMedia | null
  body: string | null
}

export const PAGE_SIZE = 10

/** A positive integer from a `?page=` value; anything else (abc, 0, -3, 1.5, empty, missing, repeated) is page 1. */
export function parsePage(raw: unknown): number {
  if (typeof raw !== 'string' || !/^[1-9]\d*$/.test(raw)) return 1
  const page = Number(raw)
  return Number.isSafeInteger(page) ? page : 1
}

const dateFormat = new Intl.DateTimeFormat('en-GB', { day: 'numeric', month: 'short', year: 'numeric' })

/** `'2026-12-14T10:00:00Z'` becomes `'14 Dec 2026'`. */
export function formatDate(iso: string): string {
  return dateFormat.format(new Date(iso))
}

export function titleOf(post: Post): string {
  return post.title ?? 'Untitled'
}
