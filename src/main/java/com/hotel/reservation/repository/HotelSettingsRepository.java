package com.hotel.reservation.repository;

import com.hotel.reservation.model.HotelSettings;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Stateless
public class HotelSettingsRepository {

    @PersistenceContext(unitName = "hotelPU")
    private EntityManager em;

    public Optional<HotelSettings> findDefault() {
        List<HotelSettings> results = em.createQuery(
                        "SELECT s FROM HotelSettings s ORDER BY s.id ASC", HotelSettings.class)
                .setMaxResults(1)
                .getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public HotelSettings save(HotelSettings settings) {
        if (settings.getId() == null) {
            em.persist(settings);
            return settings;
        }
        return em.merge(settings);
    }
}
