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
import java.util.Optional;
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

    @Inject
    private SeasonalRateRepository seasonalRateRepository;

    @Inject
    private PaymentRepository paymentRepository;

    @Inject
    private HotelSettingsRepository settingsRepository;

    @Inject
    private AuditService auditService;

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

    /**
     * Night-by-night pricing calculation supporting SeasonalRate overrides while defaulting
     * to RoomType.nightlyRate on regular nights.
     */
    public BigDecimal calculateTotalPrice(LocalDate checkIn, LocalDate checkOut, RoomType roomType) {
        validateDateRange(checkIn, checkOut);
        if (seasonalRateRepository == null || roomType.getId() == null) {
            return calculateTotalPrice(checkIn, checkOut, roomType.getNightlyRate());
        }
        List<SeasonalRate> rates = seasonalRateRepository.findForRoomTypeInRange(roomType.getId(), checkIn, checkOut);
        if (rates.isEmpty()) {
            return calculateTotalPrice(checkIn, checkOut, roomType.getNightlyRate());
        }
        BigDecimal total = BigDecimal.ZERO;
        for (LocalDate day = checkIn; day.isBefore(checkOut); day = day.plusDays(1)) {
            BigDecimal nightRate = roomType.getNightlyRate();
            for (SeasonalRate sr : rates) {
                if (!day.isBefore(sr.getStartDate()) && day.isBefore(sr.getEndDate())) {
                    nightRate = sr.getNightlyRate();
                    break;
                }
            }
            total = total.add(nightRate);
        }
        return total;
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
        return createReservationInternal(roomId, checkIn, checkOut, guestsCount, guestName, guestEmail, guestPhone,
                null, null, false);
    }

    @Transactional
    public Reservation createAdvanceReservation(Long roomId, LocalDate checkIn, LocalDate checkOut,
                                                int guestsCount, String guestName, String guestEmail, String guestPhone,
                                                String specialRequests, User loggedInGuest) {
        if (checkIn != null && checkIn.isBefore(LocalDate.now())) {
            throw new BookingException("Check-in date cannot be in the past.", 400);
        }
        return createReservationInternal(roomId, checkIn, checkOut, guestsCount, guestName, guestEmail, guestPhone,
                specialRequests, loggedInGuest, true);
    }

    private Reservation createReservationInternal(Long roomId, LocalDate checkIn, LocalDate checkOut,
                                                  int guestsCount, String guestName, String guestEmail, String guestPhone,
                                                  String specialRequests, User loggedInGuest, boolean pendingPaymentHold) {
        validateDateRange(checkIn, checkOut);
        if (guestName == null || guestName.isBlank() || guestEmail == null || guestEmail.isBlank()) {
            throw new BookingException("Guest full name and email are required.", 400);
        }

        HotelSettings settings = getSettingsOrDefault();
        if (pendingPaymentHold && !settings.isBookingEnabled()) {
            throw new BookingException("Online bookings are temporarily paused by administration.", 409);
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

        Guest guest = resolveOrCreateGuest(guestName.trim(), guestEmail.trim(), guestPhone, loggedInGuest);

        Reservation reservation = new Reservation();
        reservation.setConfirmationCode(generateConfirmationCode());
        reservation.setRoom(room);
        reservation.setGuest(guest);
        reservation.setCheckInDate(checkIn);
        reservation.setCheckOutDate(checkOut);
        reservation.setGuestsCount(guestsCount);
        reservation.setTotalPrice(calculateTotalPrice(checkIn, checkOut, room.getRoomType()));
        reservation.setSpecialRequests(specialRequests == null || specialRequests.isBlank() ? null : specialRequests.trim());

        if (pendingPaymentHold) {
            reservation.setStatus(ReservationStatus.PENDING_PAYMENT);
            reservation.setPaymentStatus(PaymentStatus.UNPAID);
            reservation.setExpiresAt(LocalDateTime.now().plusMinutes(Math.max(1, settings.getHoldMinutes())));
        } else {
            reservation.setStatus(ReservationStatus.CONFIRMED);
            reservation.setPaymentStatus(PaymentStatus.UNPAID);
        }

        Reservation saved = reservationRepository.save(reservation);
        if (auditService != null) {
            auditService.record(loggedInGuest != null ? loggedInGuest.getUsername() : guest.getEmail(),
                    "BOOKING_CREATED", "Reservation", saved.getConfirmationCode(),
                    "Room " + room.getRoomNumber() + " (" + checkIn + ".." + checkOut + ") status=" + saved.getStatus());
        }
        return saved;
    }

    @Transactional
    public Payment confirmAndPay(String confirmationCode, String paymentMethod, String cardNumber, String actorUsername) {
        Reservation res = getByConfirmationCode(confirmationCode);
        if (res.getStatus() == ReservationStatus.CANCELLED || res.getStatus() == ReservationStatus.EXPIRED
                || res.getStatus() == ReservationStatus.CHECKED_OUT) {
            throw new BookingException("Reservation cannot be paid in status: " + res.getStatus(), 409);
        }
        if (res.getStatus() == ReservationStatus.PENDING_PAYMENT && res.getExpiresAt() != null
                && !res.getExpiresAt().isAfter(LocalDateTime.now())) {
            res.setStatus(ReservationStatus.EXPIRED);
            reservationRepository.save(res);
            throw new BookingException("This unpaid reservation hold expired. Please search and book again.", 409);
        }
        if (res.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BookingException("Reservation is already paid.", 409);
        }

        String method = (paymentMethod == null || paymentMethod.isBlank()) ? "CARD" : paymentMethod.trim().toUpperCase();
        String last4 = null;
        if ("CARD".equals(method)) {
            String digits = cardNumber == null ? "" : cardNumber.replaceAll("\\D", "");
            if (digits.length() < 12 || digits.length() > 19) {
                throw new BookingException("Please enter a valid simulated card number (12 to 19 digits).", 400);
            }
            last4 = digits.substring(digits.length() - 4);
        }

        Payment payment = new Payment();
        payment.setReservation(res);
        payment.setAmount(res.getTotalPrice());
        payment.setPaymentMethod(method);
        payment.setCardLast4(last4);
        payment.setTransactionRef("TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        Payment savedPayment = paymentRepository.save(payment);

        res.setStatus(ReservationStatus.CONFIRMED);
        res.setPaymentStatus(PaymentStatus.PAID);
        res.setExpiresAt(null);
        reservationRepository.save(res);

        if (auditService != null) {
            auditService.record(actorUsername != null ? actorUsername : res.getGuest().getEmail(),
                    "PAYMENT_CONFIRMED", "Reservation", res.getConfirmationCode(),
                    "Paid " + res.getTotalPrice() + " via " + method + " ref=" + savedPayment.getTransactionRef());
        }
        return savedPayment;
    }

    @Transactional
    public Reservation confirmByStaff(Long reservationId, String actorUsername) {
        Reservation res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BookingException("Reservation not found.", 404));
        if (res.getStatus() != ReservationStatus.PENDING_PAYMENT) {
            throw new BookingException("Only PENDING_PAYMENT reservations can be manually confirmed.", 409);
        }
        res.setStatus(ReservationStatus.CONFIRMED);
        res.setExpiresAt(null);
        Reservation saved = reservationRepository.save(res);
        if (auditService != null) {
            auditService.record(actorUsername, "STAFF_CONFIRMED_BOOKING", "Reservation", res.getConfirmationCode(),
                    "Manually confirmed pending reservation");
        }
        return saved;
    }

    @Transactional
    public Reservation modifyDates(Long reservationId, LocalDate newCheckIn, LocalDate newCheckOut, String actorUsername) {
        validateDateRange(newCheckIn, newCheckOut);
        Reservation res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BookingException("Reservation not found.", 404));
        if (res.getStatus() == ReservationStatus.CANCELLED || res.getStatus() == ReservationStatus.EXPIRED
                || res.getStatus() == ReservationStatus.CHECKED_OUT) {
            throw new BookingException("Cannot modify dates for reservation in status: " + res.getStatus(), 409);
        }

        Room room = roomRepository.findByIdWithLock(res.getRoom().getId())
                .orElseThrow(() -> new BookingException("Room not found.", 404));
        long overlaps = reservationRepository.countOverlappingExcluding(room.getId(), newCheckIn, newCheckOut, res.getId());
        if (overlaps > 0) {
            throw new BookingException("Room " + room.getRoomNumber() + " is not available for the new dates.", 409);
        }

        res.setCheckInDate(newCheckIn);
        res.setCheckOutDate(newCheckOut);
        res.setTotalPrice(calculateTotalPrice(newCheckIn, newCheckOut, room.getRoomType()));
        Reservation saved = reservationRepository.save(res);

        if (auditService != null) {
            auditService.record(actorUsername, "BOOKING_DATES_MODIFIED", "Reservation", saved.getConfirmationCode(),
                    "New dates: " + newCheckIn + ".." + newCheckOut + " total=" + saved.getTotalPrice());
        }
        return saved;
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
        if (res.getStatus() != ReservationStatus.CONFIRMED && res.getStatus() != ReservationStatus.PENDING_PAYMENT) {
            throw new BookingException("Only CONFIRMED or PENDING_PAYMENT reservations can be cancelled (current: " + res.getStatus() + ").", 409);
        }
        res.setStatus(ReservationStatus.CANCELLED);
        res.setExpiresAt(null);
        if (res.getPaymentStatus() == PaymentStatus.PAID && paymentRepository != null) {
            res.setPaymentStatus(PaymentStatus.REFUNDED);
            paymentRepository.findByReservationId(res.getId()).ifPresent(p -> {
                p.setStatus(PaymentStatus.REFUNDED);
                paymentRepository.save(p);
            });
        }
        Reservation saved = reservationRepository.save(res);
        if (auditService != null) {
            auditService.record(res.getGuest().getEmail(), "BOOKING_CANCELLED", "Reservation", res.getConfirmationCode(),
                    "Cancelled reservation");
        }
        return saved;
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

    @Transactional
    public int expireStalePendingReservations() {
        List<Reservation> stale = reservationRepository.findExpiredPending(LocalDateTime.now());
        for (Reservation res : stale) {
            res.setStatus(ReservationStatus.EXPIRED);
            reservationRepository.save(res);
            if (auditService != null) {
                auditService.record("SYSTEM_TIMER", "HOLD_EXPIRED", "Reservation", res.getConfirmationCode(),
                        "Expired unpaid hold for room " + res.getRoom().getRoomNumber());
            }
        }
        return stale.size();
    }

    public List<Reservation> listAllReservations() {
        return reservationRepository.findAllOrderByCheckIn();
    }

    public List<Reservation> listFiltered(ReservationStatus status, String query) {
        return reservationRepository.findFiltered(status, query);
    }

    public List<Reservation> listForGuestUser(Long userId) {
        return reservationRepository.findByGuestUserId(userId);
    }

    public Optional<Payment> getPaymentForReservation(Long reservationId) {
        return paymentRepository == null ? Optional.empty() : paymentRepository.findByReservationId(reservationId);
    }

    public BigDecimal sumPaidRevenue() {
        return reservationRepository.sumPaidRevenue();
    }

    public long countByStatus(ReservationStatus status) {
        return reservationRepository.countByStatus(status);
    }

    private Guest resolveOrCreateGuest(String fullName, String email, String phone, User loggedInGuest) {
        if (loggedInGuest != null && loggedInGuest.getRole() == Role.GUEST) {
            Optional<Guest> byUser = guestRepository.findByUserId(loggedInGuest.getId());
            if (byUser.isPresent()) {
                return byUser.get();
            }
        }
        Guest guest = guestRepository.findByEmail(email)
                .orElseGet(() -> new Guest(fullName, email, phone == null ? "" : phone.trim()));
        if (loggedInGuest != null && loggedInGuest.getRole() == Role.GUEST && guest.getUserAccount() == null) {
            guest.setUserAccount(loggedInGuest);
        }
        return guestRepository.save(guest);
    }

    private HotelSettings getSettingsOrDefault() {
        if (settingsRepository == null) {
            return new HotelSettings();
        }
        return settingsRepository.findDefault().orElseGet(HotelSettings::new);
    }

    private String generateConfirmationCode() {
        return "HTL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
