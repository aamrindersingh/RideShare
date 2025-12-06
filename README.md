# RideShare Backend API

Spring Boot backend for a ride sharing application with JWT authentication and MongoDB.

## Setup

### Prerequisites
- Java 17+
- Maven 3.8+
- MongoDB Atlas account (or local MongoDB)

### Environment Variables

Copy `.env.example` to `.env` and configure:

```
MONGODB_URI=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/?retryWrites=true&w=majority
MONGODB_DATABASE=rideshare
JWT_SECRET=your-super-secret-key-change-this-in-production-min-32-chars
JWT_EXPIRATION=86400000
```

| Variable | Description |
|----------|-------------|
| `MONGODB_URI` | Atlas connection string (get from Atlas Dashboard → Connect → Drivers) |
| `MONGODB_DATABASE` | Database name |
| `JWT_SECRET` | Secret key for signing JWT (min 32 characters) |
| `JWT_EXPIRATION` | Token expiration in milliseconds (86400000 = 24 hours) |

### Getting MongoDB Atlas URI

1. Go to [MongoDB Atlas](https://cloud.mongodb.com)
2. Create a cluster (free tier works)
3. Click **Connect** → **Drivers**
4. Copy the connection string
5. Replace `<username>`, `<password>` with your DB user credentials

### Run

```bash
mvn spring-boot:run
```

Server starts at `http://localhost:8081`

---

## API Endpoints

### Auth (Public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login and get JWT |

### User Endpoints (ROLE_USER)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/rides` | Request a new ride |
| GET | `/api/v1/user/rides` | Get my rides |

### Driver Endpoints (ROLE_DRIVER)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/driver/rides/requests` | View pending ride requests |
| POST | `/api/v1/driver/rides/{rideId}/accept` | Accept a ride |

### Shared Endpoints (USER or DRIVER)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/rides/{rideId}/complete` | Complete a ride |

---

## Sample Requests

### Register User
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"1234","role":"ROLE_USER"}'
```

### Register Driver
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"driver1","password":"abcd","role":"ROLE_DRIVER"}'
```

### Login
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"1234"}'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1...",
  "username": "john",
  "role": "ROLE_USER"
}
```

### Create Ride (User)
```bash
curl -X POST http://localhost:8081/api/v1/rides \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <USER_TOKEN>" \
  -d '{"pickupLocation":"Koramangala","dropLocation":"Indiranagar"}'
```

### Get My Rides (User)
```bash
curl http://localhost:8081/api/v1/user/rides \
  -H "Authorization: Bearer <USER_TOKEN>"
```

### Get Pending Rides (Driver)
```bash
curl http://localhost:8081/api/v1/driver/rides/requests \
  -H "Authorization: Bearer <DRIVER_TOKEN>"
```

### Accept Ride (Driver)
```bash
curl -X POST http://localhost:8081/api/v1/driver/rides/{rideId}/accept \
  -H "Authorization: Bearer <DRIVER_TOKEN>"
```

### Complete Ride
```bash
curl -X POST http://localhost:8081/api/v1/rides/{rideId}/complete \
  -H "Authorization: Bearer <TOKEN>"
```

---

## Project Structure

```
src/main/java/org/example/rideshare/
├── model/          # Entity classes (User, Ride)
├── repository/     # MongoDB repositories
├── service/        # Business logic
├── controller/     # REST controllers
├── config/         # Security and JWT config
├── dto/            # Request/Response DTOs
├── exception/      # Custom exceptions and handlers
└── util/           # JWT utility
```

## Roles

- `ROLE_USER` - Passengers who can request rides
- `ROLE_DRIVER` - Drivers who can accept and complete rides

## Ride Status Flow

```
REQUESTED → ACCEPTED → COMPLETED
```

