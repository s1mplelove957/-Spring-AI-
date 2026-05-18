package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_seat_booking")
public class LibSeatBooking {
    private Long id;
    private Long userId;
    private Long seatId;
    private LocalDate bookingDate;
    private String timeSlot;
    private String status;
    private LocalDateTime createTime;
}
