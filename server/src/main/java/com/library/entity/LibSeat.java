package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_seat")
public class LibSeat {
    private Long id;
    private String roomName;
    private String seatNo;
    private String floor;
    private String status;
    private LocalDateTime createTime;
}
