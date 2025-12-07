import { useState, useEffect, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import apiClient from '../api/client'
import { useMatchmakingWebSocket } from '../hooks/useMatchmakingWebSocket'

function Lobby() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [status, setStatus] = useState<'idle' | 'searching' | 'matched'>('idle')

  useEffect(() => {
    if (!user) {
      navigate('/login')
    }
  }, [user, navigate])

  // Handle match found via WebSocket
  const handleMatchFound = useCallback((matchId: string) => {
    console.log('Match found:', matchId)
    setStatus('matched')
    // Wait a moment for game to be created, then navigate
    setTimeout(() => {
      navigate(`/game/match/${matchId}`)
    }, 1000)
  }, [navigate])

  // Connect to WebSocket for real-time match notifications
  const { isConnected } = useMatchmakingWebSocket(handleMatchFound)

  const findMatch = async () => {
    setStatus('searching')
    try {
      const response = await apiClient.post('/matchmaking/find', {})
      
      if (response.data.status === 'matched') {
        // Instantly matched! Handle it immediately
        handleMatchFound(response.data.matchId)
      }
      // If status is 'waiting', the WebSocket will notify us when matched
    } catch (error) {
      console.error('Error finding match:', error)
      setStatus('idle')
    }
  }

  const handleLogout = async () => {
    await logout()
    navigate('/login')
  }

  if (!user) {
    return null
  }

  return (
    <div style={{ padding: '2rem', maxWidth: '600px', margin: '0 auto' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '2rem' }}>
        <div>
          <h1>Lobby</h1>
          <div style={{ fontSize: '0.8rem', color: isConnected ? '#00ff00' : '#ff0000' }}>
            {isConnected ? '● Connected' : '● Disconnected'}
          </div>
        </div>
        <div>
          <span style={{ marginRight: '1rem' }}>Welcome, {user.username}</span>
          <button onClick={handleLogout} style={{ padding: '0.5rem 1rem' }}>
            Logout
          </button>
        </div>
      </div>

      <div style={{ marginBottom: '2rem' }}>
        {status === 'idle' && (
          <button
            onClick={findMatch}
            style={{ padding: '1rem 2rem', fontSize: '1.2rem' }}
          >
            Find Match
          </button>
        )}
        {status === 'searching' && (
          <div>
            <p>Searching for opponent...</p>
            <button
              onClick={async () => {
                try {
                  await apiClient.post('/matchmaking/cancel', {})
                  setStatus('idle')
                } catch (error) {
                  console.error('Error canceling matchmaking:', error)
                }
              }}
              style={{ padding: '0.5rem 1rem', marginTop: '1rem' }}
            >
              Cancel
            </button>
          </div>
        )}
        {status === 'matched' && (
          <div>
            <p>Match found! Starting game...</p>
          </div>
        )}
      </div>

      <div>
        <button
          onClick={() => navigate('/leaderboard')}
          style={{ padding: '0.5rem 1rem' }}
        >
          View Leaderboard
        </button>
      </div>
    </div>
  )
}

export default Lobby

