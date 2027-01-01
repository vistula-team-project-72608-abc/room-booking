package com.example.booking.reservation;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findAllByOrderByStartTime();

    /** Bookings of all rooms that touch the period. */
    @Query("select b from Booking b where b.startTime < :end and b.endTime > :start order by b.startTime")
    List<Booking> findInPeriod(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    /**
     * Two periods overlap when each one starts before the other one ends.
     * A booking that starts exactly when another ends does not overlap.
     */
    @Query("select count(b) from Booking b "
            + "where b.room.id = :roomId and b.startTime < :end and b.endTime > :start")
    long countOverlaps(@Param("roomId") Long roomId,
                       @Param("start") LocalDateTime start,
                       @Param("end") LocalDateTime end);
}
