# Architecture

The application is one Spring Boot server. It serves the web page and the REST API, and stores data in an H2 database file.

```mermaid
flowchart LR
    Browser["Browser<br/>HTML, CSS, JavaScript"] -->|"JSON over HTTP"| Controllers["Controllers<br/>REST API"]
    Controllers --> Service["BookingService<br/>booking rules"]
    Controllers --> Repositories["Repositories<br/>Spring Data JPA"]
    Service --> Repositories
    Repositories --> DB[("H2 database file")]
```

## Code structure

| Package or folder | Responsibility |
|---|---|
| `room` | Room entity, its repository and REST controller |
| `reservation` | Booking entity, its repository, business rules and REST controller |
| `common` | Turns exceptions into JSON error answers |
| `resources/static` | Web interface |

`RoomController` uses its repository directly because rooms need only simple checks. Bookings have more rules, so these are in a separate `BookingService`.

## Data model

```mermaid
erDiagram
    ROOMS ||--o{ BOOKINGS : has
    ROOMS {
        bigint id PK
        varchar name UK
        int capacity
    }
    BOOKINGS {
        bigint id PK
        bigint room_id FK
        varchar customer_name
        timestamp start_time
        timestamp end_time
    }
```

## Creating a booking

1. The browser sends `POST /api/bookings`.
2. Spring checks that all fields are filled in.
3. `BookingService` checks that the end is after the start and that the start is not in the past.
4. The service locks the room row in the database. A second request for the same room waits here, so two people cannot book the same time at once.
5. The service counts overlapping bookings. Two bookings overlap when each one starts before the other ends.
6. If there is an overlap, the server answers 409. Otherwise it saves the booking and answers 201.

## Decisions

- **H2 in a file.** Data survives a restart, and nobody has to install a database server. To move to PostgreSQL, add its driver and change the `spring.datasource` settings.
- **Web page inside the server.** One command starts everything, and the browser needs no CORS settings.
- **Rooms with bookings cannot be deleted.** The foreign key protects bookings from being left without a room.

## Limitations

There are no user accounts, so anyone who can open the application can cancel any booking.
