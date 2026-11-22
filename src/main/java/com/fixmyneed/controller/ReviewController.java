
package com.fixmyneed.controller;

import com.fixmyneed.entity.Booking;
import com.fixmyneed.entity.Review;
import com.fixmyneed.entity.User;
import com.fixmyneed.repository.BookingRepository;
import com.fixmyneed.repository.ReviewRepository;
import com.fixmyneed.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public ReviewController(
            ReviewRepository reviewRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository) {

        this.reviewRepository = reviewRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    // Display review form
    @GetMapping("/review/{id}")
    public String showReviewForm(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        Long customerId =
                (Long) session.getAttribute("loggedInUser");

        if (customerId == null ||
            !"CUSTOMER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        Booking booking =
                bookingRepository.findById(id).orElse(null);

        if (booking == null ||
            !booking.getCustomer().getId().equals(customerId) ||
            !"COMPLETED".equals(booking.getBookingStatus()) ||
            reviewRepository.existsByBookingId(id)) {

            return "redirect:/customer/bookings";
        }

        model.addAttribute("booking", booking);

        return "review-form";
    }

    // Save customer review
    @PostMapping("/review/{id}")
    public String submitReview(
            @PathVariable Long id,
            @RequestParam Integer rating,
            @RequestParam String reviewText,
            HttpSession session,
            Model model) {

        Long customerId =
                (Long) session.getAttribute("loggedInUser");

        if (customerId == null ||
            !"CUSTOMER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        Booking booking =
                bookingRepository.findById(id).orElse(null);

        if (booking == null ||
            !booking.getCustomer().getId().equals(customerId) ||
            !"COMPLETED".equals(booking.getBookingStatus()) ||
            reviewRepository.existsByBookingId(id)) {

            return "redirect:/customer/bookings";
        }

        if (rating == null || rating < 1 || rating > 5 ||
            reviewText == null || reviewText.trim().length() > 1000) {

            model.addAttribute("error", "Please enter a valid rating and review.");
            model.addAttribute("booking", booking);
            return "review-form";
        }

        User customer =
                userRepository.findById(customerId).orElse(null);

        if (customer == null) {
            session.invalidate();
            return "redirect:/login";
        }

        Review review = new Review();

        review.setBooking(booking);
        review.setCustomer(customer);
        review.setProvider(booking.getProvider());
        review.setRating(rating);
        review.setReviewText(reviewText.trim());

        reviewRepository.save(review);

        return "redirect:/customer/booking";
    }
}
