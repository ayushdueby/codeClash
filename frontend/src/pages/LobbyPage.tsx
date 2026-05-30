import { useState, useEffect, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { Navbar } from '../components/Navbar'
import { useStomp } from '../context/StompContext'
import { api } from '../api/client'
import type { MatchFoundMessage, QueueStatusMessage, UserDto } from '../api/types'
import { getStoredUsername } from '../store/auth'

export function LobbyPage() {
  const navigate = useNavigate()
  const [inQueue, setInQueue] = useState(false)
  const [queueSize, setQueueSize] = useState(0)
  const [waitSeconds, setWaitSeconds] = useState(0)
  const [topPlayers, setTopPlayers] = useState<UserDto[]>([])

  useEffect(() => {
    api.get<UserDto[]>('/leaderboard?limit=10').then(setTopPlayers).catch(console.error)
  }, [])

  useEffect(() => {
    let timer: ReturnType<typeof setInterval>
    if (inQueue) {
      timer = setInterval(() => setWaitSeconds(s => s + 1), 1000)
    } else {
      setWaitSeconds(0)
    }
    return () => clearInterval(timer)
  }, [inQueue])

  const handleMatchMessage = useCallback((body: unknown) => {
    const msg = body as MatchFoundMessage
    if (msg.match) {
      navigate(`/battle/${msg.match.id}`, { state: { matchFound: msg } })
    }
  }, [navigate])

  const handleQueueStatus = useCallback((body: unknown) => {
    const msg = body as QueueStatusMessage
    setQueueSize(msg.playersInQueue)
  }, [])

  const { onMatch, onQueue, send } = useStomp()

  useEffect(() => onMatch(handleMatchMessage), [onMatch, handleMatchMessage])
  useEffect(() => onQueue(handleQueueStatus), [onQueue, handleQueueStatus])

  const joinQueue = useCallback(() => send('/app/matchmaking/join'), [send])
  const leaveQueue = useCallback(() => send('/app/matchmaking/leave'), [send])

  const handleFindMatch = () => {
    if (inQueue) {
      leaveQueue()
      setInQueue(false)
    } else {
      joinQueue()
      setInQueue(true)
    }
  }

  const username = getStoredUsername()

  return (
    <div className="min-h-screen flex flex-col bg-bg">
      <Navbar />
      <div className="flex-1 max-w-5xl mx-auto w-full px-6 py-10 flex gap-8">

        {/* Left: Find match */}
        <div className="flex-1 flex flex-col gap-6">
          <div className="bg-surface border border-border rounded-lg p-8 flex flex-col items-center gap-6">
            <h2 className="text-xl font-bold text-gray-100">Find a Match</h2>
            <p className="text-muted text-sm text-center max-w-xs">
              Get paired with an opponent at your Elo level. Both of you solve the same DSA problem. AI picks the winner.
            </p>

            {inQueue && (
              <div className="flex flex-col items-center gap-2">
                <div className="flex gap-1.5">
                  {[0, 1, 2].map(i => (
                    <div
                      key={i}
                      className="w-2.5 h-2.5 rounded-full bg-accent animate-bounce"
                      style={{ animationDelay: `${i * 0.15}s` }}
                    />
                  ))}
                </div>
                <p className="text-green text-sm">Searching… {formatWait(waitSeconds)}</p>
                <p className="text-muted text-xs">{queueSize} player{queueSize !== 1 ? 's' : ''} in queue</p>
              </div>
            )}

            {!inQueue && queueSize > 0 && (
              <p className="text-muted text-xs">{queueSize} player{queueSize !== 1 ? 's' : ''} waiting</p>
            )}

            <button
              onClick={handleFindMatch}
              className={`px-8 py-3 rounded-lg font-bold text-sm transition-all ${
                inQueue
                  ? 'bg-red/20 text-red border border-red/50 hover:bg-red/30'
                  : 'bg-accent hover:bg-blue-600 text-white'
              }`}
            >
              {inQueue ? 'Cancel' : 'Find Match'}
            </button>
          </div>

          {/* Quick stats for logged-in user */}
          {username && (
            <QuickStats username={username} />
          )}
        </div>

        {/* Right: Mini leaderboard */}
        <div className="w-72 bg-surface border border-border rounded-lg p-5">
          <h3 className="text-sm font-semibold text-gray-300 mb-4 uppercase tracking-wider">Top Players</h3>
          <div className="flex flex-col gap-2">
            {topPlayers.map((p, i) => (
              <div
                key={p.id}
                onClick={() => navigate(`/profile/${p.username}`)}
                className="flex items-center gap-3 px-3 py-2 rounded hover:bg-panel cursor-pointer transition-colors"
              >
                <span className="text-muted text-xs w-5 text-right">{i + 1}</span>
                <span className={`w-2 h-2 rounded-full ${i === 0 ? 'bg-yellow' : i === 1 ? 'bg-gray-400' : i === 2 ? 'bg-yellow-600' : 'bg-muted'}`} />
                <span className="flex-1 text-sm text-gray-200 truncate">{p.username}</span>
                <span className="text-accent text-sm font-semibold">{p.elo}</span>
              </div>
            ))}
            {topPlayers.length === 0 && (
              <p className="text-muted text-sm text-center py-4">No players yet</p>
            )}
          </div>
          <button
            onClick={() => navigate('/leaderboard')}
            className="mt-4 w-full text-xs text-accent hover:text-blue-400 transition-colors"
          >
            View full leaderboard →
          </button>
        </div>
      </div>
    </div>
  )
}

function QuickStats({ username }: { username: string }) {
  const [user, setUser] = useState<UserDto | null>(null)
  const navigate = useNavigate()

  useEffect(() => {
    api.get<{ user: UserDto }>(`/users/${username}`)
      .then(r => setUser(r.user))
      .catch(console.error)
  }, [username])

  if (!user) return null

  return (
    <div
      className="bg-surface border border-border rounded-lg p-5 cursor-pointer hover:border-accent/50 transition-colors"
      onClick={() => navigate(`/profile/${username}`)}
    >
      <div className="flex items-center justify-between mb-3">
        <span className="text-sm font-semibold text-gray-200">{user.username}</span>
        <span className="text-accent font-bold">{user.elo} Elo</span>
      </div>
      <div className="grid grid-cols-3 gap-2 text-center">
        <Stat label="W" value={user.wins} color="text-green" />
        <Stat label="L" value={user.losses} color="text-red" />
        <Stat label="D" value={user.draws} color="text-muted" />
      </div>
    </div>
  )
}

function Stat({ label, value, color }: { label: string; value: number; color: string }) {
  return (
    <div>
      <div className={`text-lg font-bold ${color}`}>{value}</div>
      <div className="text-xs text-muted">{label}</div>
    </div>
  )
}

function formatWait(s: number) {
  const m = Math.floor(s / 60)
  const sec = s % 60
  return m > 0 ? `${m}m ${sec}s` : `${sec}s`
}
