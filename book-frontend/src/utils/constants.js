/** 默认头像静态资源路径 */
export const DEFAULT_AVATAR = '/default-avatar.svg'

/**
 * 统一规范化媒体资源 URL：
 * - 空值返回 fallback
 * - 已是完整 URL（http/https/data/blob）或已带 /api/、/default- 前缀则原样返回
 * - 相对后端资源路径自动补齐 /api 前缀
 */
export function resolveMediaUrl(url, fallback = '') {
  if (!url || typeof url !== 'string' || !url.trim()) {
    return fallback
  }
  const trimmed = url.trim()
  if (
    trimmed.startsWith('http://') ||
    trimmed.startsWith('https://') ||
    trimmed.startsWith('data:') ||
    trimmed.startsWith('blob:') ||
    trimmed.startsWith('/api/') ||
    trimmed.startsWith('/default-')
  ) {
    return trimmed
  }
  return '/api' + (trimmed.startsWith('/') ? trimmed : '/' + trimmed)
}

/** 解析用户头像地址，空值回退默认头像 */
export function resolveAvatarUrl(user, fallback = DEFAULT_AVATAR) {
  return resolveMediaUrl(user?.avatar, fallback)
}
