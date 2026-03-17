package com.hyperlocal.service;

import com.hyperlocal.dto.BookingRequest;
import com.hyperlocal.entity.*;
import com.hyperlocal.repository.BookingRepository;
import com.hyperlocal.repository.ServiceRepository;
import com.hyperlocal.repository.TechnicianProfileRepository;
import com.hyperlocal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TechnicianProfileRepository techProfileRepo;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String TECH_GEO_KEY = "technicians:locations";

    // Call this whenever a technician updates their location
    public void updateTechnicianLocation(Long techId, double lat, double lon) {
        redisTemplate.opsForGeo().add(TECH_GEO_KEY, new Point(lon, lat), techId.toString());
    }

    @Transactional
    public Booking createBooking(BookingRequest request, String customerEmail) {
        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        com.hyperlocal.entity.Service serviceEntity = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new RuntimeException("Service not found"));

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setService(serviceEntity);
        booking.setLatitude(request.getLatitude());
        booking.setLongitude(request.getLongitude());
        booking.setAddress(request.getAddress());
        booking.setAmount(serviceEntity.getBasePrice());

        // We could look up via REDIS GEO, but for MVP falling back to querying DB:
        List<TechnicianProfile> availableTechs = techProfileRepo.findByIsAvailableTrueAndVerificationStatus(VerificationStatus.APPROVED);
        
        if (availableTechs.isEmpty()) {
            throw new RuntimeException("No technicians available right now");
        }

        // Simulating finding nearest by selecting the first one (or calculating haversine in code)
        // Since we want to use Redis Geo, let's look for nearest in Redis
        GeoResults<RedisGeoCommands.GeoLocation<Object>> radius = redisTemplate.opsForGeo()
                .radius(TECH_GEO_KEY,
                        new Circle(new Point(request.getLongitude(), request.getLatitude()), 
                        new Distance(5.0, org.springframework.data.geo.Metrics.KILOMETERS)));

        User assignedTech = null;

        if (radius != null && !radius.getContent().isEmpty()) {
            // Pick first one
            String techIdStr = (String) radius.getContent().get(0).getContent().getName();
            assignedTech = userRepository.findById(Long.parseLong(techIdStr)).orElse(availableTechs.get(0).getUser());
        } else {
            // fallback
            assignedTech = availableTechs.get(0).getUser();
        }

        booking.setTechnician(assignedTech);
        booking.setStatus(BookingStatus.ASSIGNED);
        booking = bookingRepository.save(booking);

        notificationService.sendBookingNotification(customer, "Your booking is confirmed and assigned to " + assignedTech.getName());
        notificationService.sendBookingNotification(assignedTech, "You have a new booking request for " + serviceEntity.getName());

        return booking;
    }

    @Transactional
    public Booking updateBookingStatus(Long bookingId, BookingStatus status, String email) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        booking.setStatus(status);
        if (status == BookingStatus.COMPLETED) {
            booking.setCompletedAt(LocalDateTime.now());
        }
        booking = bookingRepository.save(booking);

        notificationService.sendBookingNotification(booking.getCustomer(), "Booking status updated to: " + status.name());
        return booking;
    }
    
    @Transactional
    public Booking markPaymentSuccess(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        booking.setPaymentSuccess(true);
        booking.setStatus(BookingStatus.COMPLETED);
        booking.setCompletedAt(LocalDateTime.now());
        bookingRepository.save(booking);
        
        notificationService.sendBookingNotification(booking.getCustomer(), "Payment successful.");
        notificationService.sendBookingNotification(booking.getTechnician(), "User paid for the service.");
        
        return booking;
    }
}
