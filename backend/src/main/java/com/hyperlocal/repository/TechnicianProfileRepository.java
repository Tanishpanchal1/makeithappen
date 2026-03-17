package com.hyperlocal.repository;

import com.hyperlocal.entity.TechnicianProfile;
import com.hyperlocal.entity.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TechnicianProfileRepository extends JpaRepository<TechnicianProfile, Long> {
    List<TechnicianProfile> findByVerificationStatus(VerificationStatus status);
    List<TechnicianProfile> findByIsAvailableTrueAndVerificationStatus(VerificationStatus status);
}
