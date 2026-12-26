package com.hotel.reservation.service;

import com.hotel.reservation.model.*;
import com.hotel.reservation.repository.*;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Stateless
public class ReservationService {

    @Inject
    private RoomRepository roomRepository;

    @Inject
    private GuestRepository guestRepository;

    @Inject
    private ReservationRepository reservationRepository;

    @Inject
    private CleaningTaskRepository cleaningTaskRepository;

    @Inject
    private NotificationHubBean notificationHub;

    public void validateDateRange(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new BookingException("Check-in and check-out dates are required.", 400);
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new BookingException("Check-out date must be at least one night after check-in date.", 400);
        }
    }

    public BigDecimal calculateTotalPrice(LocalDate checkIn, LocalDate checkOut, BigDecimal nightlyRate) {
        validateDateRange(checkIn, checkOut);
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return nightlyRate.multiply(BigDecimal.valueOf(nights));
    }

    public List<Room> searchAvailableRooms(LocalDate checkIn, LocalDate checkOut, int guestsCount) {
        validateDateRange(checkIn, checkOut);
        if (guestsCount < 1) {
            throw new BookingException("Guests count must be at least 1.", 400);
        }
        return roomRepository.findAvailableRooms(checkIn, checkOut, guestsCount);
    }

    @Transactional
    public Reservation createReservation(Long roomId, LocalDate checkIn, LocalDate checkOut,
                                         int guestsCount, String guestName, String guestEmail, String guestPhone) {
        validateDateRange(checkIn, checkOut);
        if (guestName == null || guestName.isBlank() || guestEmail == null || guestEmail.isBlank()) {
            throw new BookingException("Guest full name and email are required.", 400);
        }

        // Acquire PESSIMISTIC_WRITE lock on the room row to prevent concurrent double booking
        Room room = roomRepository.findByIdWithLock(roomId)
                .orElseThrow(() -> new BookingException("Room not found.", 404));

        if (room.getHousekeepingStatus() == HousekeepingStatus.OUT_OF_SERVICE) {
            throw new BookingException("Room " + room.getRoomNumber() + " is out of service.", 409);
        }
        if (guestsCount < 1 || guestsCount > room.getRoomType().getCapacity()) {
            throw new BookingException("Guests count exceeds room capacity (" + room.getRoomType().getCapacity() + ").", 400);
        }

        // Half-open interval overlap check inside the locked transaction
        long overlaps = reservationRepository.countOverlapping(room.getId(), checkIn, checkOut);
        if (overlaps > 0) {
            throw new BookingException("Room " + room.getRoomNumber() + " is already booked for the selected dates.", 409);
        }

        Guest guest = guestRepository.findByEmail(guestEmail.trim())
                .orElseGet(() -> guestRepository.save(new Guest(guestName.trim(), guestEmail.trim(), guestPhone == null ? "" : guestPhone.trim())));

        Reservation reservation = new Reservation();
        reservation.setConfirmationCode(generateConfirmationCode());
        reservation.setRoom(room);
        reservation.setGuest(guest);
        reservation.setCheckInDate(checkIn);
        reservation.setCheckOutDate(checkOut);
        reservation.setGuestsCount(guestsCount);
        reservation.setTotalPrice(calculateTotalPrice(checkIn, checkOut, room.getRoomType().getNightlyRate()));
        reservation.setStatus(ReservationStatus.CONFIRMED);

        return reservationRepository.save(reservation);
    }

    public Reservation getByConfirmationCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BookingException("Confirmation code is required.", 400);
        }
        return reservationRepository.findByConfirmationCode(code.trim().toUpperCase())
                .orElseThrow(() -> new BookingException("Reservation not found for code: " + code, 404));
    }

    @Transactional
    public Reservation cancelByCode(String code) {
        Reservation res = getByConfirmationCode(code);
        if (res.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BookingException("Only CONFIRMED reservations can be cancelled (current: " + res.getStatus() + ").", 409);
        }
        res.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(res);
    }

    @Transactional
    public Reservation checkIn(Long reservationId) {
        Reservation res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BookingException("Reservation not found.", 404));

        if (res.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BookingException("Cannot check in reservation in status: " + res.getStatus(), 409);
        }

        Room room = res.getRoom();
        if (room.getHousekeepingStatus() != HousekeepingStatus.READY) {
            throw new BookingException("Room " + room.getRoomNumber() + " is currently " + room.getHousekeepingStatus()
                    + " and cannot be checked in until housekeeping marks it READY.", 409);
        }

        res.setStatus(ReservationStatus.CHECKED_IN);
        res.setCheckedInAt(LocalDateTime.now());
        return reservationRepository.save(res);
    }

    @Transactional
    public Reservation checkOut(Long reservationId) {
        Reservation res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BookingException("Reservation not found.", 404));

        if (res.getStatus() != ReservationStatus.CHECKED_IN) {
            throw new BookingException("Only CHECKED_IN reservations can be checked out (current: " + res.getStatus() + ").", 409);
        }

        res.setStatus(ReservationStatus.CHECKED_OUT);
        res.setCheckedOutAt(LocalDateTime.now());
        reservationRepository.save(res);

        // Automatically mark room DIRTY and create a CleaningTask in the same transaction
        Room room = res.getRoom();
        room.setHousekeepingStatus(HousekeepingStatus.DIRTY);
        roomRepository.save(room);

        CleaningTask task = new CleaningTask(room, "Post-checkout cleaning (Reservation " + res.getConfirmationCode() + ")");
        cleaningTaskRepository.save(task);

        notificationHub.notifyHousekeeping(room.getRoomNumber(),
                "Checked out at " + LocalDateTime.now().toLocalTime().withNano(0) + " — needs cleaning before next 14:00 check-in.");

        return res;
    }

    public List<Reservation> listAllReservations() {
        return reservationRepository.findAllOrderByCheckIn();
    }

    private String generateConfirmationCode() {
        return "HTL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}