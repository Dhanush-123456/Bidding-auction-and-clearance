# PS025 — Real-Time Distributed Bidding & Auction Clearance Engine

A Spring Boot microservices project for creating auctions, receiving bids, distributing real-time bid updates, authenticating users, and recording auction clearance outcomes.

## Architecture

- **Eureka Server** (`8761`) — service discovery
- **API Gateway** (`8000`) — single entry point and route aggregation
- **Auth Service** (`8001`) — signup, login, BCrypt passwords, JWT access tokens
- **Auction Service** (`8002`) — auction CRUD and active-auction APIs
- **Bidding Service** (`8003`) — bid validation, bid history, STOMP/WebSocket updates
- **Clearance Service** (`8004`) — final auction award/no-bid record
- **PostgreSQL** (`5432`) — persistent data

```text
Client / Demo UI
       |
  API Gateway
  / |  |  | \
Auth Auctions Bids Clearance
      | Eureka discovery
      \  WebSocket /topic/bids
```

## Technology and DTI Concepts

- Distributed microservices and service discovery
- API gateway routing and centralized entry point
- RESTful APIs and event-like real-time WebSocket communication
- Stateless JWT authentication
- Domain separation and independent databases
- Data integrity through highest-bid validation
- Container-ready PostgreSQL setup
- Observability through Spring Actuator health endpoints

## Run Locally

1. Start PostgreSQL:

```bash
docker compose up -d
```

The compose setup creates `auction_auth`, `auction_db`, `bidding_db`, and `clearance_db`.
The local database username/password default to `postgres`; override them with
`DB_USERNAME` and `DB_PASSWORD` for other environments.

2. Set a JWT signing key before starting the Auth Service. Use a unique random
value of at least 32 bytes and keep it out of Git:

```bash
export JWT_SECRET="$(openssl rand -base64 48)"
```

3. Start modules in this order, each in its own terminal:

```bash
cd eureka-server && bash ./mvnw spring-boot:run
cd api-gateway && bash ./mvnw spring-boot:run
cd auth-service && ./mvnw spring-boot:run
cd auction-service && bash ./mvnw spring-boot:run
cd bidding-service && bash ./mvnw spring-boot:run
cd clearance-service && bash ./mvnw spring-boot:run
```

Open Eureka at `http://localhost:8761` and the gateway health at `http://localhost:8000/actuator/health`.

## Core APIs

| Area | Method | Path | Purpose |
|---|---|---|---|
| Auth | POST | `/api/auth/signup` | Register user |
| Auth | POST | `/api/auth/login` | Generate JWT |
| Auction | POST | `/api/auctions` | Create auction |
| Auction | GET | `/api/auctions` | List auctions |
| Auction | GET | `/api/auctions/active` | List active auctions |
| Auction | PUT | `/api/auctions/{id}` | Update auction |
| Auction | DELETE | `/api/auctions/{id}` | Delete auction |
| Bid | POST | `/api/bids` | Place bid |
| Bid | GET | `/api/bids/{auctionId}` | Bid history |
| Clearance | POST | `/api/clearance/{auctionId}` | Record clearance |
| Clearance | GET | `/api/clearance/{auctionId}` | Retrieve clearance |

STOMP WebSocket endpoint: `ws://localhost:8003/ws`; subscription: `/topic/bids`; send destination: `/app/bid`.

## Tests

Run tests in each module:

```bash
for module in eureka-server api-gateway auth-service auction-service bidding-service clearance-service; do
  (cd "$module" && bash ./mvnw test) || exit 1
done
```

## Repository

https://github.com/Dhanush-123456/FSAD-End-sem-lab-exam
# Bidding-auction-and-clearance
