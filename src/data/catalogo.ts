import type { Problema } from '../tipi'
import { PATTERN } from './pattern'
import problemi from './problemi.json'

/** NeetCode 150, nello stesso ordine di NeetCode. */
export const PROBLEMI = problemi as Problema[]
export const PROBLEMA_PER_ID = new Map(PROBLEMI.map((p) => [p.id, p]))
export const PATTERN_PER_ID = new Map(PATTERN.map((p) => [p.id, p]))
