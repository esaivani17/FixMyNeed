
package com.fixmyneed.controller;

import com.fixmyneed.entity.User;
import com.fixmyneed.entity.Review;
import com.fixmyneed.repository.UserRepository;
import com.fixmyneed.repository.ReviewRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class CustomerReviewController {

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;

    public CustomerReviewController(
            UserRepository userRepository,
            ReviewRepository reviewRepository) {

        this.userRepository = userRepository;
        this.reviewRepository = reviewRepository;
    }

    // Display customer reviews
    @GetMapping("/customer/reviews")
    public String showCustomerReviews(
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

        List<Review> reviews =
                reviewRepository.findByCustomer(customer);

        model.addAttribute("reviews", reviews);
        model.addAttribute("customer", customer);

        return "customer-reviews";
    }
}
