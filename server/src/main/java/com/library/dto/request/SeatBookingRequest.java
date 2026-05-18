package com.library.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class SeatBookingRequest {
    private Long seatId;
    private LocalDate bookingDate;
    private String timeSlot;
}
