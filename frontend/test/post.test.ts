import { describe, expect, it } from 'vitest'
import { formatDate, parsePage, titleOf } from '../src/post'

describe('parsePage', () => {
  it('reads a positive integer', () => {
    expect(parsePage('3')).toBe(3)
  })
  it.each(['abc', '0', '-3', '1.5', '', undefined, ['2']])('falls back to 1 for %j', (raw) => {
    expect(parsePage(raw)).toBe(1)
  })
})

describe('formatDate', () => {
  it('formats as day, short month, year', () => {
    expect(formatDate('2026-12-14T10:00:00Z')).toBe('14 Dec 2026')
  })
})

describe('titleOf', () => {
  it('falls back to Untitled', () => {
    expect(titleOf({ title: null, summary: null, cover: null, body: null })).toBe('Untitled')
  })
  it('uses the title', () => {
    expect(titleOf({ title: 'Hi', summary: null, cover: null, body: null })).toBe('Hi')
  })
})
