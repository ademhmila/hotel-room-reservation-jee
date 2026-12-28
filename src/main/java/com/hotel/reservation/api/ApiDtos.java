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

    public record PaymentRequest(String paymentMethod, String cardNumber) {}

    public record PaymentDto(String transactionRef, BigDecimal amount, String paymentMethod,
                             String cardLast4, String status, String paidAt) {}

    public record ReclamationRequest(String confirmationCode, String category, String priority,
                                     String title, String description) {}

    public record ReclamationDto(Long id, String roomNumber, String confirmationCode, String category,
                                 String priority, String status, String title, String description,
                                 String reporterName, String assignedTo, String resolutionNotes) {}

    public record ReviewRequest(int rating, String comment) {}

    public record ReviewDto(Long id, String roomTypeName, String guestName, int rating, String comment, boolean approved) {}

    public record AdminStatsDto(BigDecimal paidRevenue, long confirmedBookings, long checkedInBookings,
                                long pendingPaymentHolds, long openReclamations) {}
}
