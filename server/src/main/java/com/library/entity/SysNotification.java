package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_notification")
public class SysNotification {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String channel;
    private Boolean isRead;
    private LocalDateTime createTime;
}
