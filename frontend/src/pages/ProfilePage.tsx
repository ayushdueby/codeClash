import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { Navbar } from '../components/Navbar'
import { api } from '../api/client'
import type { UserDto, MatchDto } from '../api/types'
import { getStoredUsername } from '../store/auth'

export function ProfilePage() {
  const { username } = useParams<{ username: string }>()
  const navigate = useNavigate()
  const [user, setUser] = useState<UserDto | null>(null)
  const [matches, setMatches] = useState<MatchDto[]>([])
  const [loading, setLoading] = useState(true)
  const [notFound, setNotFound] = useState(false)

  const me = getStoredUsername()

  useEffect(() => {
    if (!username) return
    api.get<{ user: UserDto; recentMatches: MatchDto[] }>(`/users/${username}`)
      .then(r => { setUser(r.user); setMatches(r.recentMatches) })
      .catch(err => {
        if (err.message?.includes('404') || err.message?.includes('not found')) setNotFound(true)
      })
      .finally(() => setLoading(false))
  }, [username])

  if (loading) {
    return (
      <div className="min-h-screen flex flex-col bg-bg">
        <Navbar />
        <div className="flex-1 flex items-center justify-center text-muted">Loading…</div>
      </div>
    )
  }

  if (notFound || !user) {
    return (
      <div className="min-h-screen flex flex-col bg-bg">
        <Navbar />
        <div className="flex-1 flex flex-col items-center justify-center gap-4">
          <p className="text-2xl font-bold text-gray-300">Player not found</p>
          <button onClick={() => navigate('/')} className="text-accent hover:underline text-sm">Back to lobby</button>
        </div>
      </div>
    )
  }

  const winRate = user.gamesPlayed > 0
    ? Math.round((user.wins / user.gamesPlayed) * 100)
    : 0

  return (
    <div className="min-h-screen flex flex-col bg-bg">
      <Navbar />
      <div className="max-w-3xl mx-auto w-full px-6 py-10">

        {/* Profile header */}
        <div className="bg-surface border border-border rounded-lg p-6 mb-6">
          <div className="flex items-center justify-between">
            <div>
              <h1 className="text-2xl font-bold text-gray-100">{user.username}</h1>
              {me === user.username && (
                <span className="text-xs text-muted mt-0.5 block">That's you</span>
              )}
            </div>
            <div className="text-right">
              <div className="text-3xl font-bold text-accent">{user.elo}</div>
              <div className="text-xs text-muted">Elo Rating</div>
            </div>
          </div>

          <div className="grid grid-cols-4 gap-4 mt-6">
            <StatBox label="Games" value={user.gamesPlayed} />
            <StatBox label="Wins" value={user.wins} color="text-green" />
            <StatBox label="Losses" value={user.losses} color="text-red" />
            <StatBox label="Win Rate" value={`${winRate}%`} />
          </div>

          <div className="mt-5 text-xs text-muted">
            Member since {new Date(user.createdAt).toLocaleDateString()}
          </div>
        </div>

        {/* Elo bar visualization */}
        <div className="bg-surface border border-border rounded-lg p-5 mb-6">
          <div className="flex justify-between text-xs text-muted mb-2">
            <span>800</span>
            <span className="text-accent font-semibold">{user.elo} Elo</span>
            <span>2400</span>
          </div>
          <div className="w-full bg-panel rounded-full h-2">
            <div
              className="bg-accent rounded-full h-2 transition-all"
              style={{ width: `${Math.min(100, Math.max(0, ((user.elo - 800) / 1600) * 100))}%` }}
            />
          </div>
          <div className="flex justify-between text-xs text-muted mt-1">
            <span>Beginner</span>
            <span>Expert</span>
          </div>
        </div>

        {/* Match history */}
        <div>
          <h2 className="text-base font-semibold text-gray-300 mb-3">Recent Matches</h2>
          {matches.length === 0 ? (
            <div className="bg-surface border border-border rounded-lg p-8 text-center text-muted text-sm">
              No completed matches yet
            </div>
          ) : (
            <div className="flex flex-col gap-2">
              {matches.map(m => {
                const isWhite = m.playerWhiteUsername === user.username
                const opponent = isWhite ? m.playerBlackUsername : m.playerWhiteUsername
                const won = m.winnerId === user.id
                const draw = m.winnerId === null
                const delta = isWhite ? m.eloDeltaWhite : m.eloDeltaBlack

                return (
                  <div
                    key={m.id}
                    className={`bg-surface border rounded-lg px-4 py-3 flex items-center gap-4 ${
                      draw ? 'border-border' : won ? 'border-green/30' : 'border-red/30'
                    }`}
                  >
                    <span className="text-lg">{draw ? '🤝' : won ? '🏆' : '💀'}</span>
                    <div className="flex-1">
                      <p className="text-sm text-gray-200">{m.problemTitle}</p>
                      <p className="text-xs text-muted">vs {opponent}</p>
                    </div>
                    <div className="text-xs text-muted">{m.problemDifficulty}</div>
                    <div className={`text-sm font-semibold ${delta >= 0 ? 'text-green' : 'text-red'}`}>
                      {delta >= 0 ? '+' : ''}{delta}
                    </div>
                  </div>
                )
              })}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}

function StatBox({ label, value, color = 'text-gray-100' }: { label: string; value: string | number; color?: string }) {
  return (
    <div className="bg-panel rounded-lg p-3 text-center">
      <div className={`text-xl font-bold ${color}`}>{value}</div>
      <div className="text-xs text-muted mt-0.5">{label}</div>
    </div>
  )
}
