package com.hotel.reservation.service;

import com.hotel.reservation.model.Guest;
import com.hotel.reservation.model.Role;
import com.hotel.reservation.model.User;
import com.hotel.reservation.repository.GuestRepository;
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

    @Inject
    private GuestRepository guestRepository;

    @Inject
    private AuditService auditService;

    public Optional<User> authenticate(String username, String rawPassword) {
        if (username == null || rawPassword == null || username.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByUsername(username.trim())
                .filter(User::isActive)
                .filter(u -> BCrypt.checkpw(rawPassword, u.getPasswordHash()));
    }

    @Transactional
    public User createUser(String username, String rawPassword, String fullName, Role role) {
        if (username == null || username.isBlank() || fullName == null || fullName.isBlank()
                || rawPassword == null || rawPassword.length() < 6 || role == null) {
            throw new BookingException("Username, full name, role, and password (min 6 chars) are required.", 400);
        }
        if (userRepository.findByUsername(username.trim()).isPresent()) {
            throw new BookingException("Username already exists: " + username, 409);
        }
        String hash = BCrypt.hashpw(rawPassword, BCrypt.gensalt(12));
        User user = new User(username.trim(), hash, fullName.trim(), role);
        User saved = userRepository.save(user);
        if (auditService != null) {
            auditService.record("ADMIN", "USER_CREATED", "User", String.valueOf(saved.getId()),
                    "Created account " + saved.getUsername() + " (" + role + ")");
        }
        return saved;
    }

    @Transactional
    public User registerGuestUser(String username, String rawPassword, String fullName, String email, String phone) {
        if (email == null || email.isBlank()) {
            throw new BookingException("Email is required for guest registration.", 400);
        }
        User user = createUser(username, rawPassword, fullName, Role.GUEST);
        Guest guest = guestRepository.findByEmail(email.trim())
                .orElseGet(() -> new Guest(fullName.trim(), email.trim(), phone == null ? "" : phone.trim()));
        if (guest.getUserAccount() != null) {
            throw new BookingException("An account is already linked to email: " + email, 409);
        }
        guest.setFullName(fullName.trim());
        if (phone != null && !phone.isBlank()) {
            guest.setPhone(phone.trim());
        }
        guest.setUserAccount(user);
        guestRepository.save(guest);
        return user;
    }

    @Transactional
    public User toggleUserActive(Long targetUserId, Long currentAdminId, String actorUsername) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new BookingException("User not found.", 404));
        if (user.getId().equals(currentAdminId)) {
            throw new BookingException("You cannot deactivate your own account.", 409);
        }
        user.setActive(!user.isActive());
        User saved = userRepository.save(user);
        if (auditService != null) {
            auditService.record(actorUsername, "USER_STATUS_CHANGED", "User", String.valueOf(saved.getId()),
                    "Set user " + saved.getUsername() + " active=" + saved.isActive());
        }
        return saved;
    }

    @Transactional
    public User updateUserRole(Long targetUserId, Role newRole, Long currentAdminId, String actorUsername) {
        if (newRole == null) {
            throw new BookingException("Role is required.", 400);
        }
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new BookingException("User not found.", 404));
        if (user.getId().equals(currentAdminId) && newRole != Role.ADMIN) {
            throw new BookingException("You cannot remove your own ADMIN role.", 409);
        }
        Role oldRole = user.getRole();
        user.setRole(newRole);
        User saved = userRepository.save(user);
        if (auditService != null) {
            auditService.record(actorUsername, "USER_ROLE_CHANGED", "User", String.valueOf(saved.getId()),
                    "Changed role for " + saved.getUsername() + " from " + oldRole + " to " + newRole);
        }
        return saved;
    }

    @Transactional
    public User resetPassword(Long targetUserId, String newRawPassword, String actorUsername) {
        if (newRawPassword == null || newRawPassword.length() < 6) {
            throw new BookingException("New password must be at least 6 characters.", 400);
        }
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new BookingException("User not found.", 404));
        user.setPasswordHash(BCrypt.hashpw(newRawPassword, BCrypt.gensalt(12)));
        User saved = userRepository.save(user);
        if (auditService != null) {
            auditService.record(actorUsername, "PASSWORD_RESET", "User", String.valueOf(saved.getId()),
                    "Reset password for " + saved.getUsername());
        }
        return saved;
    }

    public List<User> listAllUsers() {
        return userRepository.findAll();
    }
}
