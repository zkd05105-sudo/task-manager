const CSV_HEADERS = [
  '任务ID',
  '标题',
  '描述',
  '状态',
  '优先级',
  '负责人',
  '创建人',
  '到期日期',
  '完成时间',
  '创建时间'
]

function formatDateTime(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)

  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

function formatFileTimestamp(date = new Date()) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}${month}${day}-${hours}${minutes}${seconds}`
}

function escapeCsvCell(value) {
  const text = value == null ? '' : String(value).replace(/\r?\n/g, ' ')
  if (/[",\n]/.test(text)) {
    return `"${text.replace(/"/g, '""')}"`
  }
  return text
}

function toCsvRow(values) {
  return values.map(escapeCsvCell).join(',')
}

export function exportTasksToCsv(tasks) {
  const rows = tasks.map((task) => [
    task.id,
    task.title,
    task.description,
    task.status,
    task.priority,
    task.assigneeName,
    task.creatorName,
    formatDateTime(task.deadline),
    formatDateTime(task.completedAt),
    formatDateTime(task.createdAt)
  ])

  const csvContent = [
    toCsvRow(CSV_HEADERS),
    ...rows.map(toCsvRow)
  ].join('\r\n')

  const blob = new Blob([`\uFEFF${csvContent}`], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `tasks-export-${formatFileTimestamp()}.csv`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
}


