
package com.fixmyneed.controller;

import com.fixmyneed.entity.User;
import com.fixmyneed.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserRepository userRepository;

    public DashboardController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/customer/dashboard")
    public String customerDashboard(
            HttpSession session, Model model) {

        Long userId = (Long) session.getAttribute("loggedInUser");

        if (userId == null ||
            !"CUSTOMER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        User user = userRepository.findById(userId).orElse(null);

        if (user == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("user", user);

        return "customer-dashboard";
    }

    @GetMapping("/provider/dashboard")
    public String providerDashboard(
            HttpSession session, Model model) {

        Long userId = (Long) session.getAttribute("loggedInUser");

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

        return "provider-dashboard";
    }
}
