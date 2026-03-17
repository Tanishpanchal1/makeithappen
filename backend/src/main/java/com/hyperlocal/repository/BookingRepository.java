package com.hyperlocal.repository;

import com.hyperlocal.entity.Booking;
import com.hyperlocal.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomerOrderByCreatedAtDesc(User customer);
    List<Booking> findByTechnicianOrderByCreatedAtDesc(User technician);
}
