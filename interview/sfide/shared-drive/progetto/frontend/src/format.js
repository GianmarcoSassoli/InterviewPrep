export const MEGABYTE = 1024 * 1024
const GIGABYTE = 1024 * MEGABYTE

/** From bytes to '12 MB' or '1.5 GB'. */
export const size = (bytes) =>
  Math.abs(bytes) < GIGABYTE / 2
    ? `${Math.round(bytes / MEGABYTE)} MB`
    : `${(bytes / GIGABYTE).toFixed(1)} GB`
