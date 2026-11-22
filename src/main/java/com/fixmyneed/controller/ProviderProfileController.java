
package com.fixmyneed.controller;

import com.fixmyneed.entity.User;
import com.fixmyneed.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ProviderProfileController {

    private final UserRepository userRepository;

    public ProviderProfileController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Display provider profile
    @GetMapping("/provider/profile")
    public String showProfile(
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

        model.addAttribute("provider", provider);

        return "provider-profile";
    }

    // Update provider profile
    @PostMapping("/provider/profile")
    public String updateProfile(
            @RequestParam String name,
            @RequestParam String phone,
            @RequestParam String serviceCategory,
            @RequestParam String location,
            @RequestParam(required = false) String description,
            HttpSession session,
            Model model) {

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

        name = name.trim();
        phone = phone.trim();
        serviceCategory = serviceCategory.trim();
        location = location.trim();

        String phonePattern = "^[6-9][0-9]{9}$";

        if (name.isEmpty() ||
            !phone.matches(phonePattern) ||
            serviceCategory.isEmpty() ||
            location.isEmpty() ||
            (description != null && description.length() > 1000)) {

            model.addAttribute("provider", provider);
            model.addAttribute("error",
                    "Please enter valid profile details.");

            return "provider-profile";
        }

        provider.setName(name);
        provider.setPhone(phone);
        provider.setServiceCategory(serviceCategory);
        provider.setLocation(location);
        provider.setDescription(description);

        userRepository.save(provider);

        return "redirect:/provider/profile?updated";
    }
}
