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
Set the same `JWT_SECRET` in every service terminal. You can generate the value once
with `openssl rand -base64 48`; do not generate a different value for each service.

### JWT and API workflow (Postman)

All REST calls can go through `http://localhost:8000`. Register and log in without
a token:

1. `POST /api/auth/signup`

```json
{
  "username": "review-seller",
  "email": "seller@example.com",
  "password": "ReviewPass123",
  "role": "SELLER"
}
```

2. `POST /api/auth/login` with the same username/password. Copy the `token` from
the response.
3. For every subsequent request, add `Authorization: Bearer <token>` in Postman
under **Authorization → Bearer Token**.
4. `POST /api/auctions` with a valid end time and seller ID:

```json
{
  "productName": "Review item",
  "description": "Auction used for the review demo",
  "startingPrice": 100.0,
  "endTime": "2030-12-31T23:59:59",
  "sellerId": 1
}
```

5. Use the returned auction ID with `GET /api/auctions/{id}`, `PUT
   /api/auctions/{id}`, and `DELETE /api/auctions/{id}` to show CRUD behavior.
   The same token is required for auction, bid, and clearance APIs.

The bidding WebSocket is available directly at `ws://localhost:8003/ws`. Include
the same token in the STOMP `CONNECT` native header
`Authorization: Bearer <token>`, subscribe to `/topic/bids`, and send bids to
`/app/bid`. REST APIs are routed through the Gateway; the WebSocket endpoint is
currently exposed by the Bidding Service itself.

### Demonstrate Eureka load balancing

Start a second Auction Service instance in another terminal. Use the same
database, `JWT_SECRET`, and Eureka server, but a different local port:

```bash
SERVER_PORT=8005 JWT_SECRET='<same-secret>' ./mvnw spring-boot:run
```

Run this from `auction-service/`. Both instances register as `auction-service`.
In Eureka at `http://localhost:8761`, confirm two `AUCTION-SERVICE` instances,
then send repeated authenticated requests to `GET /api/auctions` through
`http://localhost:8000`. The Gateway's `lb://AUCTION-SERVICE` route selects a
healthy registered instance.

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

Run tests in each module (uses H2 test databases; PostgreSQL is not required):

```bash
for module in eureka-server api-gateway auth-service auction-service bidding-service clearance-service; do
  (cd "$module" && bash ./mvnw test) || exit 1
done
```

## Repository

https://github.com/Dhanush-123456/Bidding-auction-and-clearance
