export interface AuthResponse {
  token: string
  username: string
}

export interface UserDto {
  id: string
  username: string
  elo: number
  gamesPlayed: number
  wins: number
  losses: number
  draws: number
  createdAt: string
}

export interface MatchDto {
  id: string
  status: 'WAITING' | 'IN_PROGRESS' | 'JUDGING' | 'COMPLETE' | 'ABANDONED'
  playerWhiteId: string
  playerWhiteUsername: string
  playerBlackId: string
  playerBlackUsername: string
  problemId: string
  problemTitle: string
  problemDifficulty: 'EASY' | 'MEDIUM' | 'HARD'
  problemStatement: string
  problemConstraints: string
  starterCodeJava: string
  startedAt: string
  endedAt: string | null
  winnerId: string | null
  eloDeltaWhite: number
  eloDeltaBlack: number
}

export interface SubmissionDto {
  id: string
  matchId: string
  userId: string
  username: string
  code: string
  language: string
  submittedAt: string
  aiCorrectnessScore: number | null
  aiQualityScore: number | null
  aiTotalScore: number | null
  aiFeedback: string | null
  aiVerdict: string | null
}

// WebSocket message payloads
export interface MatchFoundMessage {
  match: MatchDto
  opponentUsername: string
  deadlineEpochMs: number
}

export interface MatchResultMessage {
  winnerId: string | null
  winnerUsername: string | null
  eloDeltaWhite: number
  eloDeltaBlack: number
  whiteSubmission: SubmissionDto
  blackSubmission: SubmissionDto
}

export interface MatchStateMessage {
  matchId: string
  status: string
  event: 'OPPONENT_SUBMITTED' | 'JUDGING' | 'RESULT' | 'OPPONENT_DISCONNECTED'
  result: MatchResultMessage | null
}

export interface QueueStatusMessage {
  playersInQueue: number
}
