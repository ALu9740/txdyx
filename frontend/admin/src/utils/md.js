/**
 * 轻量 Markdown → HTML 转换（协议正文预览用）
 * 支持：标题 h1-h4、粗体、有序/无序列表、表格、引用、分隔线、段落
 */

function escapeHtml(s) {
  return s
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
}

/** 行内语法：转义 + 粗体 */
function inline(s) {
  return escapeHtml(s).replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
}

export function mdToHtml(md) {
  const lines = String(md || '').split(/\r?\n/)
  const out = []
  let i = 0
  while (i < lines.length) {
    const line = lines[i]
    // 空行
    if (/^\s*$/.test(line)) {
      i++
      continue
    }
    // 标题
    if (/^####\s+/.test(line)) {
      out.push(`<h4>${inline(line.slice(5))}</h4>`)
      i++
      continue
    }
    if (/^###\s+/.test(line)) {
      out.push(`<h3>${inline(line.slice(4))}</h3>`)
      i++
      continue
    }
    if (/^##\s+/.test(line)) {
      out.push(`<h2>${inline(line.slice(3))}</h2>`)
      i++
      continue
    }
    if (/^#\s+/.test(line)) {
      out.push(`<h1>${inline(line.slice(2))}</h1>`)
      i++
      continue
    }
    // 分隔线
    if (/^(-{3,}|\*{3,})\s*$/.test(line)) {
      out.push('<hr/>')
      i++
      continue
    }
    // 表格（当前行有 | 且下一行是 |---| 分隔）
    if (/\|.*\|/.test(line) && i + 1 < lines.length && /^\|[\s:|-]+\|?\s*$/.test(lines[i + 1].trim())) {
      const head = line.split('|').slice(1, -1).map((c) => c.trim())
      i += 2
      const rows = []
      while (i < lines.length && /\|.*\|/.test(lines[i])) {
        rows.push(lines[i].split('|').slice(1, -1).map((c) => c.trim()))
        i++
      }
      out.push(
        '<table><thead><tr>' +
          head.map((h) => `<th>${inline(h)}</th>`).join('') +
          '</tr></thead><tbody>' +
          rows.map((r) => '<tr>' + r.map((c) => `<td>${inline(c)}</td>`).join('') + '</tr>').join('') +
          '</tbody></table>'
      )
      continue
    }
    // 无序列表
    if (/^[-*]\s+/.test(line)) {
      const items = []
      while (i < lines.length && /^[-*]\s+/.test(lines[i])) {
        items.push(lines[i].replace(/^[-*]\s+/, ''))
        i++
      }
      out.push('<ul>' + items.map((t) => `<li>${inline(t)}</li>`).join('') + '</ul>')
      continue
    }
    // 有序列表
    if (/^\d+\.\s+/.test(line)) {
      const items = []
      while (i < lines.length && /^\d+\.\s+/.test(lines[i])) {
        items.push(lines[i].replace(/^\d+\.\s+/, ''))
        i++
      }
      out.push('<ol>' + items.map((t) => `<li>${inline(t)}</li>`).join('') + '</ol>')
      continue
    }
    // 引用
    if (/^>\s?/.test(line)) {
      const items = []
      while (i < lines.length && /^>\s?/.test(lines[i])) {
        items.push(lines[i].replace(/^>\s?/, ''))
        i++
      }
      out.push(`<blockquote>${inline(items.join(' '))}</blockquote>`)
      continue
    }
    // 段落（连续非语法行合并）
    const para = []
    while (
      i < lines.length &&
      !/^\s*$/.test(lines[i]) &&
      !/^(#{1,4}\s|>|[-*]\s|\d+\.\s|\|)/.test(lines[i])
    ) {
      para.push(lines[i])
      i++
    }
    out.push(`<p>${inline(para.join(' '))}</p>`)
  }
  return out.join('\n')
}
