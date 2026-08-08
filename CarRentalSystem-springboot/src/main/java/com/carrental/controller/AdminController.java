package com.carrental.controller;

import com.carrental.entity.Booking;
import com.carrental.entity.User;
import com.carrental.service.BookingService;
import com.carrental.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin-only panel. Access is enforced centrally in SecurityConfig
 * (.requestMatchers("/admin/**").hasRole("ADMIN")) — no ad-hoc email checks
 * like the original app's `"admin@gmail.com".equals(email)`.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Booking> bookings = bookingService.findAll();
        long cancelled = bookings.stream().filter(b -> "cancelled".equals(b.getStatus())).count();
        model.addAttribute("totalBookings", bookings.size());
        model.addAttribute("cancelledBookings", cancelled);
        model.addAttribute("activeBookings", bookings.size() - cancelled);
        model.addAttribute("totalUsers", userService.findAll().size());
        model.addAttribute("recentBookings", bookings.stream().limit(5).toList());
        return "admin/dashboard";
    }

    @GetMapping("/bookings")
    public String bookings(Model model) {
        model.addAttribute("bookings", bookingService.findAll());
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/delete")
    public String deleteBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return "redirect:/admin/bookings";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, Model model) {
        User user = userService.findAll().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst()
                .orElse(null);
        // Safety net: never let the admin panel be used to delete the last admin account.
        if (user != null && "ROLE_ADMIN".equals(user.getRole())) {
            long adminCount = userService.findAll().stream()
                    .filter(u -> "ROLE_ADMIN".equals(u.getRole()))
                    .count();
            if (adminCount <= 1) {
                return "redirect:/admin/users?error=cannotDeleteLastAdmin";
            }
        }
        userService.deleteById(id);
        return "redirect:/admin/users";
    }
}
