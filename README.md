# Event Ticket Booking System – Backend

A RESTful backend application for an online Event Ticket Booking System, built using Java and Spring Boot. It provides secure authentication, event management, ticket booking, booking history, and cancellation functionality.

## Live Application
- https://event-booking-system-frontend-nine.vercel.app/
  
## Technology Stack

- Java 21
- Spring Boot 4
- Spring Data JPA
- Spring Security
- JWT Authentication
- BCrypt Password Encryption
- MySQL / TiDB Cloud
- Maven
- Hibernate
- Jakarta Bean Validation

## Features

### 1. Authentication and Authorization
- User registration and login.
- JWT-based authentication.
- Password encryption using BCrypt.
- Role-based authorization (USER and ADMIN).
- Protected REST API endpoints.

### 2. Event Management
- Create, update, and delete events (ADMIN).
- View all upcoming events.
- View event details.
- Search events by keyword and venue.
- Filter by category, date, and ticket price.
- Upload and update event images.
- Add additional seats to existing events.

### 3. Ticket Booking
- Book tickets for available events.
- Check ticket availability before booking.
- Automatically calculate total booking amount.
- Prevent overbooking using database row-level locking.
- Maintain booking history.

### 4. Booking Management
- View personal booking history.
- View individual booking details.
- Cancel bookings.
- Restore available seats after cancellation.
- Prevent duplicate cancellation.
- Admin access to all bookings.

## API Endpoints

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register user |
| POST | `/api/auth/login` | User login |

### Events

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/events` | Get all events |
| GET | `/api/events/{id}` | Get event by ID |
| POST | `/api/events` | Create event (ADMIN) |
| PUT | `/api/events/{id}` | Update event (ADMIN) |
| DELETE | `/api/events/{id}` | Delete event (ADMIN) |
| GET | `/api/events/search` | Search and filter events |
| POST | `/api/events/with-image` | Create event with image |
| PUT | `/api/events/{id}/with-image` | Update event with image |
| POST | `/api/events/{id}/add-seats` | Add seats (ADMIN) |

### Bookings

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/bookings` | Book tickets |
| GET | `/api/bookings/my` | Get my bookings |
| GET | `/api/bookings/{id}` | Get booking details |
| PUT | `/api/bookings/{id}/cancel` | Cancel booking |
| GET | `/api/bookings/admin/all` | Get all bookings (ADMIN) |

Protected endpoints require a JWT Bearer Token.

## Local Installation and Setup

### Prerequisites
- JDK 21
- Maven
- MySQL 8 or compatible database
- Git

### 1. Clone the repository

```bash
git clone https://github.com/adarsh123-dev/event-booking-system---backend.git
cd event-booking-system---backend
```

### 2. Configure environment variables

Configure the following environment variables:

```properties
DB_URL=jdbc:mysql://localhost:3306/event_booking_db
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
APP_JWT_SECRET=your_secure_jwt_secret
```

Use your own database credentials and a strong JWT secret. Never commit real credentials or secrets to GitHub.

### 3. Run the application

```bash
mvn spring-boot:run
```

Backend runs locally at:

```text
http://localhost:8091
```

## Database

Database name:

```sql
CREATE DATABASE event_booking_db;
```

Hibernate/JPA manages the application entities and database tables.

## Booking Concurrency

The booking service uses transactional database operations and a native SQL `SELECT ... FOR UPDATE` query to lock an event row during booking. This helps prevent multiple users from booking the same remaining seats simultaneously.

## Project Structure

```text
src/main/java/com/incubyte/event_booking_system/
│
├── config/
├── controller/
├── dto/
├── entity/
├── exception/
├── repository/
├── security/
└── service/
```

## Deployment

- Backend hosting: Render
- Database hosting: TiDB Cloud
- Version control: GitHub

**Note:** Uploaded files on Render's temporary filesystem may not survive restarts or redeployments. Persistent image storage should be configured for production use.

## Future Improvements

- Cloud-based image storage.
- Automated unit and integration testing.
- Improved logging and monitoring.
- Docker-based deployment.
- CI/CD pipeline.
- Performance optimization.

---

Developed as a full-stack learning project using Java, Spring Boot, and modern web technologies.
