package com.carrental.service;

import com.carrental.entity.Booking;
import com.carrental.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    public Booking createBooking(String pickupLoc, String returnLoc, LocalDate pickupDate, LocalDate returnDate,
                                  String name, String email, Long phoneNo, String car) {
        Booking booking = Booking.builder()
                .pickupLoc(pickupLoc)
                .returnLoc(returnLoc)
                .pickupDate(pickupDate)
                .returnDate(returnDate)
                .name(name)
                .email(email)
                .phoneNo(phoneNo)
                .car(car)
                .dateTime(LocalDateTime.now())
                .status("confirmed")
                .build();
        return bookingRepository.save(booking);
    }

    public List<Booking> findForUser(String email, boolean isAdmin) {
        if (isAdmin) {
            return bookingRepository.findAllByOrderByIdDesc();
        }
        return bookingRepository.findByEmailOrderByIdDesc(email);
    }

    public List<Booking> findAll() {
        return bookingRepository.findAllByOrderByIdDesc();
    }

    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    public Booking updateBooking(Long id, String pickupLoc, String returnLoc, LocalDate pickupDate,
                                  LocalDate returnDate, String name, String email, Long phoneNo) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + id));
        booking.setPickupLoc(pickupLoc);
        booking.setReturnLoc(returnLoc);
        booking.setPickupDate(pickupDate);
        booking.setReturnDate(returnDate);
        booking.setName(name);
        booking.setEmail(email);
        booking.setPhoneNo(phoneNo);
        return bookingRepository.save(booking);
    }

    public void cancelBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + id));
        booking.setStatus("cancelled");
        bookingRepository.save(booking);
    }

    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }
}
