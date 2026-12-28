package com.hotel.reservation.service;

import com.hotel.reservation.model.*;
import com.hotel.reservation.repository.*;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Stateless
public class RoomService {

    @Inject
    private RoomTypeRepository roomTypeRepository;

    @Inject
    private RoomRepository roomRepository;

    @Inject
    private SeasonalRateRepository seasonalRateRepository;

    @Inject
    private AuditService auditService;

    public List<RoomType> listAllRoomTypes() {
        return roomTypeRepository.findAll();
    }

    public List<Room> listAllRooms() {
        return roomRepository.findAll();
    }

    public List<SeasonalRate> listSeasonalRates() {
        return seasonalRateRepository.findAllDetailed();
    }

    @Transactional
    public RoomType createRoomType(String name, String description, int capacity, BigDecimal nightlyRate) {
        return createRoomType(name, description, capacity, nightlyRate, null, null);
    }

    @Transactional
    public RoomType createRoomType(String name, String description, int capacity, BigDecimal nightlyRate,
                                   String imageUrl, String amenities) {
        if (name == null || name.isBlank() || capacity < 1 || nightlyRate == null || nightlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BookingException("Valid name, positive capacity, and positive nightly rate are required.", 400);
        }
        RoomType rt = new RoomType(name.trim(), description == null ? "" : description.trim(), capacity, nightlyRate);
        if (imageUrl != null && !imageUrl.isBlank()) {
            rt.setImageUrl(imageUrl.trim());
        }
        if (amenities != null && !amenities.isBlank()) {
            rt.setAmenities(amenities.trim());
        }
        return roomTypeRepository.save(rt);
    }

    @Transactional
    public RoomType updateRoomType(Long id, String name, String description, int capacity, BigDecimal nightlyRate,
                                   String imageUrl, String amenities, String actorUsername) {
        if (name == null || name.isBlank() || capacity < 1 || nightlyRate == null || nightlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BookingException("Valid name, positive capacity, and positive nightly rate are required.", 400);
        }
        RoomType rt = roomTypeRepository.findById(id)
                .orElseThrow(() -> new BookingException("Room type not found.", 404));
        rt.setName(name.trim());
        rt.setDescription(description == null ? "" : description.trim());
        rt.setCapacity(capacity);
        rt.setNightlyRate(nightlyRate);
        rt.setImageUrl(imageUrl == null || imageUrl.isBlank() ? null : imageUrl.trim());
        rt.setAmenities(amenities == null || amenities.isBlank() ? null : amenities.trim());
        RoomType saved = roomTypeRepository.save(rt);
        if (auditService != null) {
            auditService.record(actorUsername, "ROOM_TYPE_UPDATED", "RoomType", String.valueOf(saved.getId()),
                    "Updated " + saved.getName() + " rate=" + saved.getNightlyRate());
        }
        return saved;
    }

    @Transactional
    public Room createRoom(String roomNumber, int floor, Long roomTypeId) {
        return createRoom(roomNumber, floor, roomTypeId, null);
    }

    @Transactional
    public Room createRoom(String roomNumber, int floor, Long roomTypeId, String imageUrl) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new BookingException("Room number is required.", 400);
        }
        if (roomRepository.findByRoomNumber(roomNumber.trim()).isPresent()) {
            throw new BookingException("Room number already exists: " + roomNumber, 409);
        }
        RoomType type = roomTypeRepository.findById(roomTypeId)
                .orElseThrow(() -> new BookingException("Room type not found.", 404));
        Room room = new Room(roomNumber.trim(), floor, type);
        if (imageUrl != null && !imageUrl.isBlank()) {
            room.setImageUrl(imageUrl.trim());
        }
        return roomRepository.save(room);
    }

    @Transactional
    public Room updateRoom(Long roomId, String roomNumber, int floor, Long roomTypeId, String imageUrl, String actorUsername) {
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new BookingException("Room number is required.", 400);
        }
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new BookingException("Room not found.", 404));
        roomRepository.findByRoomNumber(roomNumber.trim())
                .filter(existing -> !existing.getId().equals(roomId))
                .ifPresent(existing -> {
                    throw new BookingException("Room number already exists: " + roomNumber, 409);
                });
        RoomType type = roomTypeRepository.findById(roomTypeId)
                .orElseThrow(() -> new BookingException("Room type not found.", 404));
        room.setRoomNumber(roomNumber.trim());
        room.setFloor(floor);
        room.setRoomType(type);
        room.setImageUrl(imageUrl == null || imageUrl.isBlank() ? null : imageUrl.trim());
        Room saved = roomRepository.save(room);
        if (auditService != null) {
            auditService.record(actorUsername, "ROOM_UPDATED", "Room", String.valueOf(saved.getId()),
                    "Updated room " + saved.getRoomNumber());
        }
        return saved;
    }

    @Transactional
    public Room updateRoomStatus(Long roomId, HousekeepingStatus status, String actorUsername) {
        if (status == null) {
            throw new BookingException("Housekeeping status is required.", 400);
        }
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new BookingException("Room not found.", 404));
        room.setHousekeepingStatus(status);
        Room saved = roomRepository.save(room);
        if (auditService != null) {
            auditService.record(actorUsername, "ROOM_STATUS_CHANGED", "Room", String.valueOf(saved.getId()),
                    "Room " + saved.getRoomNumber() + " -> " + status);
        }
        return saved;
    }

    @Transactional
    public SeasonalRate createSeasonalRate(Long roomTypeId, String seasonName, LocalDate startDate,
                                           LocalDate endDate, BigDecimal nightlyRate, String actorUsername) {
        if (seasonName == null || seasonName.isBlank() || startDate == null || endDate == null
                || !endDate.isAfter(startDate) || nightlyRate == null || nightlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BookingException("Valid season name, date range, and positive rate are required.", 400);
        }
        RoomType rt = roomTypeRepository.findById(roomTypeId)
                .orElseThrow(() -> new BookingException("Room type not found.", 404));
        SeasonalRate saved = seasonalRateRepository.save(
                new SeasonalRate(rt, seasonName.trim(), startDate, endDate, nightlyRate));
        if (auditService != null) {
            auditService.record(actorUsername, "SEASONAL_RATE_CREATED", "SeasonalRate", String.valueOf(saved.getId()),
                    seasonName + " for " + rt.getName() + " (" + startDate + ".." + endDate + ")");
        }
        return saved;
    }

    @Transactional
    public void deleteSeasonalRate(Long id, String actorUsername) {
        seasonalRateRepository.delete(id);
        if (auditService != null) {
            auditService.record(actorUsername, "SEASONAL_RATE_DELETED", "SeasonalRate", String.valueOf(id),
                    "Deleted seasonal rate #" + id);
        }
    }
}
