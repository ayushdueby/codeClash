import { useEffect, useRef, useCallback } from 'react'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client'
import { getStoredToken } from '../store/auth'

type Handler = (body: unknown) => void

interface UseStompOptions {
  onMatchMessage?: Handler
  onQueueStatus?: Handler
  enabled?: boolean
}

// WS URL is always relative — works locally via Vite proxy and on Render same-origin
const WS_URL = () => new SockJS('/ws')

export function useStompClient({ onMatchMessage, onQueueStatus, enabled = true }: UseStompOptions) {
  const clientRef = useRef<Client | null>(null)
  const onMatchRef = useRef(onMatchMessage)
  const onQueueRef = useRef(onQueueStatus)

  // Keep handler refs fresh without recreating the client
  useEffect(() => { onMatchRef.current = onMatchMessage }, [onMatchMessage])
  useEffect(() => { onQueueRef.current = onQueueStatus }, [onQueueStatus])

  useEffect(() => {
    if (!enabled) return

    const token = getStoredToken()
    if (!token) return

    const client = new Client({
      webSocketFactory: WS_URL,
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 3000,
      onConnect: () => {
        // Subscribe to user-specific match messages
        client.subscribe('/user/queue/match', (msg) => {
          const body = JSON.parse(msg.body)
          onMatchRef.current?.(body)
        })
        // Subscribe to global queue status
        client.subscribe('/topic/queue-status', (msg) => {
          const body = JSON.parse(msg.body)
          onQueueRef.current?.(body)
        })
      },
      onStompError: (frame) => {
        console.error('STOMP error:', frame)
      },
    })

    client.activate()
    clientRef.current = client

    return () => {
      client.deactivate()
      clientRef.current = null
    }
  }, [enabled])

  const send = useCallback((destination: string, body?: unknown) => {
    clientRef.current?.publish({
      destination,
      body: body ? JSON.stringify(body) : '',
    })
  }, [])

  const joinQueue = useCallback(() => send('/app/matchmaking/join'), [send])
  const leaveQueue = useCallback(() => send('/app/matchmaking/leave'), [send])

  return { joinQueue, leaveQueue, send }
}
