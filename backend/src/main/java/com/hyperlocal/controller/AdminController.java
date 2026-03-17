package com.hyperlocal.controller;

import com.hyperlocal.entity.Booking;
import com.hyperlocal.entity.TechnicianProfile;
import com.hyperlocal.entity.VerificationStatus;
import com.hyperlocal.repository.BookingRepository;
import com.hyperlocal.repository.TechnicianProfileRepository;
import com.hyperlocal.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private TechnicianProfileRepository techProfileRepo;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/pending-techs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TechnicianProfile>> getPendingTechs() {
        return ResponseEntity.ok(techProfileRepo.findByVerificationStatus(VerificationStatus.PENDING));
    }

    @PutMapping("/approve-tech/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TechnicianProfile> approveTech(@PathVariable Long id, @RequestParam VerificationStatus status) {
        TechnicianProfile profile = techProfileRepo.findById(id).orElseThrow();
        profile.setVerificationStatus(status);
        techProfileRepo.save(profile);
        
        notificationService.sendBookingNotification(profile.getUser(), "Your account has been " + status.name());
        
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/bookings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingRepository.findAll());
    }
}
