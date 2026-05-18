package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_permission")
public class SysPermission {
    private Long id;
    private String name;
    private String permissionKey;
    private String type;
    private Long parentId;
    private LocalDateTime createTime;
}
