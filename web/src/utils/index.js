export function formatDate(date, fmt = 'YYYY-MM-DD') {
  if (!date) return ''
  const d = new Date(date)
  const o = {
    'YYYY': d.getFullYear(),
    'MM': String(d.getMonth() + 1).padStart(2, '0'),
    'DD': String(d.getDate()).padStart(2, '0'),
    'HH': String(d.getHours()).padStart(2, '0'),
    'mm': String(d.getMinutes()).padStart(2, '0'),
    'SS': String(d.getSeconds()).padStart(2, '0'),
  }
  let result = fmt
  for (const [k, v] of Object.entries(o)) {
    result = result.replace(k, v)
  }
  return result
}

export function getStatusTag(status) {
  const map = {
    'IN': 'success',
    'OUT': 'warning',
    'OVERDUE': 'danger',
    'RESERVED': 'info',
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'ACTIVE': 'success',
    'INACTIVE': 'info',
    'BANNED': 'danger',
  }
  return map[status] || 'info'
}

export function debounce(fn, delay = 300) {
  let timer = null
  return function (...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => fn.apply(this, args), delay)
  }
}

export function truncate(str, length = 30) {
  if (!str) return ''
  return str.length > length ? str.slice(0, length) + '...' : str
}

export function downloadBlob(blob, filename) {
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  window.URL.revokeObjectURL(url)
}
