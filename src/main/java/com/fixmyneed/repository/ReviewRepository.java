
package com.fixmyneed.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.fixmyneed.entity.Review;
import com.fixmyneed.entity.User;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Find reviews given to a provider
    List<Review> findByProvider(User provider);

    // Check whether a booking already has a review
    boolean existsByBookingId(Long bookingId);

    // Find reviews submitted by a customer
    List<Review> findByCustomer(User customer);
}
