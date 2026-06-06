# SmartPark

A RESTful API for managing parking lots, and vehicles - built as a technical examination submission

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.0.6 |
| Persistence | Spring Data JPA + Hibernate |
| Database | H2 (in-memory) |
| Schema Migration | Flyway |
| Security | Spring Security + JWT |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5 + Mockito |
| Build Tool | Maven |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/example/parkinglot/
│   │   ├── config/          # Security, scheduler configuration
│   │   ├── controller/      # REST controllers
│   │   ├── dto/             # Request and response DTOs
│   │   ├── entity/          # JPA entities
│   │   ├── enums/           # Custom enums
│   │   ├── exception/       # Global exception handler
│   │   ├── mapper/          # Entity <-> DTO mapping
│   │   ├── repository/      # Spring Data JPA repositories
│   │   └── service/         # Business logic
│   └── resources/
│       ├── db/migration/    # Flyway migration scripts
│       └── application.yaml
└── test/
    └── java/com/example/parkinglot/
        ├── controller/      # WebMvcTest - validation tests
        └── service/         # Unit tests - business logic
```

---

## Getting Started

### Prerequisites

- Java 21

No database setup required. The application uses an **H2 in-memory database** that is created automatically on startup and seeded with dummy data via Flyway migrations.

### 1. Clone the repository

```bash
git clone https://github.com/eclespinosa/smartpark
cd smartpark
```

### 2. Run the application

```bash
./mvnw spring-boot:run

# or

mvnw.cmd spring-boot:run
```

The application starts on `http://localhost:8080`.

### 3. Verify it's running

```bash
curl http://localhost:8080/api/auth/health
```

### 4. Run tests

```bash
./mvnw test

# or

mvnw.cmd test
```

### H2 Console (optional)

The H2 web console is available at `http://localhost:8080/h2-console` for inspecting the in-memory database during development.

| Field | Value              |
|---|--------------------|
| JDBC URL | `jdbc:h2:mem:mydb` |
| Username | `sa`               |
| Password | `password`         |

---

## Authentication

All endpoints except `/api/auth/login` require a Bearer token.

### Login

```
POST /api/auth/login
```

```json
{
  "username": "admin",
  "password": "password123"
}
```

Response:

```json
{
  "token": "<jwt_token>"
}
```

Use the token in subsequent requests:

```
Authorization: Bearer <jwt_token>
```

---

## API Endpoints

A Postman collection (`ParkingLot.postman_collection.json`) is included in the repository. Import it into Postman to test all endpoints. The login request automatically sets the `jwt` collection variable for subsequent requests.

### Auth

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/api/auth/register` | Register a new user | No |
| POST | `/api/auth/login` | Authenticate and receive JWT token | No |

### Parking Lots

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/api/parking-lots` | Register a new parking lot | Yes |
| GET | `/api/parking-lots/status` | Get all parking lots with occupancy status | Yes |
| GET | `/api/parking-lots/{lotId}/status` | Get a single parking lot status | Yes |
| GET | `/api/parking-lots/{lotId}/vehicles` | Get vehicles currently parked in a lot | Yes |
| POST | `/api/parking-lots/check-in` | Check in a vehicle to a parking lot | Yes |
| POST | `/api/parking-lots/check-out` | Check out a vehicle and compute total cost | Yes |

### Vehicles

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/api/vehicles` | Register a new vehicle | Yes |

---

## Sample Requests

### Check-in

`POST /api/parking-lots/check-in`
```json
{
  "parkingLotId": "5304dfad-fd28-404f-9793-f5181af8483b",
  "licensePlate": "123-ABC"
}
```

### Check-out

`POST /api/parking-lots/check-out`
```json
{
  "licensePlate": "123-ABC"
}
```

### Register Vehicle

`POST /api/vehicles`
```json
{
  "licensePlate": "123-ABCD",
  "type": "CAR",
  "owner": "John Doe"
}
```

---

## Business Rules

- A vehicle cannot check in if it is already checked in
- A vehicle cannot check out if it has no active check-in
- A vehicle cannot check in to a lot that has reached maximum capacity
- Occupied spaces are incremented on check-in and decremented on check-out
- Total cost is computed as: `duration in minutes × cost per minute`
- Vehicles parked for more than **15 minutes** are automatically checked out by a background scheduler
    - max parking time can be modified by changing the property `app.parking.max-time` (in seconds):
```yaml
app:
  parking:
    max-time: 900
```

---

## Scheduler

The auto-checkout scheduler runs at a configurable interval:

```yaml
app:
  scheduler:
    auto-checkout:
      time: 60000
```

On each tick, it queries for all open parking logs older than 15 minutes and closes them automatically.

---

## Database

The schema is managed by Flyway and runs automatically on startup.

| Migration            | Description                                                        |
|----------------------|--------------------------------------------------------------------|
| `V1__init.sql`       | Creates `users`, `parking_lots`, `vehicles`, `parking_logs` tables |
| `V2__dummy_data.sql` | Inserts dummy data to each tables.                                 |

### Dummy Credentials

| Username | Password |
|---|---|
| admin | password123 |
| jdelacruz | password123 |
| msantos | password123 |
