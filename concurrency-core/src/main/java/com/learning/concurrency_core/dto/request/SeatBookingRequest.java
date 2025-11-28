package com.learning.concurrency_core.dto.request;


import lombok.Data;

@Data
public class SeatBookingRequest {
    private Long seatId;
    private String updatedBy;
}