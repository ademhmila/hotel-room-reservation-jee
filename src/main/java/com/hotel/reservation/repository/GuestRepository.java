package com.hotel.reservation.repository;

import com.hotel.reservation.model.Guest;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Stateless
public class GuestRepository {

    @PersistenceContext(unitName = "hotelPU")
    private EntityManager em;

    public Optional<Guest> findById(Long id) {
        return Optional.ofNullable(em.find(Guest.class, id));
    }

    public Optional<Guest> findByEmail(String email) {
        List<Guest> results = em.createQuery(
                        "SELECT g FROM Guest g WHERE LOWER(g.email) = LOWER(:email)", Guest.class)
                .setParameter("email", email)
                .getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Optional<Guest> findByUserId(Long userId) {
        List<Guest> results = em.createQuery(
                        "SELECT g FROM Guest g WHERE g.userAccount.id = :userId", Guest.class)
                .setParameter("userId", userId)
                .getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public Guest save(Guest guest) {
        if (guest.getId() == null) {
            em.persist(guest);
            return guest;
        }
        return em.merge(guest);
    }
}