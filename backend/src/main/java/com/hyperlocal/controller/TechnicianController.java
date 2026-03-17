package com.hyperlocal.controller;

import com.hyperlocal.entity.TechnicianProfile;
import com.hyperlocal.entity.User;
import com.hyperlocal.entity.VerificationStatus;
import com.hyperlocal.repository.TechnicianProfileRepository;
import com.hyperlocal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/tech")
public class TechnicianController {

    @Autowired
    private TechnicianProfileRepository techProfileRepo;

    @Autowired
    private UserRepository userRepository;

    @PutMapping("/status")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public ResponseEntity<TechnicianProfile> toggleAvailability(@RequestParam Boolean isAvailable, Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        TechnicianProfile profile = techProfileRepo.findById(user.getId()).orElseThrow();
        profile.setIsAvailable(isAvailable);
        return ResponseEntity.ok(techProfileRepo.save(profile));
    }

    @PutMapping("/location")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public ResponseEntity<TechnicianProfile> updateLocation(@RequestParam Double lat, @RequestParam Double lon, Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();
        TechnicianProfile profile = techProfileRepo.findById(user.getId()).orElseThrow();
        profile.setLastLatitude(lat);
        profile.setLastLongitude(lon);
        return ResponseEntity.ok(techProfileRepo.save(profile));
    }
}
