/**
 * 日期格式化工具类
 */
export default class DateUtils {
  /**
   * 安全解析日期输入为本地 Date 对象
   * - 拒绝 null / undefined / 空字符串（避免 new Date(null) 变成 1970-01-01）
   * - 纯日期字符串 YYYY-MM-DD 按本地日期解析（避免按 UTC 午夜解析导致时区偏移）
   * - 空格分隔日期时间 YYYY-MM-DD HH:mm:ss 规范化为 ISO 形式（兼容 Safari/WebKit）
   *
   * @param {Date|string|number|null|undefined} date 输入日期
   * @returns {Date|null}
   */
  static parseDate(date) {
    if (date === null || date === undefined || date === '') {
      return null
    }

    if (date instanceof Date) {
      return Number.isNaN(date.getTime()) ? null : date
    }

    if (typeof date === 'string') {
      const trimmed = date.trim()
      if (!trimmed) {
        return null
      }

      const dateOnlyMatch = /^(\d{4})-(\d{1,2})-(\d{1,2})$/.exec(trimmed)
      if (dateOnlyMatch) {
        const year = Number(dateOnlyMatch[1])
        const month = Number(dateOnlyMatch[2]) - 1
        const day = Number(dateOnlyMatch[3])
        const localDate = new Date(year, month, day)
        return Number.isNaN(localDate.getTime()) ? null : localDate
      }

      const normalized = /^\d{4}-\d{1,2}-\d{1,2}\s+\d{1,2}:\d{2}/.test(trimmed)
        ? trimmed.replace(/\s+/, 'T')
        : trimmed
      const parsed = new Date(normalized)
      return Number.isNaN(parsed.getTime()) ? null : parsed
    }

    const parsed = new Date(date)
    return Number.isNaN(parsed.getTime()) ? null : parsed
  }

  /**
   * 格式化日期
   * @param {Date|string|number} date 日期对象/日期字符串/时间戳
   * @param {string} format 格式化模式 支持：
   * YYYY: 年
   * MM: 月
   * DD: 日
   * HH: 时
   * mm: 分
   * ss: 秒
   * @returns {string} 格式化后的日期字符串
   */
  static format(date, format = 'YYYY-MM-DD') {
    const dateObj = this.parseDate(date)
    if (!dateObj) {
      return ''
    }

    const year = dateObj.getFullYear()
    const month = dateObj.getMonth() + 1
    const day = dateObj.getDate()
    const hours = dateObj.getHours()
    const minutes = dateObj.getMinutes()
    const seconds = dateObj.getSeconds()

    const padZero = (num) => num.toString().padStart(2, '0')

    return format
      .replace(/YYYY/g, String(year))
      .replace(/MM/g, padZero(month))
      .replace(/DD/g, padZero(day))
      .replace(/HH/g, padZero(hours))
      .replace(/mm/g, padZero(minutes))
      .replace(/ss/g, padZero(seconds))
  }

  /**
   * 格式化为年月日 YYYY-MM-DD
   * @param {Date|string|number} date 日期
   * @returns {string}
   */
  static formatDate(date) {
    return this.format(date, 'YYYY-MM-DD')
  }

  /**
   * 格式化为完整日期时间 YYYY-MM-DD HH:mm:ss
   * @param {Date|string|number} date 日期
   * @returns {string}
   */
  static formatDateTime(date) {
    return this.format(date, 'YYYY-MM-DD HH:mm:ss')
  }
}
