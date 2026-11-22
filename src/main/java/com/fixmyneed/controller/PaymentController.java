
package com.fixmyneed.controller;

import com.fixmyneed.entity.Booking;
import com.fixmyneed.repository.BookingRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PaymentController {

    private final BookingRepository bookingRepository;

    public PaymentController(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }

    // Display payment page
    @GetMapping("/payment/{id}")
    public String showPaymentPage(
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
            !"NOT_PAID".equals(booking.getPaymentStatus())) {

            return "redirect:/customer/bookings";
        }

        model.addAttribute("booking", booking);

        return "payment";
    }

    // Record customer payment
    @PostMapping("/payment/{id}")
    public String makePayment(
            @PathVariable Long id,
            @RequestParam String paymentMethod,
            HttpSession session) {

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
            !"NOT_PAID".equals(booking.getPaymentStatus())) {

            return "redirect:/customer/bookings";
        }

        if (!"CASH".equals(paymentMethod) &&
            !"UPI".equals(paymentMethod)) {

            return "redirect:/payment/" + id;
        }

        booking.setPaymentMethod(paymentMethod);
        booking.setPaymentStatus("PAID");

        bookingRepository.save(booking);

        return "redirect:/customer/bookings";
    }
}
