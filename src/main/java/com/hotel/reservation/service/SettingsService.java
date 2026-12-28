package com.hotel.reservation.service;

import com.hotel.reservation.model.HotelSettings;
import com.hotel.reservation.repository.HotelSettingsRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@Stateless
public class SettingsService {

    @Inject
    private HotelSettingsRepository settingsRepository;

    @Inject
    private AuditService auditService;

    @Transactional
    public HotelSettings getSettings() {
        return settingsRepository.findDefault()
                .orElseGet(() -> settingsRepository.save(new HotelSettings()));
    }

    @Transactional
    public HotelSettings updateSettings(String hotelName, String tagline, String aboutText,
                                        String phone, String email, String address,
                                        String checkInTime, String checkOutTime, String currency,
                                        int holdMinutes, int cancellationDeadlineHours,
                                        boolean bookingEnabled, String amenitiesSummary,
                                        String actorUsername) {
        if (hotelName == null || hotelName.isBlank()) {
            throw new BookingException("Hotel name is required.", 400);
        }
        if (holdMinutes < 1 || holdMinutes > 1440) {
            throw new BookingException("Unpaid reservation hold duration must be between 1 and 1440 minutes.", 400);
        }
        if (cancellationDeadlineHours < 0 || cancellationDeadlineHours > 720) {
            throw new BookingException("Cancellation deadline hours must be between 0 and 720.", 400);
        }

        HotelSettings settings = getSettings();
        settings.setHotelName(hotelName.trim());
        settings.setTagline(tagline == null ? "" : tagline.trim());
        settings.setAboutText(aboutText == null ? "" : aboutText.trim());
        settings.setPhone(phone == null ? "" : phone.trim());
        settings.setEmail(email == null ? "" : email.trim());
        settings.setAddress(address == null ? "" : address.trim());
        settings.setCheckInTime(checkInTime == null || checkInTime.isBlank() ? "14:00" : checkInTime.trim());
        settings.setCheckOutTime(checkOutTime == null || checkOutTime.isBlank() ? "11:00" : checkOutTime.trim());
        settings.setCurrency(currency == null || currency.isBlank() ? "USD" : currency.trim().toUpperCase());
        settings.setHoldMinutes(holdMinutes);
        settings.setCancellationDeadlineHours(cancellationDeadlineHours);
        settings.setBookingEnabled(bookingEnabled);
        settings.setAmenitiesSummary(amenitiesSummary == null ? "" : amenitiesSummary.trim());

        HotelSettings saved = settingsRepository.save(settings);
        auditService.record(actorUsername, "SETTINGS_UPDATED", "HotelSettings", String.valueOf(saved.getId()),
                "Updated site settings for " + saved.getHotelName() + " (hold=" + holdMinutes + "m)");
        return saved;
    }
}
