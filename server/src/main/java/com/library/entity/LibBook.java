package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_book")
public class LibBook {
    private Long id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private String publishYear;
    private String clcCategory;
    private String tags;
    private String description;
    private String coverUrl;
    private Integer totalQty;
    private Integer availableQty;
    private Integer borrowerCount;
    private Double rating;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
