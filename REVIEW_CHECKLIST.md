# Review Readiness Checklist

- [x] Use-case title and problem statement documented
- [x] Functional and non-functional requirements documented
- [x] Eureka discovery server implemented
- [x] Auth, auction, bidding, and clearance microservices identified
- [x] API Gateway routes all service families
- [x] REST APIs implemented
- [x] JWT signup/login and bearer-token protection for Gateway and service APIs
- [x] Auction create/read/update/delete with request validation and not-found handling
- [x] Eureka-backed `lb://` Gateway routes for all service APIs
- [x] Bidding STOMP CONNECT requires JWT authentication
- [x] WebSocket/STOMP real-time bidding implemented
- [x] Auction clearance service implemented
- [x] PostgreSQL runtime configuration provided
- [x] Docker Compose database setup provided
- [x] Test H2 isolation configured
- [x] LinkedIn article draft and DTI innovation section provided
- [x] GitHub repository link included

## Review Demonstration Order

1. Start Docker PostgreSQL.
2. Start Eureka and show registered applications.
3. Start Auth, Auction, Bidding, and Clearance services.
4. Open the API Gateway and demonstrate route access.
5. Create an auction through `/api/auctions`.
6. Place increasing bids through `/api/bids`.
7. Show STOMP `/topic/bids` delivery.
8. Demonstrate clearance through `/api/clearance/{auctionId}`.
9. Open Actuator health endpoints.
10. Run module test suites.

## Review 2: JWT, CRUD, and Load Balancing

1. Register a user and log in through `/api/auth`; copy the returned JWT.
2. Make an auction request without a token and show the `401` response.
3. Add the token as a Bearer token and demonstrate auction create, read, update,
   and delete. Use a valid auction end time and the seller's ID.
4. Start two Auction Service instances on ports `8002` and `8005`, both using the
   same Eureka server, database, and JWT secret. Confirm both registrations on
   Eureka, then call the Gateway URL repeatedly.
5. Connect to the bidding WebSocket with the JWT in the STOMP `CONNECT`
   `Authorization` header, subscribe to `/topic/bids`, and send to `/app/bid`.
