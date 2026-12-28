package com.hotel.reservation.model;

import jakarta.persistence.*;

@Entity
@Table(name = "hotel_settings")
public class HotelSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hotel_name", nullable = false, length = 100)
    private String hotelName = "Grand Horizon Hotel";

    @Column(nullable = false, length = 180)
    private String tagline = "Mediterranean Luxury Stays & Seamless Hospitality";

    @Column(name = "about_text", nullable = false, length = 1000)
    private String aboutText = "Nestled along the sunlit coast, Grand Horizon Hotel pairs timeless Mediterranean hospitality with modern comfort. Every suite and room is thoughtfully appointed for serene getaways, executive travel, and family retreats.";

    @Column(nullable = false, length = 40)
    private String phone = "+216 71 000 100";

    @Column(nullable = false, length = 120)
    private String email = "concierge@grandhorizon.example.com";

    @Column(nullable = false, length = 200)
    private String address = "14 Corniche Promenade, Hammamet";

    @Column(name = "check_in_time", nullable = false, length = 10)
    private String checkInTime = "14:00";

    @Column(name = "check_out_time", nullable = false, length = 10)
    private String checkOutTime = "11:00";

    @Column(nullable = false, length = 10)
    private String currency = "TND";

    @Column(name = "hold_minutes", nullable = false)
    private int holdMinutes = 15;

    @Column(name = "cancellation_deadline_hours", nullable = false)
    private int cancellationDeadlineHours = 24;

    @Column(name = "booking_enabled", nullable = false)
    private boolean bookingEnabled = true;

    @Column(name = "amenities_summary", nullable = false, length = 500)
    private String amenitiesSummary = "High-Speed Fiber Wi-Fi, Infinity Pool & Spa, 24/7 Front Desk & Concierge, Sea-View Dining Terrace, Airport Shuttle, Daily Housekeeping";

    public HotelSettings() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getHotelName() { return hotelName; }
    public void setHotelName(String hotelName) { this.hotelName = hotelName; }

    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }

    public String getAboutText() { return aboutText; }
    public void setAboutText(String aboutText) { this.aboutText = aboutText; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCheckInTime() { return checkInTime; }
    public void setCheckInTime(String checkInTime) { this.checkInTime = checkInTime; }

    public String getCheckOutTime() { return checkOutTime; }
    public void setCheckOutTime(String checkOutTime) { this.checkOutTime = checkOutTime; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public int getHoldMinutes() { return holdMinutes; }
    public void setHoldMinutes(int holdMinutes) { this.holdMinutes = holdMinutes; }

    public int getCancellationDeadlineHours() { return cancellationDeadlineHours; }
    public void setCancellationDeadlineHours(int cancellationDeadlineHours) { this.cancellationDeadlineHours = cancellationDeadlineHours; }

    public boolean isBookingEnabled() { return bookingEnabled; }
    public void setBookingEnabled(boolean bookingEnabled) { this.bookingEnabled = bookingEnabled; }

    public String getAmenitiesSummary() { return amenitiesSummary; }
    public void setAmenitiesSummary(String amenitiesSummary) { this.amenitiesSummary = amenitiesSummary; }
}
