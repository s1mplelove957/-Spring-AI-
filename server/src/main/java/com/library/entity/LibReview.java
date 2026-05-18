package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_review")
public class LibReview {
    private Long id;
    private Long userId;
    private Long bookId;
    private Integer rating;
    private String content;
    private Double sentimentScore;
    private String status;
    private LocalDateTime createTime;
}
