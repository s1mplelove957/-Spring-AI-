package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_activity_signup")
public class LibActivitySignup {
    private Long id;
    private Long userId;
    private Long activityId;
    private LocalDateTime signupTime;
    private Boolean checkIn;
}
