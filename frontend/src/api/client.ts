import axios from 'axios'

/**
 * Centralized API client for session-based authentication
 * 
 * Session Authentication:
 * - Server creates session in Redis on login
 * - Server sends JSESSIONID cookie to browser
 * - Browser automatically includes JSESSIONID in subsequent requests
 * - Server validates session on each request
 * 
 * withCredentials: true
 * - Sends session cookies (JSESSIONID) with every request
 * - Required for session-based authentication
 * - Enables CORS with credentials
 * 
 * CSRF Protection:
 * - Disabled for API-only microservices architecture
 * - Session cookies use SameSite=Lax for basic protection
 * - For production with untrusted clients, consider JWT tokens
 */

const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true, // Include cookies in requests
  headers: {
    'Content-Type': 'application/json',
  },
})

// Optional: Add request/response interceptors for logging or error handling
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    // Handle common errors
    if (error.response?.status === 401) {
      console.log('Unauthorized - session may have expired')
    } else if (error.response?.status === 403) {
      console.log('Forbidden - you do not have permission')
    }
    return Promise.reject(error)
  }
)

export default apiClient

