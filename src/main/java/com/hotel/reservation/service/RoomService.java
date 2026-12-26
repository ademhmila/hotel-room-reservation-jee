package com.hotel.reservation.service;

import com.hotel.reservation.model.Room;
import com.hotel.reservation.model.RoomType;
import com.hotel.reservation.repository.RoomRepository;
import com.hotel.reservation.repository.RoomTypeRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Stateless
public class RoomService {

    @Inject
    private RoomTypeRepository roomTypeRepository;

    @Inject
    private RoomRepository roomRepository;

    public List<RoomType> listAllRoomTypes() {
        return roomTypeRepository.findAll();
    }

    public List<Room> listAllRooms() {
        return roomRepository.findAll();
    }

    @Transactional
    public RoomType createRoomType(String name, String description, int capacity, BigDecimal nightlyRate) {
        if (name == null || name.isBlank() || capacity < 1 || nightlyRate == null || nightlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BookingException("Valid name, positive capacity, and positive nightly rate are required.", 400);
        }
        return roomTypeRepository.save(new RoomType(name.trim(), description == null ? "" : description.trim(), capacity, nightlyRate));
    }

    @Transactional
    public Room createRoom(String roomNumber, int floor, Long roomTypeId) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new BookingException("Room number is required.", 400);
        }
        RoomType type = roomTypeRepository.findById(roomTypeId)
                .orElseThrow(() -> new BookingException("Room type not found.", 404));
        return roomRepository.save(new Room(roomNumber.trim(), floor, type));
    }
}