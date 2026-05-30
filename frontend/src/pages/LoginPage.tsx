import { useState, FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { login, register } from '../store/auth'

export function LoginPage() {
  const navigate = useNavigate()
  const [mode, setMode] = useState<'login' | 'register'>('login')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      if (mode === 'login') {
        await login(username, password)
      } else {
        await register(username, password)
      }
      navigate('/')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Something went wrong')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-bg">
      <div className="w-full max-w-sm bg-surface border border-border rounded-lg p-8">
        <div className="text-center mb-8">
          <div className="text-4xl mb-3">⚔️</div>
          <h1 className="text-2xl font-bold text-accent">CodeClash</h1>
          <p className="text-muted text-sm mt-1">Real-time DSA battles, AI-judged</p>
        </div>

        <div className="flex mb-6 bg-panel rounded-md p-1">
          <button
            className={`flex-1 py-1.5 rounded text-sm transition-colors ${mode === 'login' ? 'bg-accent text-white' : 'text-muted hover:text-gray-300'}`}
            onClick={() => setMode('login')}
          >
            Login
          </button>
          <button
            className={`flex-1 py-1.5 rounded text-sm transition-colors ${mode === 'register' ? 'bg-accent text-white' : 'text-muted hover:text-gray-300'}`}
            onClick={() => setMode('register')}
          >
            Register
          </button>
        </div>

        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          <div>
            <label className="block text-xs text-muted mb-1">Username</label>
            <input
              type="text"
              value={username}
              onChange={e => setUsername(e.target.value)}
              className="w-full bg-panel border border-border rounded px-3 py-2 text-sm text-gray-200 focus:outline-none focus:border-accent"
              required
              minLength={3}
              maxLength={64}
              autoComplete="username"
            />
          </div>
          <div>
            <label className="block text-xs text-muted mb-1">Password</label>
            <input
              type="password"
              value={password}
              onChange={e => setPassword(e.target.value)}
              className="w-full bg-panel border border-border rounded px-3 py-2 text-sm text-gray-200 focus:outline-none focus:border-accent"
              required
              minLength={6}
              autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
            />
          </div>

          {error && (
            <div className="text-red text-sm bg-red/10 border border-red/30 rounded px-3 py-2">
              {error}
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="bg-accent hover:bg-blue-600 disabled:opacity-50 text-white rounded py-2.5 font-semibold text-sm transition-colors"
          >
            {loading ? 'Please wait…' : mode === 'login' ? 'Login' : 'Create account'}
          </button>
        </form>
      </div>
    </div>
  )
}
