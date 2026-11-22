
package com.fixmyneed.controller;

import com.fixmyneed.entity.User;
import com.fixmyneed.repository.UserRepository;
import com.fixmyneed.util.PasswordUtil;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private final UserRepository userRepository;

    public LoginController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            Model model) {

        User user = userRepository.findByEmail(email);

        if (user == null ||
            !PasswordUtil.verifyPassword(password, user.getPassword())) {

            model.addAttribute("error",
                    "Invalid email or password.");

            return "login";
        }

        session.setAttribute("loggedInUser", user.getId());
        session.setAttribute("userRole", user.getRole());

        if (user.getRole().equals("CUSTOMER")) {
            return "redirect:/customer/dashboard";
        }

        if (user.getRole().equals("PROVIDER")) {
            return "redirect:/provider/dashboard";
        }

        session.invalidate();
        model.addAttribute("error", "Invalid account type.");

        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
