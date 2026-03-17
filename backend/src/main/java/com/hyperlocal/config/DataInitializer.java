package com.hyperlocal.config;

import com.hyperlocal.entity.*;
import com.hyperlocal.repository.ServiceRepository;
import com.hyperlocal.repository.TechnicianProfileRepository;
import com.hyperlocal.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository,
                                   ServiceRepository serviceRepository,
                                   TechnicianProfileRepository technicianProfileRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            // Create Admin
            if (!userRepository.existsByEmail("admin@service.com")) {
                User admin = new User();
                admin.setName("Admin");
                admin.setEmail("admin@service.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
            }

            // Create Technician
            if (!userRepository.existsByEmail("tech@service.com")) {
                User tech = new User();
                tech.setName("John Technician");
                tech.setEmail("tech@service.com");
                tech.setPassword(passwordEncoder.encode("tech123"));
                tech.setRole(Role.TECHNICIAN);
                userRepository.save(tech);

                TechnicianProfile profile = new TechnicianProfile();
                profile.setUser(tech);
                profile.setUserId(tech.getId());
                profile.setVerificationStatus(VerificationStatus.APPROVED);
                profile.setIsAvailable(true);
                profile.setRating(4.8);
                profile.setTotalJobs(12);
                profile.setLastLatitude(12.9698); // Whitefield approx
                profile.setLastLongitude(77.7499);
                technicianProfileRepository.save(profile);
            }

            // Create Customer
            if (!userRepository.existsByEmail("user@service.com")) {
                User customer = new User();
                customer.setName("Alice Customer");
                customer.setEmail("user@service.com");
                customer.setPassword(passwordEncoder.encode("user123"));
                customer.setRole(Role.CUSTOMER);
                userRepository.save(customer);
            }

            // Create Services
            if (serviceRepository.count() == 0) {
                List<String> serviceNames = Arrays.asList(
                    "Electrician", "Plumbing", "AC Repair", "Washing Machine Repair",
                    "Refrigerator Repair", "RO Service", "TV Installation", "Fan Repair",
                    "Switch/Socket Repair", "Pipe Leakage Fix", "Bathroom Cleaning",
                    "Kitchen Cleaning", "Full Home Cleaning", "Pest Control",
                    "Sofa Cleaning", "Water Tank Cleaning", "Geyser Repair",
                    "Inverter Repair", "Carpenter Service", "Door Lock Repair"
                );

                for (int i = 0; i < serviceNames.size(); i++) {
                    Service service = new Service();
                    service.setName(serviceNames.get(i));
                    service.setBasePrice(100.0 + (i * 20));
                    service.setEstimatedTime(30 + (i * 5));
                    serviceRepository.save(service);
                }
            }
        };
    }
}
