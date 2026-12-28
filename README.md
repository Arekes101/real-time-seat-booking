# Real-Time Seat Booking

[![CI](https://github.com/Arekes101/real-time-seat-booking/actions/workflows/ci.yml/badge.svg)](https://github.com/Arekes101/real-time-seat-booking/actions/workflows/ci.yml)

A seat booking system that cannot sell the same seat twice. When 100 people try to book one seat at the same moment, exactly one gets it. An automated test checks this on every push.

![Seat booking page](docs/home.png)

## How it works

```mermaid
flowchart LR
    Page[Web page] -- POST /book --> API[REST API]
    API -- keyed by seat --> B[(seat-bookings)]
    B --> C[Booking consumer]
    C -- conditional update --> DB[(PostgreSQL)]
    C --> R[(booking-results)]
    R --> N[Notifications]
    R --> A[Analytics]
```

Two things protect each seat:

1. **Order:** the seat ID is the Kafka message key, so all requests for one seat go to the same partition and are handled one by one.
2. **Database:** the seat is booked with `UPDATE … WHERE seat_id = ? AND status = 'AVAILABLE'`. Only one request can change the row. This holds even without Kafka, and has its own test.

Kafka can deliver a message more than once, so every booking has an ID. A repeated message gets its first outcome again instead of being processed twice.

Notifications and analytics read the results independently, so either can stop and catch up later.

**Built with:** Java 21, Spring Boot, Apache Kafka, PostgreSQL, plain HTML, CSS and JavaScript

## Run it

You need Docker with Compose.

```bash
docker compose up --build
```

Open http://localhost:8080. To see the race for yourself (needs `curl` and `jq`):

```bash
bash scripts/load-test.sh 5D
```

To run the app from source with JDK 21 or later:

```bash
docker compose up -d postgres kafka
./mvnw spring-boot:run      # mvnw.cmd on Windows
```

## API

| Method | Path | Action |
| --- | --- | --- |
| GET | `/seats` | List seats |
| GET | `/seats/{id}/status` | Read one seat |
| POST | `/book` | Request a seat with `{"seatId": "3A", "userId": "asha"}`; returns a `bookingId` |
| GET | `/book/{bookingId}` | Outcome of a request; 404 until it is processed |
| GET | `/book/stats` | Number of successful and failed bookings |
| POST | `/demo/notification/stop`, `/start` | Pause and resume notifications, only when `DEMO_ENABLED=true` |

## Test

```bash
./mvnw verify
```

Locally, the tests start their own Kafka broker and an in-memory database, so nothing else is needed. On GitHub they use PostgreSQL, and a second job runs the load test against the full Docker setup.

## Known limitations

- There is no sign-in: anyone can type any user ID.
- Bookings cannot be cancelled yet.
- The page asks for updates every three seconds rather than receiving them live.

## License

[MIT](LICENSE)
