package com.hotel.reservation.api;

import java.math.BigDecimal;

public class ApiDtos {

    public record RoomTypeDto(Long id, String name, String description, int capacity, BigDecimal nightlyRate) {}

    public record RoomDto(Long id, String roomNumber, int floor, String roomTypeName,
                          int capacity, BigDecimal nightlyRate, String housekeepingStatus) {}

    public record CreateReservationRequest(Long roomId, String checkIn, String checkOut,
                                           int guestsCount, String guestName, String guestEmail, String guestPhone) {}

    public record ReservationDto(String confirmationCode, String status, String roomNumber, String roomTypeName,
                                 String checkInDate, String checkOutDate, int guestsCount, BigDecimal totalPrice,
                                 String guestName) {}

    public record CleaningTaskDto(Long id, String roomNumber, String status, String assignedTo, String notes) {}
}
