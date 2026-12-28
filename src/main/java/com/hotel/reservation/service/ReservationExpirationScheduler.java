package com.hotel.reservation.service;

import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;

@Singleton
@Startup
public class ReservationExpirationScheduler {

    @Inject
    private ReservationService reservationService;

    @Inject
    private NotificationHubBean notificationHub;

    /**
     * Automatically expires unpaid PENDING_PAYMENT holds every minute so fake or abandoned
     * reservations never block inventory past the configured TTL.
     */
    @Schedule(hour = "*", minute = "*/1", persistent = false)
    public void purgeExpiredHolds() {
        int expiredCount = reservationService.expireStalePendingReservations();
        if (expiredCount > 0) {
            notificationHub.notifyHousekeeping("SYSTEM",
                    "Released " + expiredCount + " expired unpaid reservation hold(s).");
        }
    }
}
