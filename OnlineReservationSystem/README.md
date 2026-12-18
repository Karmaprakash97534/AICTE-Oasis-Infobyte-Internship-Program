# RailBook - Integrated Online Reservation System

Educational demo project: Spring Boot 3.4.2 + Java 17 + SQLite + HTML/CSS/JavaScript.

## Run in Eclipse
1. Import this folder as an Existing Maven Project.
2. Right-click project > Maven > Update Project.
3. Run `com.reservation.ReservationApiApplication` as Java Application.
4. Open http://localhost:8080/ in Chrome. Spring Boot serves the RailBook frontend and REST API from the same origin.

You can also run `mvn spring-boot:run` from this project directory.

## Demo account
- Username: `admin`
- Password: `admin123`

You can also create a new account using Sign in > Create an account. Usernames/emails must be unique; passwords must be at least 6 characters.

## API endpoints
- `GET /api/test` - API test
- `GET /api/trains` - list trains from SQLite
- `POST /api/auth/signup` - `{ "username":"name@example.com", "password":"secret123" }`
- `POST /api/auth/login` - same JSON shape
- `POST /api/reservations` - create a reservation (requires `userId` returned by login)
- `GET /api/reservations?userId=1` - bookings for a user
- `GET /api/reservations/{pnr}` - PNR lookup
- `PUT /api/reservations/{pnr}/cancel?userId=1` - cancel a user's reservation

The application uses the included `reservation.db` in the project working directory. Database initialization adds missing booking columns without deleting existing reservation records.

## Important limitations
This is a learning/demo application, not connected to Indian Railways, live train schedules, seat inventory, official PNR services, payment gateways, or production authentication. Passwords are hashed before storage, but this sample does not implement production-grade sessions/tokens, rate limiting, HTTPS, or password reset. Do not use real passwords or sensitive personal data.
