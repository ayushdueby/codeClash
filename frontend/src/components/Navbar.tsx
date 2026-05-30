import { Link, useNavigate } from 'react-router-dom'
import { getStoredUsername, logout } from '../store/auth'

export function Navbar() {
  const navigate = useNavigate()
  const username = getStoredUsername()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <nav className="bg-surface border-b border-border px-6 py-3 flex items-center justify-between">
      <Link to="/" className="flex items-center gap-2 text-accent font-bold text-xl tracking-tight">
        <span>⚔️</span>
        <span>CodeClash</span>
      </Link>
      <div className="flex items-center gap-6 text-sm">
        <Link to="/" className="text-gray-400 hover:text-gray-100 transition-colors">Lobby</Link>
        <Link to="/leaderboard" className="text-gray-400 hover:text-gray-100 transition-colors">Leaderboard</Link>
        {username && (
          <Link to={`/profile/${username}`} className="text-gray-400 hover:text-gray-100 transition-colors">
            {username}
          </Link>
        )}
        <button
          onClick={handleLogout}
          className="text-muted hover:text-red transition-colors"
        >
          Logout
        </button>
      </div>
    </nav>
  )
}
