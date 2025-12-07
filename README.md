# Turn-Based Game Platform - Learning Monorepo

A complete microservices-based multiplayer turn-based game platform designed for learning microservices architecture patterns. This project demonstrates stateful authentication, service-to-service communication, API Gateway patterns, WebSockets, and event-driven architecture.

## Architecture Overview

This monorepo implements a distributed system with the following components:

### Backend Services (Java 21 + Spring Boot 3.x)

1. **Discovery Service (Eureka)** - Service registry for all microservices
2. **Auth Service** - Handles user authentication with stateful sessions (Spring Session + Redis)
3. **API Gateway** - Routes requests and validates sessions
4. **Matchmaking Service** - Manages matchmaking queue and publishes match events
5. **Game Service** - Manages game state and WebSocket connections for real-time gameplay
6. **Leaderboard Service** - Tracks player ratings and provides leaderboard endpoints

### Frontend (React + Vite + TypeScript)

- Login/Register pages
- Lobby (Find Match)
- Game Board (Tic-Tac-Toe with real-time updates)
- Leaderboard

### Infrastructure

- **PostgreSQL** - Separate database per service
- **Redis** - Session storage for stateful authentication
- **RabbitMQ** - Message broker for async event communication
- **Docker Compose** - Orchestrates all services

## How It Works

### Stateful Authentication Flow

1. **User Registration/Login**:
   - User registers/logs in via `/auth/register` or `/auth/login`
   - Auth Service validates credentials and creates a session in Redis
   - Spring Session issues a `JSESSIONID` cookie that is stored in Redis
   - The cookie is sent back to the client

2. **Session Validation via API Gateway**:
   - Every request (except `/auth/login` and `/auth/register`) goes through the API Gateway
   - The Gateway extracts the `JSESSIONID` cookie from the request
   - It forwards the cookie to Auth Service's `/auth/me` endpoint
   - If the session is valid (exists in Redis), Auth Service returns user info
   - Gateway injects `X-User-Id` header into the downstream request
   - If invalid, Gateway returns 401 Unauthorized

3. **Session Storage**:
   - Sessions are stored in Redis using Spring Session
   - Session data includes `userId` and `username`
   - Sessions expire after 1 hour of inactivity
   - The `JSESSIONID` cookie is HttpOnly and uses SameSite=Lax

### Matchmaking Flow

1. **User Requests Match**:
   - User clicks "Find Match" in the Lobby
   - Frontend calls `/matchmaking/find` via API Gateway
   - Gateway validates session and adds `X-User-Id` header

2. **Matchmaking Logic**:
   - Matchmaking Service maintains an in-memory queue
   - If queue is empty, user is added to queue
   - If another player is waiting, they are matched immediately
   - When matched, a `MatchCreatedEvent` is published to RabbitMQ fanout exchange

3. **Game Creation**:
   - Game Service listens to `match-created-queue` via RabbitMQ
   - When a `MatchCreatedEvent` is received, Game Service creates a new game record
   - Game state is stored in PostgreSQL

### Real-Time Gameplay

1. **WebSocket Connection**:
   - Frontend connects to `ws://localhost:8083/ws/game/{gameId}?userId={userId}`
   - Game Service's WebSocket handler maintains connections per game
   - When a player makes a move, it's sent via WebSocket

2. **Move Processing**:
   - Game Service validates the move (turn, position, game status)
   - Updates the game board state
   - Checks for win/draw conditions
   - Broadcasts updated game state to all connected WebSocket clients

3. **Game Completion**:
   - When a game finishes (win/draw), Game Service publishes a `GameFinishedEvent` to RabbitMQ
   - Leaderboard Service listens to this event and updates player ratings

### Event-Driven Communication

**Synchronous Communication**:
- API Gateway → Auth Service (session validation)
- Frontend → Backend services (REST API calls)

**Asynchronous Communication**:
- Matchmaking Service → Game Service (`MatchCreatedEvent` via RabbitMQ)
- Game Service → Leaderboard Service (`GameFinishedEvent` via RabbitMQ)

**RabbitMQ Exchanges**:
- `match-exchange` (fanout) - Routes match.created events
- `game-exchange` (fanout) - Routes game.finished events

## Getting Started

### Prerequisites

- Docker and Docker Compose
- Java 21 (for local development)
- Maven 3.9+ (for local development)
- Node.js 20+ (for local frontend development)

### Running with Docker Compose

1. **Start all services**:
   ```bash
   docker-compose up --build
   ```

2. **Access the application**:
   - Frontend: http://localhost:5173
   - API Gateway: http://localhost:8080
   - Eureka Dashboard: http://localhost:8761
   - RabbitMQ Management: http://localhost:15672 (guest/guest)

3. **Test the flow**:
   - Register two users
   - Login with both users in different browsers/incognito windows
   - Click "Find Match" with both users
   - Play Tic-Tac-Toe in real-time
   - Check the leaderboard

### Local Development

#### Backend Services

Each service can be run independently:

```bash
cd backend/auth-service
mvn spring-boot:run
```

Make sure infrastructure services are running:
- Redis: `docker run -p 6379:6379 redis:7-alpine`
- RabbitMQ: `docker run -p 5672:5672 -p 15672:15672 rabbitmq:3-management-alpine`
- PostgreSQL: `docker run -p 5432:5432 -e POSTGRES_PASSWORD=pass postgres:15-alpine`

#### Frontend

```bash
cd frontend
npm install
npm run dev
```

## Project Structure

```
turnbased-game-platform/
├── backend/
│   ├── common/                    # Shared event classes
│   ├── discovery-service/         # Eureka server
│   ├── auth-service/              # Authentication & session management
│   ├── api-gateway/               # API Gateway with session validation
│   ├── matchmaking-service/       # Matchmaking queue & events
│   ├── game-service/              # Game logic & WebSocket
│   └── leaderboard-service/       # Ratings & leaderboard
├── frontend/                      # React + Vite + TypeScript
├── docker-compose.yml             # Docker orchestration
└── README.md                      # This file
```

## Key Learning Points

### 1. Stateful vs Stateless Authentication
- **Stateful**: Sessions stored in Redis, validated on each request
- **Benefits**: Can revoke sessions, track active users, simpler logout
- **Trade-offs**: Requires Redis, session affinity in load balancing

### 2. API Gateway Pattern
- Single entry point for all client requests
- Centralized cross-cutting concerns (auth, CORS, routing)
- Service discovery integration (Eureka)

### 3. Service-to-Service Communication
- **Sync**: REST calls via Feign/WebClient (Gateway → Auth Service)
- **Async**: Message queues via RabbitMQ (Matchmaking → Game → Leaderboard)
- **When to use each**: Sync for immediate responses, async for decoupled events

### 4. Event-Driven Architecture
- Services publish events without knowing consumers
- Loose coupling between services
- Scalable and resilient (events can be retried)

### 5. WebSockets for Real-Time Updates
- Bidirectional communication for game moves
- Broadcast updates to all connected clients
- State synchronization between players

### 6. Database Per Service
- Each service has its own PostgreSQL database
- Data isolation and independent scaling
- Service boundaries are clear

## API Endpoints

### Auth Service (via Gateway)
- `POST /auth/register` - Register new user
- `POST /auth/login` - Login and create session
- `POST /auth/logout` - Logout and invalidate session
- `GET /auth/me` - Get current user (used by Gateway)

### Matchmaking Service (via Gateway)
- `POST /matchmaking/find` - Join matchmaking queue
- `POST /matchmaking/cancel` - Leave queue

### Game Service (via Gateway)
- `GET /game/{gameId}` - Get game state
- `POST /game/{gameId}/move` - Make a move (also via WebSocket)
- `WS /ws/game/{gameId}?userId={userId}` - WebSocket connection

### Leaderboard Service (via Gateway)
- `GET /leaderboard/top?limit=20` - Get top players
- `GET /leaderboard/player/{playerId}` - Get player rating

## Configuration

### Session Configuration
- Session timeout: 1 hour
- Cookie name: `JSESSIONID`
- Storage: Redis
- Cookie settings: HttpOnly, SameSite=Lax

### Database Migrations
- Flyway is used for database migrations
- Migrations are in `src/main/resources/db/migration/`
- Run automatically on service startup

### CORS
- Frontend origin: `http://localhost:5173`
- Credentials: enabled
- Configured in API Gateway

## Troubleshooting

### Services not starting
- Check Docker logs: `docker-compose logs [service-name]`
- Ensure all infrastructure services are running (Redis, RabbitMQ, PostgreSQL)
- Check Eureka dashboard to see registered services

### Session validation failing
- Verify Redis is running and accessible
- Check that cookies are being sent (use browser dev tools)
- Verify API Gateway can reach Auth Service

### WebSocket connection issues
- Ensure Game Service is running on port 8083
- Check browser console for WebSocket errors
- Verify CORS settings allow WebSocket connections

### RabbitMQ events not being received
- Check RabbitMQ Management UI (http://localhost:15672)
- Verify queues are bound to exchanges
- Check service logs for RabbitMQ connection errors

## Future Enhancements

- Add more game types beyond Tic-Tac-Toe
- Implement reconnection logic for WebSocket
- Add rate limiting to API Gateway
- Implement circuit breakers for service calls
- Add distributed tracing (Zipkin/Jaeger)
- Add monitoring and metrics (Prometheus/Grafana)
- Implement game replay functionality
- Add chat functionality via WebSocket

## License

This project is for educational purposes.

