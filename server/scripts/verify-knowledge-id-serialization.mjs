const baseUrl = process.env.APP_BASE_URL || 'http://localhost:8080/api'

async function request(path, options = {}) {
  const response = await fetch(`${baseUrl}${path}`, options)
  const text = await response.text()
  return { response, text }
}

const login = await request('/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ username: 'admin', password: 'admin123' }),
})

const token = JSON.parse(login.text).data.token
const headers = {
  Authorization: `Bearer ${token}`,
  'Content-Type': 'application/json',
}

const created = await request('/admin/knowledge', {
  method: 'POST',
  headers,
  body: JSON.stringify({
    docName: 'knowledge-id-serialization-test',
    docType: 'OTHER',
    content: 'temporary test document',
  }),
})

const exactId = created.text.match(/"id":(?:"(\d+)"|(\d+))/)?.[1] || created.text.match(/"id":(?:"(\d+)"|(\d+))/)?.[2]

try {
  if (!/"id":"\d+"/.test(created.text)) {
    throw new Error(`Expected created knowledge id to be serialized as a string, got: ${created.text}`)
  }

  const list = await request('/admin/knowledge', { headers })
  const escapedId = exactId.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
  if (!new RegExp(`"id":"${escapedId}"`).test(list.text)) {
    throw new Error(`Expected list knowledge id to be serialized as a string, got: ${list.text}`)
  }
} finally {
  if (exactId) {
    await request(`/admin/knowledge/${exactId}`, { method: 'DELETE', headers })
  }
}

console.log('Knowledge document IDs are serialized as strings.')
