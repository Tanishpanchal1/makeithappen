package com.hyperlocal.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingRequest {
    private Long serviceId;
    private Double latitude;
    private Double longitude;
    private String address;
}
