
package com.fixmyneed.controller;

import com.fixmyneed.entity.Booking;
import com.fixmyneed.entity.User;
import com.fixmyneed.repository.BookingRepository;
import com.fixmyneed.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ProviderBookingController {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public ProviderBookingController(
            BookingRepository bookingRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    // Display provider bookings
    @GetMapping("/provider/bookings")
    public String showBookings(
            HttpSession session, Model model) {

        Long providerId =
                (Long) session.getAttribute("loggedInUser");

        if (providerId == null ||
            !"PROVIDER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        User provider =
                userRepository.findById(providerId).orElse(null);

        if (provider == null) {
            session.invalidate();
            return "redirect:/login";
        }

        List<Booking> bookings =
                bookingRepository.findByProvider(provider);

        model.addAttribute("bookings", bookings);

        return "provider-bookings";
    }

    // Accept booking request
    @PostMapping("/provider/booking/{id}/accept")
    public String acceptBooking(
            @PathVariable Long id,
            HttpSession session) {

        Long providerId =
                (Long) session.getAttribute("loggedInUser");

        if (providerId == null ||
            !"PROVIDER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        User provider =
                userRepository.findById(providerId).orElse(null);

        Booking booking =
                bookingRepository.findById(id).orElse(null);

        if (provider == null || booking == null) {
            return "redirect:/provider/bookings";
        }

        if (!booking.getProvider().getId().equals(providerId) ||
            !"PENDING".equals(booking.getBookingStatus())) {
            return "redirect:/provider/bookings";
        }

        List<Booking> activeBookings =
                bookingRepository.findByProviderAndBookingStatus(
                        provider, "ACCEPTED");

        if (!activeBookings.isEmpty()) {
            return "redirect:/provider/bookings";
        }

        booking.setBookingStatus("ACCEPTED");
        bookingRepository.save(booking);

        return "redirect:/provider/bookings";
    }

    // Reject booking request
    @PostMapping("/provider/booking/{id}/reject")
    public String rejectBooking(
            @PathVariable Long id,
            HttpSession session) {

        Long providerId =
                (Long) session.getAttribute("loggedInUser");

        if (providerId == null ||
            !"PROVIDER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        Booking booking =
                bookingRepository.findById(id).orElse(null);

        if (booking == null ||
            !booking.getProvider().getId().equals(providerId) ||
            !"PENDING".equals(booking.getBookingStatus())) {
            return "redirect:/provider/bookings";
        }

        booking.setBookingStatus("REJECTED");
        bookingRepository.save(booking);

        return "redirect:/provider/bookings";
    }

    // Display service completion form
    @GetMapping("/provider/booking/{id}/complete")
    public String showCompleteForm(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        Long providerId =
                (Long) session.getAttribute("loggedInUser");

        if (providerId == null ||
            !"PROVIDER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        Booking booking =
                bookingRepository.findById(id).orElse(null);

        if (booking == null ||
            !booking.getProvider().getId().equals(providerId) ||
            !"ACCEPTED".equals(booking.getBookingStatus())) {
            return "redirect:/provider/bookings";
        }

        model.addAttribute("booking", booking);

        return "complete-booking";
    }

    // Complete service and save final amount
    @PostMapping("/provider/booking/{id}/complete")
    public String completeBooking(
            @PathVariable Long id,
            @RequestParam Double finalAmount,
            HttpSession session) {

        Long providerId =
                (Long) session.getAttribute("loggedInUser");

        if (providerId == null ||
            !"PROVIDER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        Booking booking =
                bookingRepository.findById(id).orElse(null);

        if (booking == null ||
            !booking.getProvider().getId().equals(providerId) ||
            !"ACCEPTED".equals(booking.getBookingStatus())) {
            return "redirect:/provider/bookings";
        }

        if (finalAmount == null ||
            !Double.isFinite(finalAmount) ||
            finalAmount <= 0) {
            return "redirect:/provider/booking/" + id + "/complete";
        }

        booking.setFinalAmount(finalAmount);
        booking.setBookingStatus("COMPLETED");

        bookingRepository.save(booking);

        return "redirect:/provider/bookings";
    }
}
