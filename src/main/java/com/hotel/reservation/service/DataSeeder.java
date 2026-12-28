package com.hotel.reservation.service;

import com.hotel.reservation.model.*;
import com.hotel.reservation.repository.*;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Singleton
@Startup
public class DataSeeder {

    @Inject
    private UserRepository userRepository;

    @Inject
    private AuthService authService;

    @Inject
    private RoomTypeRepository roomTypeRepository;

    @Inject
    private RoomRepository roomRepository;

    @Inject
    private SettingsService settingsService;

    @Inject
    private SeasonalRateRepository seasonalRateRepository;

    @Inject
    private GuestRepository guestRepository;

    @Inject
    private ReservationRepository reservationRepository;

    @Inject
    private ReviewRepository reviewRepository;

    @PostConstruct
    public void seed() {
        String seedFlag = System.getProperty("hotel.seed.enabled",
                System.getenv().getOrDefault("HOTEL_SEED_ENABLED", "true"));
        if ("false".equalsIgnoreCase(seedFlag)) {
            return;
        }

        settingsService.getSettings();

        if (userRepository.findAll().isEmpty()) {
            authService.createUser("admin", "admin123", "Hotel Administrator", Role.ADMIN);
            authService.createUser("manager", "manager123", "Nadia (Operations Manager)", Role.MANAGER);
            authService.createUser("staff", "staff123", "Front Desk Staff", Role.STAFF);
            authService.createUser("cleaner1", "clean123", "Sonia (Housekeeping)", Role.HOUSEKEEPING);
            authService.createUser("cleaner2", "clean123", "Amira (Housekeeping)", Role.HOUSEKEEPING);
            authService.createUser("tech1", "maint123", "Karim (Maintenance)", Role.MAINTENANCE);
            authService.registerGuestUser("guest1", "guest123", "Youssef Mansour", "youssef@example.com", "+216 22 333 444");
        }

        if (roomTypeRepository.findAll().isEmpty()) {
            RoomType single = roomTypeRepository.save(
                    createType("Standard Single", "Cozy sunlit room with 1 single bed, work desk, and modern en-suite bath",
                            1, new BigDecimal("180.00"), "/assets/images/room-single.jpg",
                            "Free High-Speed Wi-Fi, Petit-Déjeuner Included, Swimming Pool Access, Air Conditioning, Smart TV"));
            RoomType dbl = roomTypeRepository.save(
                    createType("Deluxe Double", "Spacious room with queen bed, private balcony, and warm coastal decor",
                            2, new BigDecimal("290.00"), "/assets/images/room-double.jpg",
                            "Free High-Speed Wi-Fi, Petit-Déjeuner & Dinner (Half-Board), Swimming Pool & Spa Access, Private Balcony, Mini-Bar"));
            RoomType suite = roomTypeRepository.save(
                    createType("Family Suite", "Two-bedroom coastal suite with sea-view terrace, lounge, and VIP concierge",
                            4, new BigDecimal("480.00"), "/assets/images/room-suite.jpg",
                            "Free High-Speed Wi-Fi, Petit-Déjeuner & Gourmet Dinner, Infinity Pool & Spa Access, Sea-View Terrace, Airport Shuttle, VIP Lounge"));

            Room r101 = roomRepository.save(new Room("101", 1, single));
            roomRepository.save(new Room("102", 1, single));
            Room r201 = roomRepository.save(new Room("201", 2, dbl));
            roomRepository.save(new Room("202", 2, dbl));
            Room r301 = roomRepository.save(new Room("301", 3, suite));

            LocalDate summerStart = LocalDate.now().withMonth(7).withDayOfMonth(1);
            LocalDate summerEnd = LocalDate.now().withMonth(9).withDayOfMonth(1);
            if (!summerEnd.isAfter(LocalDate.now())) {
                summerStart = summerStart.plusYears(1);
                summerEnd = summerEnd.plusYears(1);
            }
            seasonalRateRepository.save(new SeasonalRate(dbl, "Summer Peak", summerStart, summerEnd, new BigDecimal("350.00")));
            seasonalRateRepository.save(new SeasonalRate(suite, "Summer Peak", summerStart, summerEnd, new BigDecimal("580.00")));

            if (reservationRepository.findAllOrderByCheckIn().isEmpty()) {
                Guest sampleGuest = guestRepository.findByEmail("youssef@example.com")
                        .orElseGet(() -> guestRepository.save(new Guest("Youssef Mansour", "youssef@example.com", "+216 22 333 444")));
                Reservation pastStay = new Reservation();
                pastStay.setConfirmationCode("HTL-DEMO2026");
                pastStay.setRoom(r301);
                pastStay.setGuest(sampleGuest);
                pastStay.setCheckInDate(LocalDate.now().minusDays(5));
                pastStay.setCheckOutDate(LocalDate.now().minusDays(2));
                pastStay.setGuestsCount(2);
                pastStay.setTotalPrice(new BigDecimal("750.00"));
                pastStay.setStatus(ReservationStatus.CHECKED_OUT);
                pastStay.setPaymentStatus(PaymentStatus.PAID);
                pastStay.setCheckedInAt(LocalDateTime.now().minusDays(5));
                pastStay.setCheckedOutAt(LocalDateTime.now().minusDays(2));
                reservationRepository.save(pastStay);

                reviewRepository.save(new Review(pastStay, 5,
                        "Immaculate sea-view suite, seamless check-in at 14:00, and attentive staff throughout our stay."));

                // Ensure room 101 and 201 remain ready
                r101.setHousekeepingStatus(HousekeepingStatus.READY);
                r201.setHousekeepingStatus(HousekeepingStatus.READY);
            }
        }
    }

    private RoomType createType(String name, String desc, int cap, BigDecimal rate, String img, String amenities) {
        RoomType rt = new RoomType(name, desc, cap, rate);
        rt.setImageUrl(img);
        rt.setAmenities(amenities);
        return rt;
    }
}
