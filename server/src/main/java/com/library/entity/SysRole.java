package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_role")
public class SysRole {
    private Long id;
    private String roleCode;
    private String roleName;
    private LocalDateTime createTime;
}
