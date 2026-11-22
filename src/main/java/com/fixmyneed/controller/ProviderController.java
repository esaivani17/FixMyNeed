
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
public class ProviderController {

    private final UserRepository userRepository;

    public ProviderController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/provider/availability")
    public String showAvailability(
            HttpSession session, Model model) {

        Long userId =
                (Long) session.getAttribute("loggedInUser");

        if (userId == null ||
            !"PROVIDER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("user", user);

        return "provider-availability";
    }

    @PostMapping("/provider/availability")
    public String updateAvailability(
            @RequestParam Boolean available,
            HttpSession session) {

        Long userId =
                (Long) session.getAttribute("loggedInUser");

        if (userId == null ||
            !"PROVIDER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        user.setAvailable(available);
        userRepository.save(user);

        return "redirect:/provider/availability";
    }
}
