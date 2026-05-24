import { createContext, useContext, useState, useEffect } from 'react'
import { authApi } from '../api/services'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem('efs_user')) } catch { return null }
  })
  const [loading, setLoading] = useState(false)

  const login = async (email, password) => {
    setLoading(true)
    try {
      const res = await authApi.login(email, password)
      const { accessToken, user: userData } = res.data.data
      const {
        role,
        fullName,
        email: userEmail,
        id: userId,
        mustChangePassword,
        stateId,
        stateName,
        universityId,
        universityName,
        collegeId,
        collegeName,
      } = userData
      const userToStore = {
        token: accessToken,
        role,
        fullName,
        email: userEmail,
        userId,
        mustChangePassword,
        stateId,
        stateName,
        universityId,
        universityName,
        collegeId,
        collegeName,
      }
      localStorage.setItem('efs_token', accessToken)
      localStorage.setItem('efs_user', JSON.stringify(userToStore))
      setUser(userToStore)
      return { success: true, role, mustChangePassword }
    } catch (err) {
      return { success: false, error: err.response?.data?.message || 'Login failed' }
    } finally {
      setLoading(false)
    }
  }

  const updateStoredUser = (data) => {
    const nextUser = {
      token: localStorage.getItem('efs_token'),
      role: data.role,
      fullName: data.fullName,
      email: data.email,
      userId: data.id,
      mustChangePassword: data.mustChangePassword,
      stateId: data.stateId,
      stateName: data.stateName,
      universityId: data.universityId,
      universityName: data.universityName,
      collegeId: data.collegeId,
      collegeName: data.collegeName,
    }
    localStorage.setItem('efs_user', JSON.stringify(nextUser))
    setUser(nextUser)
    return nextUser
  }

  const refreshUser = async () => {
    const res = await authApi.me()
    return updateStoredUser(res.data.data)
  }

  const changePassword = async (currentPassword, newPassword) => {
    await authApi.changePassword({ currentPassword, newPassword })
    return refreshUser()
  }

  const logout = () => {
    localStorage.removeItem('efs_token')
    localStorage.removeItem('efs_user')
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, login, logout, loading, refreshUser, changePassword }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}
