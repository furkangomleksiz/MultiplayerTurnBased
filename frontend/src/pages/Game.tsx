import { useState, useEffect, useRef } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import apiClient from '../api/client'

const WS_BASE_URL = 'ws://localhost:8083'

interface GameState {
  id: string
  matchId: string
  player1Id: string
  player2Id: string
  currentTurn: string
  board: string
  winnerId: string | null
  status: string
}

function Game() {
  const { gameId, matchId } = useParams<{ gameId?: string; matchId?: string }>()
  const { user } = useAuth()
  const navigate = useNavigate()
  const [gameState, setGameState] = useState<GameState | null>(null)
  const wsRef = useRef<WebSocket | null>(null)
  const identifier = gameId || matchId

  useEffect(() => {
    if (!user) {
      navigate('/login')
      return
    }

    if (!identifier) {
      navigate('/lobby')
      return
    }

    // Load initial game state first
    loadGameState()
  }, [identifier, user, navigate])

  useEffect(() => {
    // Connect to WebSocket after gameState is loaded
    if (gameState?.id && user) {
      const ws = new WebSocket(`${WS_BASE_URL}/ws/game/${gameState.id}?userId=${user.id}`)
      wsRef.current = ws

      ws.onmessage = (event) => {
        const data = JSON.parse(event.data)
        setGameState(data)
      }

      ws.onerror = (error) => {
        console.error('WebSocket error:', error)
      }

      ws.onclose = () => {
        console.log('WebSocket closed')
      }

      return () => {
        ws.close()
      }
    }
  }, [gameState?.id, user])

  const loadGameState = async () => {
    try {
      let response
      if (gameId) {
        response = await apiClient.get(`/game/${gameId}`)
      } else if (matchId) {
        response = await apiClient.get(`/game/match/${matchId}`)
      } else {
        return
      }
      setGameState(response.data)
    } catch (error) {
      console.error('Error loading game state:', error)
    }
  }

  const makeMove = (position: number) => {
    if (!gameState || !wsRef.current || !gameState.id) return
    if (gameState.status !== 'IN_PROGRESS') return
    if (gameState.currentTurn !== user?.id) return
    if (gameState.board[position] !== ' ') return

    wsRef.current.send(JSON.stringify({ position }))
  }

  const renderBoard = () => {
    if (!gameState) return null

    const board = gameState.board.split('')
    return (
      <div
        style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(3, 100px)',
          gap: '5px',
          margin: '2rem auto',
          width: 'fit-content',
        }}
      >
        {board.map((cell, index) => (
          <button
            key={index}
            onClick={() => makeMove(index)}
            disabled={
              cell !== ' ' ||
              gameState.status !== 'IN_PROGRESS' ||
              gameState.currentTurn !== user?.id
            }
            style={{
              width: '100px',
              height: '100px',
              fontSize: '2rem',
              border: '1px solid #ccc',
              backgroundColor: cell === ' ' ? '#fff' : '#f0f0f0',
              cursor: cell === ' ' && gameState.currentTurn === user?.id ? 'pointer' : 'default',
            }}
          >
            {cell === ' ' ? '' : cell}
          </button>
        ))}
      </div>
    )
  }

  if (!gameState) {
    return <div style={{ padding: '2rem' }}>Loading game...</div>
  }

  const isPlayer1 = gameState.player1Id === user?.id
  const isPlayer2 = gameState.player2Id === user?.id
  const mySymbol = isPlayer1 ? 'X' : isPlayer2 ? 'O' : null
  const isMyTurn = gameState.currentTurn === user?.id

  return (
    <div style={{ padding: '2rem', maxWidth: '600px', margin: '0 auto' }}>
      <div style={{ marginBottom: '1rem' }}>
        <button onClick={() => navigate('/lobby')} style={{ padding: '0.5rem 1rem' }}>
          Back to Lobby
        </button>
      </div>

      <h1>Game {gameState.id || identifier}</h1>

      <div style={{ marginBottom: '1rem' }}>
        <p>You are: {mySymbol}</p>
        <p>
          Current turn:{' '}
          {isMyTurn ? 'You' : gameState.currentTurn === gameState.player1Id ? 'Player 1 (X)' : 'Player 2 (O)'}
        </p>
        {gameState.status === 'FINISHED' && (
          <p>
            {gameState.winnerId === null
              ? 'Draw!'
              : gameState.winnerId === user?.id
              ? 'You won!'
              : 'You lost!'}
          </p>
        )}
      </div>

      {renderBoard()}

      {gameState.status === 'FINISHED' && (
        <div style={{ marginTop: '2rem' }}>
          <button
            onClick={() => navigate('/lobby')}
            style={{ padding: '0.5rem 1rem' }}
          >
            Return to Lobby
          </button>
        </div>
      )}
    </div>
  )
}

export default Game

