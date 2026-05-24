import axios from 'axios'
import { isPasswordChangeRequiredError } from './errors'

const api = axios.create({
  baseURL: '/api/v1',
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('efs_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (isPasswordChangeRequiredError(err)) {
      window.location.href = '/change-password'
      return Promise.reject(err)
    }

    if (err.response?.status === 401) {
      localStorage.removeItem('efs_token')
      localStorage.removeItem('efs_user')
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

export default api
