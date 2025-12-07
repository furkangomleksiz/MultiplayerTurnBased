import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import apiClient from '../api/client'

interface LeaderboardEntry {
  playerId: string
  rating: number
  wins: number
  losses: number
  draws: number
}

function Leaderboard() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [leaderboard, setLeaderboard] = useState<LeaderboardEntry[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    if (!user) {
      navigate('/login')
      return
    }
    loadLeaderboard()
  }, [user, navigate])

  const loadLeaderboard = async () => {
    try {
      const response = await apiClient.get('/leaderboard/top?limit=20')
      setLeaderboard(response.data)
    } catch (error) {
      console.error('Error loading leaderboard:', error)
    } finally {
      setLoading(false)
    }
  }

  if (loading) {
    return <div style={{ padding: '2rem' }}>Loading leaderboard...</div>
  }

  return (
    <div style={{ padding: '2rem', maxWidth: '800px', margin: '0 auto' }}>
      <div style={{ marginBottom: '1rem' }}>
        <button onClick={() => navigate('/lobby')} style={{ padding: '0.5rem 1rem' }}>
          Back to Lobby
        </button>
      </div>

      <h1>Leaderboard</h1>

      <table style={{ width: '100%', borderCollapse: 'collapse', marginTop: '2rem' }}>
        <thead>
          <tr style={{ borderBottom: '2px solid #ccc' }}>
            <th style={{ padding: '0.5rem', textAlign: 'left' }}>Rank</th>
            <th style={{ padding: '0.5rem', textAlign: 'left' }}>Player</th>
            <th style={{ padding: '0.5rem', textAlign: 'left' }}>Rating</th>
            <th style={{ padding: '0.5rem', textAlign: 'left' }}>Wins</th>
            <th style={{ padding: '0.5rem', textAlign: 'left' }}>Losses</th>
            <th style={{ padding: '0.5rem', textAlign: 'left' }}>Draws</th>
          </tr>
        </thead>
        <tbody>
          {leaderboard.map((entry, index) => (
            <tr
              key={entry.playerId}
              style={{
                borderBottom: '1px solid #eee',
                backgroundColor: entry.playerId === user?.id ? '#e3f2fd' : 'transparent',
              }}
            >
              <td style={{ padding: '0.5rem' }}>{index + 1}</td>
              <td style={{ padding: '0.5rem' }}>
                {entry.playerId === user?.id ? `${entry.playerId} (You)` : entry.playerId}
              </td>
              <td style={{ padding: '0.5rem' }}>{entry.rating}</td>
              <td style={{ padding: '0.5rem' }}>{entry.wins}</td>
              <td style={{ padding: '0.5rem' }}>{entry.losses}</td>
              <td style={{ padding: '0.5rem' }}>{entry.draws}</td>
            </tr>
          ))}
        </tbody>
      </table>

      {leaderboard.length === 0 && (
        <p style={{ marginTop: '2rem', textAlign: 'center' }}>No players yet</p>
      )}
    </div>
  )
}

export default Leaderboard

