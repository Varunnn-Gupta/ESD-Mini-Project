import { createContext, useContext, useState } from 'react'
import api from '../api/client'

const AuthContext = createContext(null)

function loadUser() {
  try {
    return JSON.parse(localStorage.getItem('user'))
  } catch {
    return null
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(loadUser)

  const login = async (idToken) => {
    const { data } = await api.post('/api/auth/google', { idToken })
    const u = { email: data.email, name: data.name, role: data.role }
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(u))
    setUser(u)
    return u
  }

  const logout = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)

export const homePathFor = (user) =>
  !user ? '/login' : user.role === 'ADMIN' ? '/admin' : '/faculty'
