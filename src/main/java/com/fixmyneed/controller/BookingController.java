
package com.fixmyneed.controller;

import com.fixmyneed.entity.Booking;
import com.fixmyneed.entity.User;
import com.fixmyneed.repository.BookingRepository;
import com.fixmyneed.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookingController {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public BookingController(
            BookingRepository bookingRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/booking/create/{id}")
    public String showBookingForm(
            @PathVariable Long id,
            HttpSession session,
            org.springframework.ui.Model model) {

        Long customerId =
                (Long) session.getAttribute("loggedInUser");

        if (customerId == null ||
            !"CUSTOMER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        User provider = userRepository.findById(id).orElse(null);

        if (provider == null ||
            !"PROVIDER".equals(provider.getRole()) ||
            !Boolean.TRUE.equals(provider.getAvailable())) {
            return "redirect:/customer/dashboard";
        }

        model.addAttribute("provider", provider);

        return "booking-form";
    }

    @PostMapping("/booking/create")
    public String createBooking(
            @RequestParam Long providerId,
            @RequestParam String problemDescription,
            @RequestParam String serviceAddress,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long customerId =
                (Long) session.getAttribute("loggedInUser");

        if (customerId == null ||
            !"CUSTOMER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        problemDescription = problemDescription.trim();
        serviceAddress = serviceAddress.trim();

        if (problemDescription.isEmpty() ||
            problemDescription.length() > 1000 ||
            serviceAddress.isEmpty() ||
            serviceAddress.length() > 500) {

            redirectAttributes.addFlashAttribute(
                    "error", "Please enter valid booking details.");

            return "redirect:/booking/create/" + providerId;
        }

        User customer = userRepository.findById(customerId).orElse(null);
        User provider = userRepository.findById(providerId).orElse(null);

        if (customer == null ||
            provider == null ||
            !"PROVIDER".equals(provider.getRole()) ||
            !Boolean.TRUE.equals(provider.getAvailable())) {

            return "redirect:/customer/dashboard";
        }

        Booking booking = new Booking();

        booking.setCustomer(customer);
        booking.setProvider(provider);
        booking.setProblemDescription(problemDescription);
        booking.setServiceAddress(serviceAddress);
        booking.setBookingStatus("PENDING");
        booking.setPaymentStatus("NOT_PAID");

        bookingRepository.save(booking);

        redirectAttributes.addFlashAttribute(
                "success", "Your booking request was submitted.");

        return "redirect:/customer/dashboard";
    }
}
