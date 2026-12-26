package com.hotel.reservation.service;

import com.hotel.reservation.model.Role;
import com.hotel.reservation.model.User;
import com.hotel.reservation.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.mindrot.jbcrypt.BCrypt;
import java.util.List;
import java.util.Optional;

@Stateless
public class AuthService {

    @Inject
    private UserRepository userRepository;

    public Optional<User> authenticate(String username, String rawPassword) {
        if (username == null || rawPassword == null || username.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByUsername(username.trim())
                .filter(u -> BCrypt.checkpw(rawPassword, u.getPasswordHash()));
    }

    @Transactional
    public User createUser(String username, String rawPassword, String fullName, Role role) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.length() < 6) {
            throw new BookingException("Username is required and password must be at least 6 characters.", 400);
        }
        if (userRepository.findByUsername(username.trim()).isPresent()) {
            throw new BookingException("Username already exists: " + username, 409);
        }
        String hash = BCrypt.hashpw(rawPassword, BCrypt.gensalt(12));
        User user = new User(username.trim(), hash, fullName.trim(), role);
        return userRepository.save(user);
    }

    public List<User> listAllUsers() {
        return userRepository.findAll();
    }
}