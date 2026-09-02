# Real-Time Seat Booking System

A real-time seat booking application demonstrating asynchronous event processing and concurrency control. The system leverages Apache Kafka to process booking requests, decouple independent services (notifications, analytics), and guarantee strict protection against double-booking through partition routing and database-level conditional updates.

## Architecture & Concurrency Model

The application resolves concurrent booking conflicts using a two-tiered approach:

1. **Kafka Ordering:** Booking requests use the `seatId` as the Kafka message key. This ensures all requests for a specific seat are routed to the same partition and processed sequentially.
2. **Conditional Database Updates:** The persistence layer executes `UPDATE seat SET status = 'BOOKED' WHERE seat_id = ? AND status = 'AVAILABLE'`. Only the first sequentially processed request successfully mutates the state; subsequent requests fail harmlessly.

Independent consumer groups (`notification-service`, `analytics-service`) consume from the `booking-results` topic, allowing components to scale, fail, and recover independently.

## Tech Stack

* **Backend:** Java 21+, Spring Boot, Spring Data JPA, REST API
* **Event Streaming:** Apache Kafka, Docker (for local broker)
* **Database:** H2 (In-Memory)
* **Frontend:** HTML5, CSS, Vanilla JavaScript

## Getting Started

### Prerequisites

* Java 21+ and Maven
* Docker Desktop (for Kafka)
* Git

### Installation & Execution

1. **Clone the repository**
```bash
git clone https://github.com/YOUR_USERNAME/real-time-seat-booking.git
cd real-time-seat-booking

```


2. **Start the Kafka Broker**
```bash
docker compose up -d

```


3. **Run the Spring Boot Backend**
```bash
# Windows
mvnw.cmd spring-boot:run
# Mac/Linux
./mvnw spring-boot:run

```


*The backend and H2 console (`/h2-console`) run on `http://localhost:8080`.*
4. **Launch the Frontend**
Open `frontend/index.html` directly in your web browser.

## REST API Endpoints

| Method | Endpoint | Description | Payload / Response Example |
| --- | --- | --- | --- |
| **GET** | `/seats` | Fetch all seats | Array of seat objects |
| **GET** | `/seats/{id}/status` | Get specific seat status | `{"status": "AVAILABLE"}` |
| **POST** | `/book` | Submit booking request | Req: `{"seatId": "3A", "userId": "user123"}` |
| **GET** | `/book/stats` | View booking analytics | `{"totalBookings": 4, "failedBookings": 6}` |
| **POST** | `/demo/notification/stop` | Stop notification consumer | Demo endpoint for Kafka resilience |
| **POST** | `/demo/notification/start` | Resume notification consumer | Demonstrates processing of pending messages |

## Kafka Topology

* `seat-bookings`: Ingestion topic for incoming API requests. Keyed by `seatId` to preserve event ordering per seat.
* `booking-results`: Emits the final `SUCCESS` or `FAILED` state of a booking attempt. Consumed independently by analytics and notification services.

## Project Structure

```text
real-time-seat-booking/
├── frontend/             # Client-side HTML/CSS/JS
├── src/main/java/.../
│   ├── controller/       # REST API endpoints
│   ├── kafka/            # Producers and Consumer listeners
│   ├── model/            # Entities (Seat, Booking, Analytics)
│   ├── repository/       # Spring Data JPA interfaces
│   └── service/          # Core business logic and conditional updates
├── docker-compose.yml    # Kafka infrastructure
└── pom.xml               # Maven dependencies

```
