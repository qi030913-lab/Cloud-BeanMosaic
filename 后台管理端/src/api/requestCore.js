import { notifyAuthExpired } from './authEvents.js'
import { clearLoginSession, getStoredToken } from './session.js'

const API_BASE = import.meta.env?.VITE_API_BASE ?? ''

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

export async function request(path, options = {}) {
  const { method = 'GET', data, headers = {} } = options
  const token = getStoredToken()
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
      notifyAuthExpired({
        reason: 'unauthorized',
        source: 'status'
      })
    }
    throw new Error(payload?.message || `请求失败（${response.status}）`)
  }

  if (!payload || typeof payload !== 'object') {
    throw new Error('接口返回格式异常')
  }

  if (payload.code !== 0) {
    if (payload.code === 401) {
      clearLoginSession()
      notifyAuthExpired({
        reason: 'unauthorized',
        source: 'payload'
      })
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

export const __testing__ = {
  buildQuery
}
