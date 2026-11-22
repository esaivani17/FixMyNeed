
package com.fixmyneed.controller;

import com.fixmyneed.entity.User;
import com.fixmyneed.entity.Booking;
import com.fixmyneed.repository.UserRepository;
import com.fixmyneed.repository.BookingRepository;
import com.fixmyneed.repository.ReviewRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Controller
public class CustomerBookingController {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;

    public CustomerBookingController(
            UserRepository userRepository,
            BookingRepository bookingRepository,
            ReviewRepository reviewRepository) {

        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
    }

    // Display customer bookings
    @GetMapping("/customer/bookings")
    public String showCustomerBookings(
            HttpSession session, Model model) {

        Long customerId =
                (Long) session.getAttribute("loggedInUser");

        if (customerId == null ||
            !"CUSTOMER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        User customer =
                userRepository.findById(customerId).orElse(null);

        if (customer == null) {
            session.invalidate();
            return "redirect:/login";
        }

        List<Booking> bookings =
                bookingRepository.findByCustomer(customer);

        // Find bookings that already have reviews
        Set<Long> reviewedBookingIds = new HashSet<>();

        for (Booking booking : bookings) {

            if (reviewRepository.existsByBookingId(booking.getId())) {
                reviewedBookingIds.add(booking.getId());
            }
        }

        model.addAttribute("bookings", bookings);

        model.addAttribute(
                "reviewedBookingIds", reviewedBookingIds);

        return "customer-bookings";
    }
}
