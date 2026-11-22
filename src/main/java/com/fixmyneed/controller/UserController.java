
package com.fixmyneed.controller;

import com.fixmyneed.entity.User;
import com.fixmyneed.repository.UserRepository;
import com.fixmyneed.util.PasswordUtil;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String password,
            @RequestParam String role,
            @RequestParam(required = false) String serviceCategory,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String description,
            Model model) {

        // Remove extra spaces
        name = name.trim();
        email = email.trim().toLowerCase();
        phone = phone.trim();

        // Email validation
        String emailPattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        if (!email.matches(emailPattern)) {
            model.addAttribute("error",
                    "Please enter a valid email address.");
            return "register";
        }

        // Phone validation
        String phonePattern = "^[6-9][0-9]{9}$";

        if (!phone.matches(phonePattern)) {
            model.addAttribute("error",
                    "Please enter a valid 10-digit mobile number.");
            return "register";
        }

        // Password validation
        if (password.length() < 8) {
            model.addAttribute("error",
                    "Password must contain at least 8 characters.");
            return "register";
        }

        // Account type validation
        if (!role.equals("CUSTOMER") && !role.equals("PROVIDER")) {
            model.addAttribute("error",
                    "Please select a valid account type.");
            return "register";
        }

        // Provider details validation
        if (role.equals("PROVIDER") &&
                (serviceCategory == null || serviceCategory.isBlank()
                || location == null || location.isBlank())) {

            model.addAttribute("error",
                    "Please enter your service category and location.");
            return "register";
        }

        // Check duplicate email
        if (userRepository.existsByEmail(email)) {
            model.addAttribute("error",
                    "Email is already registered.");
            return "register";
        }

        // Create user
        User user = new User();

        user.setName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(PasswordUtil.hashPassword(password));
        user.setRole(role);

        if (role.equals("PROVIDER")) {
            user.setServiceCategory(serviceCategory);
            user.setLocation(location);
            user.setDescription(description);
            user.setAvailable(true);
        }

        // Save user in MySQL
        userRepository.save(user);

        return "redirect:/login?registered";
    }
}
