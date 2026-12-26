package com.hotel.reservation.service;

import com.hotel.reservation.model.Role;
import com.hotel.reservation.model.Room;
import com.hotel.reservation.model.RoomType;
import com.hotel.reservation.repository.RoomRepository;
import com.hotel.reservation.repository.RoomTypeRepository;
import com.hotel.reservation.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import java.math.BigDecimal;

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

    @PostConstruct
    public void seed() {
        if (userRepository.findAll().isEmpty()) {
            authService.createUser("admin", "admin123", "Hotel Administrator", Role.ADMIN);
            authService.createUser("staff", "staff123", "Front Desk Staff", Role.STAFF);
            authService.createUser("cleaner1", "clean123", "Sonia (Housekeeping)", Role.HOUSEKEEPING);
            authService.createUser("cleaner2", "clean123", "Amira (Housekeeping)", Role.HOUSEKEEPING);
        }

        if (roomTypeRepository.findAll().isEmpty()) {
            RoomType single = roomTypeRepository.save(
                    new RoomType("Standard Single", "Cozy room with 1 single bed and Wi-Fi", 1, new BigDecimal("80.00")));
            RoomType dbl = roomTypeRepository.save(
                    new RoomType("Deluxe Double", "Spacious room with queen bed and balcony", 2, new BigDecimal("140.00")));
            RoomType suite = roomTypeRepository.save(
                    new RoomType("Family Suite", "Two-bedroom suite with sea view", 4, new BigDecimal("250.00")));

            roomRepository.save(new Room("101", 1, single));
            roomRepository.save(new Room("102", 1, single));
            roomRepository.save(new Room("201", 2, dbl));
            roomRepository.save(new Room("202", 2, dbl));
            roomRepository.save(new Room("301", 3, suite));
        }
    }
}