
package com.fixmyneed.controller;

import com.fixmyneed.entity.User;
import com.fixmyneed.entity.Review;
import com.fixmyneed.repository.UserRepository;
import com.fixmyneed.repository.ReviewRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Controller
public class SearchController {

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;

    public SearchController(
            UserRepository userRepository,
            ReviewRepository reviewRepository) {

        this.userRepository = userRepository;
        this.reviewRepository = reviewRepository;
    }

    @GetMapping("/search")
    public String searchProviders(
            @RequestParam String serviceCategory,
            @RequestParam String location,
            @RequestParam(defaultValue = "home") String source,
            Model model) {

        List<User> providers =
                userRepository
                .findByRoleAndServiceCategoryIgnoreCaseAndLocationContainingIgnoreCaseAndAvailableTrue(
                        "PROVIDER",
                        serviceCategory.trim(),
                        location.trim()
                );

        Map<Long, Double> averageRatings = new HashMap<>();
        Map<Long, Integer> reviewCounts = new HashMap<>();

        for (User provider : providers) {

            List<Review> reviews =
                    reviewRepository.findByProvider(provider);

            int totalRating = 0;

            for (Review review : reviews) {
                totalRating += review.getRating();
            }

            double average = 0;

            if (!reviews.isEmpty()) {
                average = (double) totalRating / reviews.size();
            }

            averageRatings.put(provider.getId(), average);
            reviewCounts.put(provider.getId(), reviews.size());
        }

        model.addAttribute("providers", providers);
        model.addAttribute("averageRatings", averageRatings);
        model.addAttribute("reviewCounts", reviewCounts);
        model.addAttribute("serviceCategory", serviceCategory);
        model.addAttribute("location", location);

        if (!"customer".equals(source)) {
            source = "home";
        }

        model.addAttribute("source", source);

        return "search-results";
    }
}
