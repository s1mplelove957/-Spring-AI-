package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_ticket")
public class LibTicket {
    private Long id;
    private Long userId;
    private String ticketType;
    private String title;
    private String content;
    private String status;
    private Long handlerId;
    private String replyContent;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
