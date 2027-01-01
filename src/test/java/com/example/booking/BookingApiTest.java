package com.example.booking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.booking.reservation.BookingRepository;
import com.example.booking.room.Room;
import com.example.booking.room.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class BookingApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private RoomRepository rooms;
    @Autowired
    private BookingRepository bookings;

    private Long roomId;

    @BeforeEach
    void prepareData() {
        bookings.deleteAll();
        rooms.deleteAll();
        roomId = rooms.save(new Room("Room A", 6)).getId();
    }

    @Test
    void createsBookingAndShowsItOnItsDay() throws Exception {
        book("2099-01-15T10:00", "2099-01-15T11:00").andExpect(status().isCreated());

        mvc.perform(get("/api/bookings").param("date", "2099-01-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].room.name").value("Room A"))
                .andExpect(jsonPath("$[0].customerName").value("Anna"));
        mvc.perform(get("/api/bookings").param("date", "2099-01-16"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void rejectsOverlappingBooking() throws Exception {
        book("2099-01-15T10:00", "2099-01-15T11:00").andExpect(status().isCreated());
        book("2099-01-15T10:30", "2099-01-15T11:30").andExpect(status().isConflict());
    }

    @Test
    void allowsBookingRightAfterAnother() throws Exception {
        book("2099-01-15T10:00", "2099-01-15T11:00").andExpect(status().isCreated());
        book("2099-01-15T11:00", "2099-01-15T12:00").andExpect(status().isCreated());
    }

    @Test
    void rejectsWrongTimes() throws Exception {
        book("2099-01-15T11:00", "2099-01-15T10:00").andExpect(status().isBadRequest());
        book("2020-01-15T10:00", "2020-01-15T11:00").andExpect(status().isBadRequest());
    }

    @Test
    void refusesToDeleteRoomWithBookings() throws Exception {
        book("2099-01-15T10:00", "2099-01-15T11:00").andExpect(status().isCreated());
        mvc.perform(delete("/api/rooms/" + roomId)).andExpect(status().isConflict());
    }

    @Test
    void validatesRooms() throws Exception {
        createRoom("", 5).andExpect(status().isBadRequest());
        createRoom("room a", 5).andExpect(status().isConflict());
        createRoom("Room B", 5).andExpect(status().isCreated());
    }

    private ResultActions book(String start, String end) throws Exception {
        String json = """
                {"roomId": %d, "customerName": "Anna", "startTime": "%s", "endTime": "%s"}
                """.formatted(roomId, start, end);
        return mvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions createRoom(String name, int capacity) throws Exception {
        String json = "{\"name\": \"%s\", \"capacity\": %d}".formatted(name, capacity);
        return mvc.perform(post("/api/rooms").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
