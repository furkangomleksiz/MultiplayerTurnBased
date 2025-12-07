import { useEffect, useRef, useState } from 'react'
import { useAuth } from '../context/AuthContext'

interface MatchmakingMessage {
  type: 'connected' | 'match_found'
  matchId: string | null
}

export function useMatchmakingWebSocket(onMatchFound: (matchId: string) => void) {
  const { user } = useAuth()
  const [isConnected, setIsConnected] = useState(false)
  const wsRef = useRef<WebSocket | null>(null)

  useEffect(() => {
    if (!user) return

    // Connect to WebSocket
    const ws = new WebSocket(`ws://localhost:8082/ws/matchmaking?userId=${user.id}`)
    wsRef.current = ws

    ws.onopen = () => {
      console.log('WebSocket connected')
      setIsConnected(true)
    }

    ws.onmessage = (event) => {
      try {
        const message: MatchmakingMessage = JSON.parse(event.data)
        console.log('WebSocket message:', message)

        if (message.type === 'match_found' && message.matchId) {
          onMatchFound(message.matchId)
        }
      } catch (error) {
        console.error('Error parsing WebSocket message:', error)
      }
    }

    ws.onerror = (error) => {
      console.error('WebSocket error:', error)
    }

    ws.onclose = () => {
      console.log('WebSocket disconnected')
      setIsConnected(false)
    }

    // Cleanup on unmount
    return () => {
      if (ws.readyState === WebSocket.OPEN) {
        ws.close()
      }
    }
  }, [user, onMatchFound])

  return { isConnected }
}

