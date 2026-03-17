package com.hyperlocal.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String message;
    private String type; // BOOKING_UPDATE, ALLOCATION, GENERAL

    private Boolean isRead = false;
    private LocalDateTime createdAt = LocalDateTime.now();
}
