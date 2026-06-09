const API_BASE = import.meta.env.VITE_API_BASE ?? ''

export const TOKEN_STORAGE_KEY = 'pearlshop-admin-token'
export const PROFILE_STORAGE_KEY = 'pearlshop-admin-profile'

function buildQuery(params = {}) {
  const searchParams = new URLSearchParams()

  Object.entries(params).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') {
      return
    }

    searchParams.append(key, String(value))
  })

  const query = searchParams.toString()
  return query ? `?${query}` : ''
}

function parseStoredJson(key) {
  const raw = localStorage.getItem(key)
  if (!raw) {
    return null
  }

  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}

export function clearLoginSession() {
  localStorage.removeItem(TOKEN_STORAGE_KEY)
  localStorage.removeItem(PROFILE_STORAGE_KEY)
}

export async function request(path, options = {}) {
  const { method = 'GET', data, headers = {} } = options
  const token = localStorage.getItem(TOKEN_STORAGE_KEY)
  const requestHeaders = { ...headers }
  const hasJsonBody = data !== undefined && data !== null && !(data instanceof FormData)

  if (hasJsonBody && !requestHeaders['Content-Type']) {
    requestHeaders['Content-Type'] = 'application/json'
  }

  if (token) {
    requestHeaders.Authorization = `Bearer ${token}`
  }

  const response = await fetch(`${API_BASE}${path}`, {
    method,
    headers: requestHeaders,
    body: hasJsonBody ? JSON.stringify(data) : data
  })

  const text = await response.text()
  let payload = null

  if (text) {
    try {
      payload = JSON.parse(text)
    } catch {
      throw new Error('接口返回格式异常')
    }
  }

  if (!response.ok) {
    if (response.status === 401) {
      clearLoginSession()
    }
    throw new Error(payload?.message || `请求失败（${response.status}）`)
  }

  if (!payload || typeof payload !== 'object') {
    throw new Error('接口返回格式异常')
  }

  if (payload.code !== 0) {
    if (payload.code === 401) {
      clearLoginSession()
    }
    throw new Error(payload.message || '请求失败')
  }

  return payload.data
}

export function get(path, params) {
  return request(`${path}${buildQuery(params)}`)
}

export function post(path, data) {
  return request(path, {
    method: 'POST',
    data
  })
}

export function persistLoginSession(payload) {
  localStorage.setItem(TOKEN_STORAGE_KEY, payload.token)
  localStorage.setItem(
    PROFILE_STORAGE_KEY,
    JSON.stringify({
      username: payload.username,
      roles: payload.roles || []
    })
  )
}

export function hasLoginSession() {
  return Boolean(localStorage.getItem(TOKEN_STORAGE_KEY))
}

export function getStoredProfile() {
  return parseStoredJson(PROFILE_STORAGE_KEY)
}

export const __testing__ = {
  buildQuery,
  parseStoredJson
}
