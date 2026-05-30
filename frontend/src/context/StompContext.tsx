import {
  createContext,
  useContext,
  useEffect,
  useRef,
  ReactNode,
  useCallback,
} from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { getStoredToken } from '../store/auth'

type Handler = (body: unknown) => void

interface StompCtx {
  onMatch: (fn: Handler) => () => void
  onQueue: (fn: Handler) => () => void
  send: (dest: string, body?: unknown) => void
}

const Ctx = createContext<StompCtx | null>(null)

/**
 * Single STOMP client that lives at the authenticated-layout level.
 * Survives navigation between pages so a Lobby→Battle transition
 * never triggers a SessionDisconnectEvent on the server.
 */
export function StompProvider({ children }: { children: ReactNode }) {
  const clientRef = useRef<Client | null>(null)
  const matchHandlers = useRef<Set<Handler>>(new Set())
  const queueHandlers = useRef<Set<Handler>>(new Set())

  useEffect(() => {
    const token = getStoredToken()
    if (!token) return

    const client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 3000,
      onConnect: () => {
        client.subscribe('/user/queue/match', msg => {
          const body = JSON.parse(msg.body)
          matchHandlers.current.forEach(h => h(body))
        })
        client.subscribe('/topic/queue-status', msg => {
          const body = JSON.parse(msg.body)
          queueHandlers.current.forEach(h => h(body))
        })
      },
      onStompError: frame => console.error('STOMP error', frame),
    })

    client.activate()
    clientRef.current = client
    return () => { client.deactivate(); clientRef.current = null }
  }, [])

  const onMatch = useCallback((fn: Handler) => {
    matchHandlers.current.add(fn)
    return () => { matchHandlers.current.delete(fn) }
  }, [])

  const onQueue = useCallback((fn: Handler) => {
    queueHandlers.current.add(fn)
    return () => { queueHandlers.current.delete(fn) }
  }, [])

  const send = useCallback((dest: string, body?: unknown) => {
    clientRef.current?.publish({ destination: dest, body: body ? JSON.stringify(body) : '' })
  }, [])

  return <Ctx.Provider value={{ onMatch, onQueue, send }}>{children}</Ctx.Provider>
}

export function useStomp() {
  const ctx = useContext(Ctx)
  if (!ctx) throw new Error('useStomp must be inside StompProvider')
  return ctx
}
