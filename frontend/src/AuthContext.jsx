import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import api, { initializeCsrf } from './api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  const refreshUser = useCallback(async () => {
    const { data } = await api.get('/api/auth/me')
    setUser(data.authenticated ? data.user : null)
    return data.authenticated ? data.user : null
  }, [])

  useEffect(() => {
    initializeCsrf()
      .then(refreshUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [refreshUser])

  const login = async (identifier, password, portal) => {
    await initializeCsrf()
    const { data } = await api.post('/api/auth/login', { identifier, password, portal })
    setUser(data)
    return data
  }

  const register = async (payload) => {
    await initializeCsrf()
    return (await api.post('/api/auth/register', payload)).data
  }

  const logout = async () => {
    await initializeCsrf()
    await api.post('/api/auth/logout')
    setUser(null)
  }

  const value = useMemo(() => ({ user, loading, login, register, logout, refreshUser }), [user, loading, refreshUser])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  return useContext(AuthContext)
}
