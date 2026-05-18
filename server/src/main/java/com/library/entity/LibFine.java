package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_fine")
public class LibFine {
    private Long id;
    private Long userId;
    private Long borrowRecordId;
    private BigDecimal amount;
    private Boolean paid;
    private LocalDateTime payTime;
    private LocalDateTime createTime;
}
