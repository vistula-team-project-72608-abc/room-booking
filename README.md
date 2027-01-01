# Room Booking

A web application for booking meeting rooms. Users add rooms, see the schedule for a day, book a free time and cancel bookings. The server refuses a booking that overlaps another one in the same room.

![Schedule for one day](docs/screenshots/schedule.png)

![Error for an overlapping booking](docs/screenshots/conflict.png)

## Technologies

- Java 17, Spring Boot 3 (Web, Data JPA, Validation)
- H2 database stored in a file
- HTML, CSS and JavaScript without frameworks
- JUnit 5 and MockMvc for tests, GitHub Actions for automatic builds

## Setup

You need JDK 17 or 21 and Maven 3.9 or newer. No separate database is needed.

```bash
git clone https://github.com/vistula-team-project-72608-abc/room-booking.git
cd room-booking
mvn spring-boot:run
```

Open <http://localhost:8080>.

In IntelliJ IDEA you can skip installing Maven: open the project folder, wait for the dependencies to load, and run `BookingApplication`.

Run the tests:

```bash
mvn test
```

Data is saved in the `data` folder and stays there after a restart. To start with an empty database, stop the application and delete that folder.

## REST API

| Method | Path | Description |
|---|---|---|
| GET | `/api/rooms` | List all rooms |
| GET | `/api/rooms/{id}` | Get one room |
| POST | `/api/rooms` | Create a room |
| PUT | `/api/rooms/{id}` | Change a room |
| DELETE | `/api/rooms/{id}` | Delete a room without bookings |
| GET | `/api/bookings` | List all bookings |
| GET | `/api/bookings?date=2027-01-15` | List the bookings of one day |
| POST | `/api/bookings` | Create a booking |
| DELETE | `/api/bookings/{id}` | Cancel a booking |

Example:

```bash
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{"roomId": 1, "customerName": "Anna", "startTime": "2027-01-15T10:00", "endTime": "2027-01-15T11:00"}'
```

Errors are returned as `{"error": "message"}` with status 400 (invalid data), 404 (not found) or 409 (conflict).

## Architecture

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Team

| Member | GitHub | Work |
|---|---|---|
| Student 72608 | @vistula-team-project-72608-abc | Project setup, automatic build, rooms API, web interface |
| Student 73174 | @vistula-team-project-73174-gul | Bookings API, tests, documentation |

Each part was developed in its own branch and merged through a Pull Request.
