package com.hotel.reservation.service;

import com.hotel.reservation.model.*;
import com.hotel.reservation.repository.ReservationRepository;
import com.hotel.reservation.repository.ReviewRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

@Stateless
public class ReviewService {

    @Inject
    private ReviewRepository reviewRepository;

    @Inject
    private ReservationRepository reservationRepository;

    @Inject
    private AuditService auditService;

    @Transactional
    public Review submitReview(String confirmationCode, int rating, String comment, User currentUser) {
        if (rating < 1 || rating > 5) {
            throw new BookingException("Rating must be between 1 and 5.", 400);
        }
        if (comment == null || comment.isBlank()) {
            throw new BookingException("Review comment is required.", 400);
        }
        Reservation res = reservationRepository.findByConfirmationCode(confirmationCode.trim().toUpperCase())
                .orElseThrow(() -> new BookingException("Reservation not found.", 404));
        if (res.getStatus() != ReservationStatus.CHECKED_OUT) {
            throw new BookingException("Reviews can only be submitted after check-out.", 409);
        }
        if (currentUser != null && currentUser.getRole() == Role.GUEST) {
            User owner = res.getGuest().getUserAccount();
            if (owner != null && !owner.getId().equals(currentUser.getId())) {
                throw new BookingException("You can only review your own reservation.", 403);
            }
        }
        if (reviewRepository.findByReservationId(res.getId()).isPresent()) {
            throw new BookingException("A review has already been submitted for this reservation.", 409);
        }
        Review saved = reviewRepository.save(new Review(res, rating, comment.trim()));
        if (auditService != null) {
            auditService.record(res.getGuest().getEmail(), "REVIEW_SUBMITTED", "Review",
                    String.valueOf(saved.getId()), "Rating " + rating + "/5 for " + res.getConfirmationCode());
        }
        return saved;
    }

    @Transactional
    public Review toggleApproval(Long reviewId, String actorUsername) {
        Review rv = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BookingException("Review not found.", 404));
        rv.setApproved(!rv.isApproved());
        Review saved = reviewRepository.save(rv);
        if (auditService != null) {
            auditService.record(actorUsername, "REVIEW_MODERATED", "Review",
                    String.valueOf(saved.getId()), "Approved=" + saved.isApproved());
        }
        return saved;
    }

    public List<Review> listApproved() {
        return reviewRepository.findApprovedDetailed();
    }

    public List<Review> listAll() {
        return reviewRepository.findAllDetailed();
    }

    public double getAverageRating() {
        List<Review> approved = reviewRepository.findApprovedDetailed();
        if (approved.isEmpty()) {
            return 0.0;
        }
        return approved.stream().mapToInt(Review::getRating).average().orElse(0.0);
    }
}
