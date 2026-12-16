import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  withCredentials: true,
  headers: { 'Content-Type': 'application/json' }
})

let csrfToken = ''

export async function initializeCsrf() {
  const { data } = await api.get('/api/auth/csrf')
  csrfToken = data.token
  return csrfToken
}

api.interceptors.request.use(async (config) => {
  const method = (config.method || 'get').toLowerCase()
  if (!['get', 'head', 'options'].includes(method)) {
    if (!csrfToken) await initializeCsrf()
    config.headers['X-XSRF-TOKEN'] = csrfToken
  }
  return config
})

export function errorMessage(error) {
  const data = error?.response?.data
  if (data?.errors && typeof data.errors === 'object') {
    return Object.values(data.errors).join(' ')
  }
  return data?.message || error?.message || 'Kuch galat ho gaya. Please dobara try karein.'
}

export default api
