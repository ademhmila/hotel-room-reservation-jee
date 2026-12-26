package com.hotel.reservation.repository;

import com.hotel.reservation.model.RoomType;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Stateless
public class RoomTypeRepository {

    @PersistenceContext(unitName = "hotelPU")
    private EntityManager em;

    public Optional<RoomType> findById(Long id) {
        return Optional.ofNullable(em.find(RoomType.class, id));
    }

    public List<RoomType> findAll() {
        return em.createQuery("SELECT rt FROM RoomType rt ORDER BY rt.nightlyRate ASC", RoomType.class)
                .getResultList();
    }

    public RoomType save(RoomType roomType) {
        if (roomType.getId() == null) {
            em.persist(roomType);
            return roomType;
        }
        return em.merge(roomType);
    }

    public void delete(Long id) {
        RoomType rt = em.find(RoomType.class, id);
        if (rt != null) {
            em.remove(rt);
        }
    }
}