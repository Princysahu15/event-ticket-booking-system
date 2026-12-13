# Event Ticket Booking System

A full-stack Event Ticket Booking System built using Java, Spring Boot, Spring Security, JWT, MySQL, React, and Tailwind CSS. The application allows users to discover events, book tickets, manage their bookings, and cancel reservations. Administrators can manage events, seats, and view all customer bookings.

## Features

### User Features
- User registration and login.
- JWT-based authentication.
- Secure password storage using BCrypt.
- Browse and search available events.
- Filter events by name, venue, category, date range, and ticket price.
- Book event tickets.
- View personal booking history.
- Cancel bookings before the event starts.
- Automatic seat restoration after cancellation.

### Admin Features
- Create, update, and delete events.
- Add seats to existing events.
- View all customer bookings.
- View customer names, email addresses, event details, ticket quantities, total prices, booking dates, and booking statuses.
- Role-based authorization for admin operations.

## Technology Stack

**Backend:** Java 17, Spring Boot, Spring Security, Spring Data JPA, JWT, Maven

**Database:** MySQL

**Frontend:** React, Vite, Tailwind CSS

**Testing:** JUnit, Mockito, Spring Boot Test, MockMvc

**Version Control:** Git and GitHub

## Project Structure

```text
Event-Ticket-Booking-System/
|
|-- backend/
|   |-- event-booking/
|       |-- src/
|       |   |-- main/
|       |   |   |-- java/com/eventbooking/
|       |   |   |-- resources/
|       |   |-- test/
|       |-- pom.xml
|
|-- frontend/
|   |-- src/
|   |-- public/
|   |-- package.json
|   |-- vite.config.js
|
|-- prompts/
|-- screenshots/
|-- README.md
|-- .gitignore
```

## Prerequisites

Install the following before running the project:

- Java 17
- MySQL 8 or compatible MySQL server
- Node.js 18 or later
- npm
- Git (optional)

## Database Setup

1. Start your MySQL server.
2. Create the database:

```sql
CREATE DATABASE event_booking_db;
```

3. Configure the following environment variables on your system:

```text
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_base64_encoded_secret
```

Use your own secure values. Never commit actual database credentials or JWT secrets to GitHub.

The JWT secret should be a sufficiently long Base64-encoded key suitable for HS256.

## Backend Setup

1. Open the project in Spring Tool Suite (STS) or your preferred Java IDE.
2. Open a terminal in:

```text
backend/event-booking
```

3. Run the backend tests:

**Windows:**

```cmd
mvnw.cmd clean test
```

**macOS/Linux:**

```bash
./mvnw clean test
```

4. Start the Spring Boot application:

**Windows:**

```cmd
mvnw.cmd spring-boot:run
```

**macOS/Linux:**

```bash
./mvnw spring-boot:run
```

The backend API runs at:

```text
http://localhost:8080
```

## Frontend Setup

1. Open the `frontend` folder in Visual Studio Code.
2. Open a terminal inside the frontend directory.
3. Install dependencies:

```bash
npm install
```

4. Start the development server:

```bash
npm run dev
```

5. Open the URL displayed in the terminal. Normally:

```text
http://localhost:5173
```

Make sure the backend is running before using the frontend.

## Main REST API Endpoints

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/events` | Authenticated |
| GET | `/api/events/{id}` | Authenticated |
| GET | `/api/events/search` | Authenticated |
| POST | `/api/events` | ADMIN |
| PUT | `/api/events/{id}` | ADMIN |
| DELETE | `/api/events/{id}` | ADMIN |
| POST | `/api/events/{id}/book` | Authenticated |
| POST | `/api/events/{id}/add-seats` | ADMIN |
| GET | `/api/bookings/me` | Authenticated |
| POST | `/api/bookings/{id}/cancel` | Authenticated booking owner |
| GET | `/api/bookings/admin/all` | ADMIN |

## Event Search Example

```http
GET /api/events/search?name=Java&venue=Jabalpur&category=Conference&startDate=2026-12-15T00:00:00&endDate=2026-12-20T23:59:59&minPrice=100&maxPrice=500
```

The search endpoint supports combined filters for event name, venue, category, date range, and ticket price range.

## Booking Rules

- Ticket quantity must be at least one.
- Users cannot book more tickets than the available seats.
- Events in the past cannot be booked.
- Each booking stores the ticket price and total price at booking time.
- Users can cancel only their own bookings.
- Cancellation is allowed only before the event starts.
- Cancelled bookings cannot be cancelled again.
- Available seats are restored after successful cancellation.
- Events with existing bookings cannot be deleted, preserving booking history.

## Testing

Backend tests are written using JUnit, Mockito, and Spring Boot Test.

The project follows a Test-Driven Development approach:

**RED → GREEN → REFACTOR**

- RED: Write a test that initially fails.
- GREEN: Implement the minimum code required to pass the test.
- REFACTOR: Improve the code while keeping all tests passing.

Run all backend tests using:

```cmd
mvnw.cmd clean test
```

**Final test report:** Update this section with the actual final test count and successful build result after running the complete test suite.

## Screenshots

Add actual application screenshots in the `screenshots/` directory.

Recommended screenshots:

1. Registration and Login
2. User Dashboard
3. Event Search and Filters
4. Event Booking
5. My Bookings
6. Booking Cancellation
7. Admin Event Management
8. Admin All Bookings Dashboard

Embed the screenshots here before final submission.

## My AI Usage

AI assistance was used during the development of this project for:

- Understanding and planning the Spring Boot backend architecture.
- Understanding REST API development and implementation.
- Writing and improving JUnit and Mockito test cases.
- Following the RED → GREEN → REFACTOR Test-Driven Development workflow.
- Debugging Java, Spring Boot, Spring Security, JWT, JPA, and REST API issues.
- Understanding role-based authorization and authentication.
- Developing and improving the React frontend.
- Integrating frontend components with backend REST APIs.
- Improving error handling and user experience.
- Reviewing project documentation and setup instructions.

AI-generated suggestions and code were reviewed, tested, and integrated during development. The developer is responsible for understanding and validating the final implementation.

The `prompts/` directory contains the AI conversation history and relevant development prompts used during the project.

## Important Notes

- Public registration assigns the USER role by default.
- Admin access must be configured securely.
- Admin operations are protected by backend role-based authorization.
- Never commit database credentials, JWT secrets, `.env` files, IDE metadata, or build output.
- Verify the complete frontend and backend integration before submission.

## Author

Developed as an Event Ticket Booking System project using Java Spring Boot and React.