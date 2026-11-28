# Problem Analysis and Requirements

## Problem Statement

The system must support distributed real-time auction operations, including auction publication, competitive bidding, live bid propagation, authentication, service discovery, gateway access, and final clearance.

## Functional Requirements

- FR1: Users can sign up and log in.
- FR2: Authenticated identities receive a JWT and user roles are preserved.
- FR3: Sellers can create, view, update, and delete auctions.
- FR4: A buyer can place a bid only when it exceeds the current highest bid.
- FR5: Bid history is ordered from the highest amount downward.
- FR6: Real-time bids are published through WebSocket/STOMP.
- FR7: Expired or completed auctions can receive an award/no-bid clearance record.
- FR8: Eureka discovers and load-balances registered services.
- FR9: API Gateway provides one public entry point for all REST services.

## Non-Functional Requirements

- NFR1: Independent services with independent deployment units.
- NFR2: Spring Actuator health monitoring.
- NFR3: Password encryption with BCrypt.
- NFR4: H2 test isolation and PostgreSQL runtime persistence.
- NFR5: Clear API separation and validation boundaries.
- NFR6: Horizontal readiness through stateless REST and discovery-based routing.

## Domain Entities

- User: username, email, hashed password, role.
- Auction: product, description, start/end times, starting price, seller, status.
- Bid: auction ID, bidder username, amount, timestamp.
- ClearanceRecord: auction ID, winning bidder, winning amount, outcome, clearance time.

## Acceptance Criteria

- Eureka dashboard shows all running modules.
- Gateway routes `/api/auth/**`, `/api/auctions/**`, `/api/bids/**`, and `/api/clearance/**`.
- A bid lower than or equal to the current highest bid is rejected.
- A successful STOMP bid appears on `/topic/bids`.
- Module tests pass independently.
