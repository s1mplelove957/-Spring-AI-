package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_activity")
public class LibActivity {
    private Long id;
    private String title;
    private String description;
    private String activityType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;
    private Integer quota;
    private Integer signupCount;
    private String status;
    private String coverUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
