package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_book_instance")
public class LibBookInstance {
    private Long id;
    private Long bookId;
    private String barcode;
    private String rfid;
    private String status;
    private String locationFloor;
    private String locationArea;
    private String locationShelf;
    private LocalDateTime createTime;
}
