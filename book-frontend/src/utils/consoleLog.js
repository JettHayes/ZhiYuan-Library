/**
 * 分级结构化控制台日志工具：标题与详情对象分行输出，便于浏览器开发者工具展开排查
 */
function writeConsole(level, title, detail) {
  if (detail === undefined) {
    console[level](title)
    return
  }
  // 标题单独一行，Object 放在下一行，展开时落在这条日志底部
  console[level]('%s\n%O', title, detail)
}

/** 输出普通业务或状态日志 */
export function logInfo(title, detail) {
  writeConsole('info', title, detail)
}

/** 输出非阻断告警日志 */
export function logWarn(title, detail) {
  writeConsole('warn', title, detail)
}

/** 输出异常或请求失败日志 */
export function logError(title, detail) {
  writeConsole('error', title, detail)
}
