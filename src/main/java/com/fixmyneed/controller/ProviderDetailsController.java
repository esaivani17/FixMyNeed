
package com.fixmyneed.controller;

import com.fixmyneed.entity.User;
import com.fixmyneed.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class ProviderDetailsController {

    private final UserRepository userRepository;

    public ProviderDetailsController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Public provider details
    @GetMapping("/provider/details/{id}")
    public String showProviderDetails(
            @PathVariable Long id,
            Model model) {

        User provider =
                userRepository.findById(id).orElse(null);

        if (provider == null ||
            !"PROVIDER".equals(provider.getRole()) ||
            !Boolean.TRUE.equals(provider.getAvailable())) {

            return "redirect:/";
        }

        model.addAttribute("provider", provider);

        return "provider-details";
    }
}
