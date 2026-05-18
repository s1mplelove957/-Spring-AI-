package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_reservation")
public class LibReservation {
    private Long id;
    private Long userId;
    private Long bookId;
    private String status;
    private Integer notifyStatus;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
