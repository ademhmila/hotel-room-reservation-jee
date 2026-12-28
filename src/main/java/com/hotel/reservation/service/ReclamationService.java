package com.hotel.reservation.service;

import com.hotel.reservation.model.*;
import com.hotel.reservation.repository.ReclamationRepository;
import com.hotel.reservation.repository.ReservationRepository;
import com.hotel.reservation.repository.RoomRepository;
import com.hotel.reservation.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class ReclamationService {

    @Inject
    private ReclamationRepository reclamationRepository;

    @Inject
    private ReservationRepository reservationRepository;

    @Inject
    private RoomRepository roomRepository;

    @Inject
    private UserRepository userRepository;

    @Inject
    private NotificationHubBean notificationHub;

    @Inject
    private AuditService auditService;

    @Transactional
    public Reclamation submitByGuest(String confirmationCode, ReclamationCategory category, ReclamationPriority priority,
                                     String title, String description, User currentUser) {
        if (confirmationCode == null || confirmationCode.isBlank()) {
            throw new BookingException("Confirmation code is required.", 400);
        }
        if (title == null || title.isBlank() || description == null || description.isBlank() || category == null) {
            throw new BookingException("Category, title, and description are required.", 400);
        }
        Reservation res = reservationRepository.findByConfirmationCode(confirmationCode.trim().toUpperCase())
                .orElseThrow(() -> new BookingException("Reservation not found for code: " + confirmationCode, 404));

        if (currentUser != null && currentUser.getRole() == Role.GUEST) {
            User owner = res.getGuest().getUserAccount();
            if (owner != null && !owner.getId().equals(currentUser.getId())) {
                throw new BookingException("You cannot file a reclamation for another guest's reservation.", 403);
            }
        }
        if (res.getStatus() == ReservationStatus.CANCELLED || res.getStatus() == ReservationStatus.EXPIRED) {
            throw new BookingException("Cannot submit a reclamation for a " + res.getStatus() + " reservation.", 409);
        }

        Reclamation rec = new Reclamation();
        rec.setReservation(res);
        rec.setRoom(res.getRoom());
        rec.setSubmittedBy(currentUser);
        rec.setReporterName(res.getGuest().getFullName());
        rec.setCategory(category);
        rec.setPriority(priority == null ? ReclamationPriority.MEDIUM : priority);
        rec.setStatus(ReclamationStatus.OPEN);
        rec.setTitle(title.trim());
        rec.setDescription(description.trim());

        Reclamation saved = reclamationRepository.save(rec);
        notificationHub.notifyHousekeeping(res.getRoom().getRoomNumber(),
                "Guest reclamation [" + saved.getPriority() + "]: " + saved.getTitle());
        if (auditService != null) {
            auditService.record(res.getGuest().getEmail(), "RECLAMATION_CREATED", "Reclamation",
                    String.valueOf(saved.getId()), "Room " + res.getRoom().getRoomNumber() + " - " + saved.getTitle());
        }
        return saved;
    }

    @Transactional
    public Reclamation submitInternal(Long roomId, ReclamationCategory category, ReclamationPriority priority,
                                      String title, String description, boolean markOutOfService, User reporter) {
        if (title == null || title.isBlank() || description == null || description.isBlank() || category == null) {
            throw new BookingException("Category, title, and description are required.", 400);
        }
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new BookingException("Room not found.", 404));

        Reclamation rec = new Reclamation();
        rec.setRoom(room);
        rec.setSubmittedBy(reporter);
        rec.setReporterName(reporter != null ? reporter.getFullName() : "Staff");
        rec.setCategory(category);
        rec.setPriority(priority == null ? ReclamationPriority.MEDIUM : priority);
        rec.setStatus(ReclamationStatus.OPEN);
        rec.setTitle(title.trim());
        rec.setDescription(description.trim());

        if (markOutOfService) {
            room.setHousekeepingStatus(HousekeepingStatus.OUT_OF_SERVICE);
            roomRepository.save(room);
        }

        Reclamation saved = reclamationRepository.save(rec);
        notificationHub.notifyHousekeeping(room.getRoomNumber(),
                "Internal issue reported [" + saved.getPriority() + "]: " + saved.getTitle());
        if (auditService != null) {
            auditService.record(reporter != null ? reporter.getUsername() : "STAFF", "RECLAMATION_INTERNAL",
                    "Reclamation", String.valueOf(saved.getId()), "Room " + room.getRoomNumber() + " oos=" + markOutOfService);
        }
        return saved;
    }

    @Transactional
    public Reclamation claim(Long reclamationId, Long technicianUserId) {
        Reclamation rec = reclamationRepository.findById(reclamationId)
                .orElseThrow(() -> new BookingException("Reclamation not found.", 404));
        if (rec.getStatus() != ReclamationStatus.OPEN) {
            throw new BookingException("Reclamation is already claimed or resolved.", 409);
        }
        User tech = userRepository.findById(technicianUserId)
                .orElseThrow(() -> new BookingException("User not found.", 404));
        rec.setAssignedTo(tech);
        rec.setStatus(ReclamationStatus.IN_PROGRESS);
        return reclamationRepository.save(rec);
    }

    @Transactional
    public Reclamation resolve(Long reclamationId, String resolutionNotes, boolean restoreRoomReady, User resolver) {
        Reclamation rec = reclamationRepository.findById(reclamationId)
                .orElseThrow(() -> new BookingException("Reclamation not found.", 404));
        if (rec.getStatus() == ReclamationStatus.RESOLVED) {
            throw new BookingException("Reclamation is already resolved.", 409);
        }
        rec.setStatus(ReclamationStatus.RESOLVED);
        rec.setResolvedAt(LocalDateTime.now());
        rec.setResolutionNotes(resolutionNotes == null || resolutionNotes.isBlank() ? "Resolved" : resolutionNotes.trim());
        if (rec.getAssignedTo() == null && resolver != null) {
            rec.setAssignedTo(resolver);
        }

        if (restoreRoomReady && rec.getRoom().getHousekeepingStatus() == HousekeepingStatus.OUT_OF_SERVICE) {
            Room room = rec.getRoom();
            room.setHousekeepingStatus(HousekeepingStatus.READY);
            roomRepository.save(room);
        }
        Reclamation saved = reclamationRepository.save(rec);
        if (auditService != null) {
            auditService.record(resolver != null ? resolver.getUsername() : "MAINTENANCE", "RECLAMATION_RESOLVED",
                    "Reclamation", String.valueOf(saved.getId()), "Resolved issue on room " + rec.getRoom().getRoomNumber());
        }
        return saved;
    }

    public List<Reclamation> listAll() {
        return reclamationRepository.findAllDetailed();
    }

    public List<Reclamation> listForReservationCode(String code) {
        return reclamationRepository.findByReservationCode(code.trim().toUpperCase());
    }

    public List<Reclamation> listForGuestUser(Long userId) {
        return reclamationRepository.findBySubmittedByUserId(userId);
    }

    public long countOpen() {
        return reclamationRepository.countOpen();
    }
}
