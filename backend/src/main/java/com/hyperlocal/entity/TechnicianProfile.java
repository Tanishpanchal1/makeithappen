package com.hyperlocal.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class TechnicianProfile {
    @Id
    private Long userId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    private Double rating = 0.0;
    private Integer totalJobs = 0;
    private Boolean isAvailable = false;
    
    // Last known location
    private Double lastLatitude;
    private Double lastLongitude;
}
