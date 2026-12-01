import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8085'
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response && error.response.status === 401) {
      // token missing or expired: back to the login page
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

// The backend always answers with {status, message, errors}
export function errorText(error) {
  const data = error?.response?.data
  if (!data) return 'Network error, is the gateway running?'
  if (data.errors) {
    return Object.entries(data.errors).map(([field, msg]) => `${field}: ${msg}`).join(', ')
  }
  return data.message || 'Request failed'
}

export default api
