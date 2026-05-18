package com.library.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_config")
public class SysConfig {
    private Long id;
    private String configKey;
    private String configValue;
    private String description;
}
