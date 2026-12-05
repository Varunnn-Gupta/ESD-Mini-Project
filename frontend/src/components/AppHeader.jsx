import { useAuth } from '../auth/AuthContext'

const roleLabel = { ADMIN: 'Accounts', USER: 'Faculty' }

export default function AppHeader() {
  const { user, logout } = useAuth()
  return (
    <header className="topbar">
      <span className="brand">Academic ERP</span>
      <div className="who">
        <span>
          {user.name} <span className="role">({roleLabel[user.role] ?? user.role})</span>
        </span>
        <button onClick={logout}>Log out</button>
      </div>
    </header>
  )
}
