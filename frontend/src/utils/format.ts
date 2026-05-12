/**
 * 统一格式化后端返回的日期时间字符串：去掉中间的 T，便于阅读。
 * 例如：2026-02-28T00:11:49 → 2026-02-28 00:11:49
 * 若带毫秒或时区（如 .123Z），会截断为到秒。
 */
export function formatDateTime(value: string | undefined | null): string {
  if (value == null || value === '') return ''
  const s = String(value).trim().replace('T', ' ')
  const dot = s.indexOf('.')
  if (dot !== -1) return s.slice(0, dot)
  const z = s.indexOf('Z')
  if (z !== -1) return s.slice(0, z)
  return s
}
