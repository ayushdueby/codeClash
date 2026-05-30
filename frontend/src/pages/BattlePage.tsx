import { useState, useEffect, useCallback, useRef } from 'react'
import { useParams, useLocation, useNavigate } from 'react-router-dom'
import Editor from '@monaco-editor/react'
import ReactMarkdown from 'react-markdown'
import { Navbar } from '../components/Navbar'
import { DifficultyBadge } from '../components/DifficultyBadge'
import { useStomp } from '../context/StompContext'
import { useCountdown } from '../hooks/useCountdown'
import { api } from '../api/client'
import type {
  MatchDto,
  MatchFoundMessage,
  MatchStateMessage,
  MatchResultMessage,
} from '../api/types'
import { getStoredUsername } from '../store/auth'

export function BattlePage() {
  const { id } = useParams<{ id: string }>()
  const location = useLocation()
  const navigate = useNavigate()

  const [match, setMatch] = useState<MatchDto | null>(
    (location.state as { matchFound?: MatchFoundMessage })?.matchFound?.match ?? null,
  )
  const [deadlineMs, setDeadlineMs] = useState<number | null>(
    (location.state as { matchFound?: MatchFoundMessage })?.matchFound?.deadlineEpochMs ?? null,
  )
  const [opponentUsername, setOpponentUsername] = useState<string>(
    (location.state as { matchFound?: MatchFoundMessage })?.matchFound?.opponentUsername ?? '',
  )

  const [code, setCode] = useState('')
  const [submitted, setSubmitted] = useState(false)
  const [opponentSubmitted, setOpponentSubmitted] = useState(false)
  const [phase, setPhase] = useState<'battle' | 'judging' | 'result' | 'abandoned'>('battle')
  const [result, setResult] = useState<MatchResultMessage | null>(null)
  const [submitError, setSubmitError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const countdown = useCountdown(deadlineMs)
  const username = getStoredUsername()!
  const codeRef = useRef(code)
  useEffect(() => { codeRef.current = code }, [code])

  // Load match if navigated directly (not from lobby)
  useEffect(() => {
    if (!match && id) {
      api.get<MatchDto>(`/matches/${id}`)
        .then(m => {
          setMatch(m)
          const dl = m.startedAt
            ? new Date(m.startedAt).getTime() + 15 * 60 * 1000
            : null
          setDeadlineMs(dl)
          const opp = m.playerWhiteUsername === username
            ? m.playerBlackUsername : m.playerWhiteUsername
          setOpponentUsername(opp)
        })
        .catch(console.error)
    }
  }, [id, match, username])

  // Set starter code once match loads
  useEffect(() => {
    if (match?.starterCodeJava && !code) {
      setCode(match.starterCodeJava)
    }
  }, [match, code])

  const handleMatchMessage = useCallback((body: unknown) => {
    const msg = body as MatchStateMessage
    if (msg.event === 'OPPONENT_SUBMITTED') setOpponentSubmitted(true)
    if (msg.event === 'JUDGING') setPhase('judging')
    if (msg.event === 'RESULT' && msg.result) {
      setResult(msg.result)
      setPhase('result')
    }
    if (msg.event === 'OPPONENT_DISCONNECTED') setPhase('abandoned')
  }, [])

  const { onMatch } = useStomp()
  useEffect(() => onMatch(handleMatchMessage), [onMatch, handleMatchMessage])

  const handleSubmit = async () => {
    if (!id || submitted || submitting) return
    setSubmitting(true)
    setSubmitError('')
    try {
      await api.post(`/matches/${id}/submit`, { code: codeRef.current })
      setSubmitted(true)
    } catch (err) {
      setSubmitError(err instanceof Error ? err.message : 'Submit failed')
    } finally {
      setSubmitting(false)
    }
  }

  if (!match) {
    return (
      <div className="min-h-screen flex flex-col bg-bg">
        <Navbar />
        <div className="flex-1 flex items-center justify-center text-muted">Loading match…</div>
      </div>
    )
  }

  if (phase === 'result' && result) {
    return <ResultView match={match} result={result} username={username} onHome={() => navigate('/')} />
  }

  if (phase === 'abandoned') {
    return (
      <div className="min-h-screen flex flex-col bg-bg">
        <Navbar />
        <div className="flex-1 flex flex-col items-center justify-center gap-4">
          <div className="text-4xl">🏳️</div>
          <h2 className="text-xl font-bold text-gray-100">Opponent disconnected</h2>
          <p className="text-muted text-sm">You win by forfeit!</p>
          <button onClick={() => navigate('/')} className="bg-accent text-white px-6 py-2 rounded font-semibold">
            Back to Lobby
          </button>
        </div>
      </div>
    )
  }

  const countdownColor = countdown && parseInt(countdown.split(':')[0]) < 5
    ? 'text-red' : 'text-green'

  return (
    <div className="min-h-screen flex flex-col bg-bg overflow-hidden" style={{ height: '100vh' }}>
      <Navbar />

      {/* Battle header */}
      <div className="bg-surface border-b border-border px-6 py-2 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <span className="text-gray-200 font-semibold text-sm">{match.problemTitle}</span>
          <DifficultyBadge difficulty={match.problemDifficulty} />
        </div>
        <div className="flex items-center gap-6 text-sm">
          <span className="text-muted">vs <span className="text-gray-200">{opponentUsername}</span></span>
          {opponentSubmitted && (
            <span className="text-yellow text-xs">⚡ Opponent submitted</span>
          )}
          {submitted && (
            <span className="text-green text-xs">✓ You submitted</span>
          )}
          {phase === 'judging' && (
            <span className="text-yellow text-xs animate-pulse">AI judging…</span>
          )}
          {countdown && (
            <span className={`font-mono font-bold ${countdownColor}`}>{countdown}</span>
          )}
        </div>
      </div>

      {/* Two-panel layout */}
      <div className="flex-1 flex overflow-hidden">
        {/* Problem statement */}
        <div className="w-2/5 border-r border-border overflow-y-auto p-6">
          <div className="prose-dark max-w-none">
            <ReactMarkdown>{match.problemStatement}</ReactMarkdown>
          </div>
          <div className="mt-4 pt-4 border-t border-border">
            <p className="text-xs text-muted font-semibold uppercase tracking-wider mb-1">Constraints</p>
            <p className="text-sm text-gray-400">{match.problemConstraints}</p>
          </div>
        </div>

        {/* Editor */}
        <div className="flex-1 flex flex-col">
          <div className="flex-1">
            <Editor
              height="100%"
              defaultLanguage="java"
              value={code}
              onChange={v => setCode(v ?? '')}
              theme="vs-dark"
              options={{
                fontSize: 14,
                minimap: { enabled: false },
                scrollBeyondLastLine: false,
                wordWrap: 'on',
                readOnly: submitted || phase !== 'battle',
              }}
            />
          </div>

          {/* Submit bar */}
          <div className="bg-surface border-t border-border px-4 py-3 flex items-center justify-between">
            <div className="text-xs text-muted">Java • Write your solution above</div>
            <div className="flex items-center gap-3">
              {submitError && (
                <span className="text-red text-xs">{submitError}</span>
              )}
              <button
                onClick={handleSubmit}
                disabled={submitted || submitting || phase !== 'battle'}
                className="bg-green/90 hover:bg-green disabled:opacity-40 text-black font-bold px-6 py-2 rounded text-sm transition-colors"
              >
                {submitting ? 'Submitting…' : submitted ? '✓ Submitted' : 'Submit'}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

function ResultView({
  match,
  result,
  username,
  onHome,
}: {
  match: MatchDto
  result: MatchResultMessage
  username: string
  onHome: () => void
}) {
  const isWhite = match.playerWhiteUsername === username
  const mySubmission = isWhite ? result.whiteSubmission : result.blackSubmission
  const oppSubmission = isWhite ? result.blackSubmission : result.whiteSubmission
  const myDelta = isWhite ? result.eloDeltaWhite : result.eloDeltaBlack

  const won = result.winnerUsername === username
  const draw = result.winnerUsername === null

  return (
    <div className="min-h-screen flex flex-col bg-bg">
      <Navbar />
      <div className="max-w-4xl mx-auto w-full px-6 py-10">
        {/* Result banner */}
        <div className={`rounded-lg border p-6 text-center mb-8 ${
          draw ? 'border-muted bg-panel' :
          won ? 'border-green/50 bg-green/5' : 'border-red/50 bg-red/5'
        }`}>
          <div className="text-5xl mb-3">{draw ? '🤝' : won ? '🏆' : '💀'}</div>
          <h2 className="text-2xl font-bold text-gray-100">
            {draw ? 'Draw!' : won ? 'You Win!' : 'You Lose'}
          </h2>
          <p className={`text-lg font-semibold mt-2 ${myDelta >= 0 ? 'text-green' : 'text-red'}`}>
            {myDelta >= 0 ? '+' : ''}{myDelta} Elo
          </p>
        </div>

        {/* Score cards */}
        <div className="grid grid-cols-2 gap-6 mb-8">
          <ScoreCard label="Your Result" submission={mySubmission} highlight={won} />
          <ScoreCard label={`${oppSubmission.username}'s Result`} submission={oppSubmission} highlight={!won && !draw} />
        </div>

        {/* AI reasoning */}
        <div className="bg-surface border border-border rounded-lg p-5 mb-8">
          <h3 className="text-sm font-semibold text-muted uppercase tracking-wider mb-3">AI Reasoning</h3>
          <p className="text-gray-300 text-sm leading-relaxed">
            {mySubmission.aiFeedback ?? 'No feedback available.'}
          </p>
        </div>

        <div className="text-center">
          <button onClick={onHome} className="bg-accent text-white px-8 py-3 rounded-lg font-semibold hover:bg-blue-600 transition-colors">
            Back to Lobby
          </button>
        </div>
      </div>
    </div>
  )
}

function ScoreCard({
  label,
  submission,
  highlight,
}: {
  label: string
  submission: { username: string; aiCorrectnessScore: number | null; aiQualityScore: number | null; aiTotalScore: number | null; aiFeedback: string | null }
  highlight: boolean
}) {
  return (
    <div className={`bg-surface border rounded-lg p-5 ${highlight ? 'border-green/50' : 'border-border'}`}>
      <h3 className="text-sm font-semibold text-gray-300 mb-4">{label}</h3>
      <div className="flex gap-4 mb-3">
        <ScorePill label="Correctness" value={submission.aiCorrectnessScore} />
        <ScorePill label="Quality" value={submission.aiQualityScore} />
        <ScorePill label="Total" value={submission.aiTotalScore} bold />
      </div>
      {submission.aiFeedback && (
        <p className="text-xs text-gray-400 leading-relaxed mt-3 border-t border-border pt-3">
          {submission.aiFeedback}
        </p>
      )}
    </div>
  )
}

function ScorePill({ label, value, bold }: { label: string; value: number | null; bold?: boolean }) {
  return (
    <div className="flex-1 bg-panel rounded p-2 text-center">
      <div className={`text-xl ${bold ? 'font-bold text-accent' : 'text-gray-100'}`}>
        {value ?? '—'}
      </div>
      <div className="text-xs text-muted mt-0.5">{label}</div>
    </div>
  )
}
