interface Props {
  difficulty: 'EASY' | 'MEDIUM' | 'HARD'
}

const colors = {
  EASY: 'text-green border-green',
  MEDIUM: 'text-yellow border-yellow',
  HARD: 'text-red border-red',
}

export function DifficultyBadge({ difficulty }: Props) {
  return (
    <span className={`text-xs font-semibold border px-2 py-0.5 rounded ${colors[difficulty]}`}>
      {difficulty}
    </span>
  )
}
