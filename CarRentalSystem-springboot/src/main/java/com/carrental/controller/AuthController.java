package com.carrental.controller;

import com.carrental.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Handles the login page (actual credential check is delegated to Spring Security,
 * see SecurityConfig#filterChain) and self-service signup.
 */
@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                             @RequestParam(value = "logout", required = false) String logout,
                             Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid email or password.");
        }
        if (logout != null) {
            model.addAttribute("message", "You have been logged out.");
        }
        return "auth/login";
    }

    @GetMapping("/signup")
    public String signupPage() {
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String signup(@RequestParam String name,
                          @RequestParam String email,
                          @RequestParam String password,
                          @RequestParam String address,
                          @RequestParam Integer pincode,
                          Model model) {
        try {
            userService.registerUser(name, email, password, address, pincode);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/signup";
        }
        model.addAttribute("message", "Account created successfully. Please log in.");
        return "auth/login";
    }
}
