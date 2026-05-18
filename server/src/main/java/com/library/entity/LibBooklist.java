package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_booklist")
public class LibBooklist {
    private Long id;
    private Long userId;
    private String title;
    private String description;
    private String bookIds;
    private Boolean isPublic;
    private LocalDateTime createTime;
}
