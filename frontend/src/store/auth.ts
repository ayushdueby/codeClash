// Simple module-level auth store (no external state library needed)
import { api } from '../api/client'
import type { AuthResponse } from '../api/types'

const TOKEN_KEY = 'cc_token'
const USER_KEY = 'cc_user'

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function getStoredUsername(): string | null {
  return localStorage.getItem(USER_KEY)
}

export function isLoggedIn(): boolean {
  return !!getStoredToken()
}

export async function login(username: string, password: string): Promise<AuthResponse> {
  const res = await api.post<AuthResponse>('/auth/login', { username, password })
  localStorage.setItem(TOKEN_KEY, res.token)
  localStorage.setItem(USER_KEY, res.username)
  return res
}

export async function register(username: string, password: string): Promise<AuthResponse> {
  const res = await api.post<AuthResponse>('/auth/register', { username, password })
  localStorage.setItem(TOKEN_KEY, res.token)
  localStorage.setItem(USER_KEY, res.username)
  return res
}

export function logout(): void {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}
