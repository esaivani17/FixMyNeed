
package com.fixmyneed.controller;

import com.fixmyneed.entity.User;
import com.fixmyneed.entity.Review;
import com.fixmyneed.repository.UserRepository;
import com.fixmyneed.repository.ReviewRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class ProviderReviewController {

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;

    public ProviderReviewController(
            UserRepository userRepository,
            ReviewRepository reviewRepository) {

        this.userRepository = userRepository;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping("/provider/reviews/{id}")
    public String showProviderReviews(
            @PathVariable Long id,
            Model model) {

        User provider =
                userRepository.findById(id).orElse(null);

        if (provider == null ||
            !"PROVIDER".equals(provider.getRole())) {

            return "redirect:/";
        }

        List<Review> reviews =
                reviewRepository.findByProvider(provider);

        double averageRating = 0;

        if (!reviews.isEmpty()) {

            int totalRating = 0;

            for (Review review : reviews) {
                totalRating += review.getRating();
            }

            averageRating =
                    (double) totalRating / reviews.size();
        }

        model.addAttribute("provider", provider);
        model.addAttribute("reviews", reviews);
        model.addAttribute("averageRating", averageRating);
        model.addAttribute("reviewCount", reviews.size());

        return "provider-reviews";
    }
}
