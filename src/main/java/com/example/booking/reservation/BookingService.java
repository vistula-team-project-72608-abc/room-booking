package com.example.booking.reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.example.booking.room.Room;
import com.example.booking.room.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Business rules for bookings. */
@Service
public class BookingService {

    private final BookingRepository bookings;
    private final RoomRepository rooms;

    public BookingService(BookingRepository bookings, RoomRepository rooms) {
        this.bookings = bookings;
        this.rooms = rooms;
    }

    /** Returns the bookings of one day, or all bookings when date is null. */
    public List<Booking> find(LocalDate date) {
        if (date == null) {
            return bookings.findAllByOrderByStartTime();
        }
        return bookings.findInPeriod(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
    }

    @Transactional
    public Booking create(BookingRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }
        if (request.startTime().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start time cannot be in the past");
        }

        Room room = rooms.findAndLock(request.roomId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));

        if (bookings.countOverlaps(room.getId(), request.startTime(), request.endTime()) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The room is already booked for this time");
        }

        return bookings.save(new Booking(
                room, request.customerName().trim(), request.startTime(), request.endTime()));
    }

    public void cancel(Long id) {
        if (!bookings.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found");
        }
        bookings.deleteById(id);
    }
}
