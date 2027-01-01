package com.example.booking.room;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomRepository rooms;

    public RoomController(RoomRepository rooms) {
        this.rooms = rooms;
    }

    @GetMapping
    public List<Room> getAll() {
        return rooms.findAllByOrderByName();
    }

    @GetMapping("/{id}")
    public Room getOne(@PathVariable Long id) {
        return findRoom(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Room create(@Valid @RequestBody RoomRequest request) {
        String name = request.name().trim();
        checkNameIsFree(name, null);
        return rooms.save(new Room(name, request.capacity()));
    }

    @PutMapping("/{id}")
    public Room update(@PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        Room room = findRoom(id);
        String name = request.name().trim();
        checkNameIsFree(name, id);
        room.setName(name);
        room.setCapacity(request.capacity());
        return rooms.save(room);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        findRoom(id);
        try {
            rooms.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            // The database refuses to delete a room that bookings still point to
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This room has bookings. Cancel them first");
        }
    }

    private Room findRoom(Long id) {
        return rooms.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));
    }

    private void checkNameIsFree(String name, Long currentId) {
        rooms.findByNameIgnoreCase(name).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A room with this name already exists");
            }
        });
    }
}
