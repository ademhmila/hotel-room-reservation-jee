package com.hotel.reservation.repository;

import com.hotel.reservation.model.SeasonalRate;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Stateless
public class SeasonalRateRepository {

    @PersistenceContext(unitName = "hotelPU")
    private EntityManager em;

    public Optional<SeasonalRate> findById(Long id) {
        return Optional.ofNullable(em.find(SeasonalRate.class, id));
    }

    public List<SeasonalRate> findAllDetailed() {
        return em.createQuery(
                        "SELECT sr FROM SeasonalRate sr JOIN FETCH sr.roomType ORDER BY sr.startDate ASC",
                        SeasonalRate.class)
                .getResultList();
    }

    public List<SeasonalRate> findForRoomTypeInRange(Long roomTypeId, LocalDate fromDate, LocalDate toDate) {
        return em.createQuery(
                        "SELECT sr FROM SeasonalRate sr " +
                                "WHERE sr.roomType.id = :roomTypeId " +
                                "AND sr.startDate < :toDate " +
                                "AND sr.endDate >= :fromDate " +
                                "ORDER BY sr.startDate ASC", SeasonalRate.class)
                .setParameter("roomTypeId", roomTypeId)
                .setParameter("fromDate", fromDate)
                .setParameter("toDate", toDate)
                .getResultList();
    }

    public SeasonalRate save(SeasonalRate rate) {
        if (rate.getId() == null) {
            em.persist(rate);
            return rate;
        }
        return em.merge(rate);
    }

    public void delete(Long id) {
        SeasonalRate sr = em.find(SeasonalRate.class, id);
        if (sr != null) {
            em.remove(sr);
        }
    }
}
