package com.hyperlocal.controller;

import com.hyperlocal.dto.BookingRequest;
import com.hyperlocal.entity.Booking;
import com.hyperlocal.entity.BookingStatus;
import com.hyperlocal.entity.User;
import com.hyperlocal.repository.BookingRepository;
import com.hyperlocal.repository.UserRepository;
import com.hyperlocal.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private UserRepository userRepository;

    @PostMapping("/create")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Booking> createBooking(@RequestBody BookingRequest request, Authentication authentication) {
        String email = authentication.getName();
        Booking booking = bookingService.createBooking(request, email);
        return ResponseEntity.ok(booking);
    }

    @PutMapping("/{id}/update-status")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('CUSTOMER')")
    public ResponseEntity<Booking> updateStatus(@PathVariable Long id, @RequestParam BookingStatus status, Authentication authentication) {
        String email = authentication.getName();
        Booking booking = bookingService.updateBookingStatus(id, status, email);
        return ResponseEntity.ok(booking);
    }
    
    @PostMapping("/{id}/pay")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Booking> payForBooking(@PathVariable Long id) {
        Booking booking = bookingService.markPaymentSuccess(id);
        return ResponseEntity.ok(booking);
    }
    
    @GetMapping("/my-bookings")
    public ResponseEntity<List<Booking>> getMyBookings(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email).orElseThrow();
        if (user.getRole().name().equals("CUSTOMER")) {
            return ResponseEntity.ok(bookingRepository.findByCustomerOrderByCreatedAtDesc(user));
        } else {
            return ResponseEntity.ok(bookingRepository.findByTechnicianOrderByCreatedAtDesc(user));
        }
    }
}
