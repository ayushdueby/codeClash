import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Navbar } from '../components/Navbar'
import { api } from '../api/client'
import type { UserDto } from '../api/types'

export function LeaderboardPage() {
  const navigate = useNavigate()
  const [players, setPlayers] = useState<UserDto[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api.get<UserDto[]>('/leaderboard?limit=50')
      .then(setPlayers)
      .catch(console.error)
      .finally(() => setLoading(false))
  }, [])

  return (
    <div className="min-h-screen flex flex-col bg-bg">
      <Navbar />
      <div className="max-w-3xl mx-auto w-full px-6 py-10">
        <h1 className="text-2xl font-bold text-gray-100 mb-8">Leaderboard</h1>

        {loading ? (
          <div className="text-muted text-center py-12">Loading…</div>
        ) : (
          <div className="bg-surface border border-border rounded-lg overflow-hidden">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-border text-muted text-xs uppercase tracking-wider">
                  <th className="py-3 px-4 text-left w-12">#</th>
                  <th className="py-3 px-4 text-left">Player</th>
                  <th className="py-3 px-4 text-right">Elo</th>
                  <th className="py-3 px-4 text-right">W</th>
                  <th className="py-3 px-4 text-right">L</th>
                  <th className="py-3 px-4 text-right">D</th>
                  <th className="py-3 px-4 text-right">Games</th>
                </tr>
              </thead>
              <tbody>
                {players.map((p, i) => (
                  <tr
                    key={p.id}
                    onClick={() => navigate(`/profile/${p.username}`)}
                    className="border-b border-border/50 hover:bg-panel cursor-pointer transition-colors"
                  >
                    <td className="py-3 px-4 text-muted">{i + 1}</td>
                    <td className="py-3 px-4">
                      <div className="flex items-center gap-2">
                        <RankIcon rank={i + 1} />
                        <span className="text-gray-200">{p.username}</span>
                      </div>
                    </td>
                    <td className="py-3 px-4 text-right font-bold text-accent">{p.elo}</td>
                    <td className="py-3 px-4 text-right text-green">{p.wins}</td>
                    <td className="py-3 px-4 text-right text-red">{p.losses}</td>
                    <td className="py-3 px-4 text-right text-muted">{p.draws}</td>
                    <td className="py-3 px-4 text-right text-muted">{p.gamesPlayed}</td>
                  </tr>
                ))}
                {players.length === 0 && (
                  <tr>
                    <td colSpan={7} className="py-12 text-center text-muted">
                      No players yet. Be the first to play!
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}

function RankIcon({ rank }: { rank: number }) {
  if (rank === 1) return <span className="text-yellow">🥇</span>
  if (rank === 2) return <span className="text-gray-400">🥈</span>
  if (rank === 3) return <span className="text-yellow-600">🥉</span>
  return null
}
