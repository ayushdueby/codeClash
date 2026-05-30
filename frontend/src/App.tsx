import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { isLoggedIn } from './store/auth'
import { StompProvider } from './context/StompContext'
import { LoginPage } from './pages/LoginPage'
import { LobbyPage } from './pages/LobbyPage'
import { BattlePage } from './pages/BattlePage'
import { LeaderboardPage } from './pages/LeaderboardPage'
import { ProfilePage } from './pages/ProfilePage'

/** Wraps all authenticated routes in a single StompProvider so the
 *  WebSocket client survives navigation (Lobby → Battle → etc.) and
 *  never triggers a spurious disconnect event on the server. */
function AuthenticatedLayout() {
  return (
    <StompProvider>
      <Routes>
        <Route path="/" element={<LobbyPage />} />
        <Route path="/battle/:id" element={<BattlePage />} />
        <Route path="/leaderboard" element={<LeaderboardPage />} />
        <Route path="/profile/:username" element={<ProfilePage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </StompProvider>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route
          path="/*"
          element={isLoggedIn() ? <AuthenticatedLayout /> : <Navigate to="/login" replace />}
        />
      </Routes>
    </BrowserRouter>
  )
}
