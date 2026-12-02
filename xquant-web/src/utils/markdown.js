import { marked } from 'marked'

// 将渲染出的标题补上锚点 id，同时返回目录数据
export const renderMarkdown = (md) => {
  const html = marked.parse(md || '')
  const headings = []
  let index = 0
  const withAnchors = html.replace(/<h([1-6])>([\s\S]*?)<\/h\1>/g, (match, level, inner) => {
    const id = `xq-h-${++index}`
    const text = inner.replace(/<[^>]+>/g, '').trim()
    if (text) headings.push({ id, level: Number(level), text })
    return `<h${level} id="${id}">${inner}</h${level}>`
  })
  return { html: withAnchors, headings }
}
