package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_dict")
public class SysDict {
    private Long id;
    private String dictType;
    private String dictCode;
    private String dictValue;
    private Integer sortOrder;
    private Integer status;
}
