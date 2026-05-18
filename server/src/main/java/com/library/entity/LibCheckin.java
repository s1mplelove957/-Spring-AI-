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
@TableName("lib_checkin")
public class LibCheckin {
    private Long id;
    private Long userId;
    private LocalDate checkinDate;
    private LocalDateTime createTime;
}
