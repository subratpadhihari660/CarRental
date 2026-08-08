package com.carrental.controller;

import com.carrental.entity.Booking;
import com.carrental.security.CustomUserDetails;
import com.carrental.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
public class BookingController {

    @Autowired
    private BookingService bookingService;

    private boolean isAdmin(CustomUserDetails principal) {
        return "ROLE_ADMIN".equals(principal.getUser().getRole());
    }

    // -------------------------------------------------------------------
    // Create booking (equivalent of insert.jsp)
    // -------------------------------------------------------------------
    @PostMapping("/book")
    public String book(@RequestParam("pickup") String pickupLoc,
                        @RequestParam("return") String returnLoc,
                        @RequestParam("pickupdate") LocalDate pickupDate,
                        @RequestParam("returndate") LocalDate returnDate,
                        @RequestParam String name,
                        @RequestParam String email,
                        @RequestParam Long phone,
                        @RequestParam("car_name") String carName,
                        Model model) {
        Booking booking = bookingService.createBooking(pickupLoc, returnLoc, pickupDate, returnDate,
                name, email, phone, carName);
        model.addAttribute("bookingId", booking.getId());
        return "redirect:/booked?id=" + booking.getId();
    }

    // -------------------------------------------------------------------
    // Booking confirmation page (equivalent of booked.jsp)
    // -------------------------------------------------------------------
    @GetMapping("/booked")
    public String booked(@RequestParam(value = "id", required = false) Long id, Model model) {
        Optional<Booking> booking = id != null ? bookingService.findById(id) : Optional.empty();
        booking.ifPresent(b -> model.addAttribute("booking", b));
        return "booked";
    }

    // -------------------------------------------------------------------
    // Booking history: own bookings for USER, all bookings for ADMIN
    // (equivalent of account.jsp)
    // -------------------------------------------------------------------
    @GetMapping("/account")
    public String account(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        boolean admin = isAdmin(principal);
        List<Booking> bookings = bookingService.findForUser(principal.getUsername(), admin);
        model.addAttribute("bookings", bookings);
        model.addAttribute("isAdmin", admin);
        model.addAttribute("fullname", principal.getFullname());
        model.addAttribute("email", principal.getUsername());
        return "account";
    }

    // -------------------------------------------------------------------
    // Edit booking form (equivalent of editpage.jsp + edit.jsp combined)
    // -------------------------------------------------------------------
    @GetMapping("/booking/edit/{id}")
    public String editForm(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal, Model model) {
        Booking booking = bookingService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + id));
        assertOwnerOrAdmin(booking, principal);
        model.addAttribute("booking", booking);
        return "booking/edit";
    }

    // -------------------------------------------------------------------
    // Update booking (equivalent of update.jsp)
    // -------------------------------------------------------------------
    @PostMapping("/booking/update")
    public String update(@RequestParam Long id,
                          @RequestParam("pickup") String pickupLoc,
                          @RequestParam("return") String returnLoc,
                          @RequestParam("pickupdate") LocalDate pickupDate,
                          @RequestParam("returndate") LocalDate returnDate,
                          @RequestParam String name,
                          @RequestParam String email,
                          @RequestParam Long phone,
                          @AuthenticationPrincipal CustomUserDetails principal) {
        Booking existing = bookingService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + id));
        assertOwnerOrAdmin(existing, principal);
        bookingService.updateBooking(id, pickupLoc, returnLoc, pickupDate, returnDate, name, email, phone);
        return isAdmin(principal) ? "redirect:/admin/bookings" : "redirect:/account";
    }

    // -------------------------------------------------------------------
    // Cancel booking (equivalent of cancel.jsp)
    // -------------------------------------------------------------------
    @PostMapping("/booking/cancel/{id}")
    public String cancel(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        Booking existing = bookingService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + id));
        assertOwnerOrAdmin(existing, principal);
        bookingService.cancelBooking(id);
        return isAdmin(principal) ? "redirect:/admin/bookings" : "redirect:/account";
    }

    private void assertOwnerOrAdmin(Booking booking, CustomUserDetails principal) {
        boolean owner = booking.getEmail().equalsIgnoreCase(principal.getUsername());
        if (!owner && !isAdmin(principal)) {
            throw new AccessDeniedException("You may only manage your own bookings.");
        }
    }
}
