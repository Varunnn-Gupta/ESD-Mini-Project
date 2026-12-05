import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080',
})

// Attach the JWT to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Session expired / invalid token -> back to login
api.interceptors.response.use(
  (res) => res,
  (err) => {
    const isLoginCall = err.config?.url?.includes('/api/auth/google')
    if (err.response?.status === 401 && !isLoginCall) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

/** Turns any axios error into a readable message. */
export function errorMessage(err) {
  const data = err.response?.data
  if (data?.details?.length) return `${data.message}: ${data.details.join(', ')}`
  if (data?.message) return data.message
  if (err.request) return 'Cannot reach the server. Is the backend running?'
  return 'Something went wrong'
}

export default api
