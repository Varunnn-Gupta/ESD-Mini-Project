import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { GoogleLogin } from '@react-oauth/google'
import { useAuth, homePathFor } from '../auth/AuthContext'
import { errorMessage } from '../api/client'

export default function LoginPage() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')

  if (user) return <Navigate to={homePathFor(user)} replace />

  const onSuccess = async (credentialResponse) => {
    setError('')
    try {
      const u = await login(credentialResponse.credential)
      navigate(homePathFor(u), { replace: true })
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  return (
    <div className="login-wrap">
      <div className="panel login-box">
        <h1>Academic ERP</h1>
        <p className="sub">Faculty salary disbursement. Sign in with your Google account.</p>
        <div className="google">
          <GoogleLogin onSuccess={onSuccess} onError={() => setError('Google sign-in failed')} />
        </div>
        {error && <div className="alert">{error}</div>}
      </div>
    </div>
  )
}
