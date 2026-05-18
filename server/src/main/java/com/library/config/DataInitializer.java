package com.library.config;

import com.library.entity.SysUser;
import com.library.entity.SysRole;
import com.library.entity.SysRolePermission;
import com.library.entity.SysPermission;
import com.library.mapper.SysUserMapper;
import com.library.mapper.SysRoleMapper;
import com.library.mapper.SysRolePermissionMapper;
import com.library.mapper.SysPermissionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysPermissionMapper permissionMapper;

    @Override
    @Transactional
    public void run(String... args) {
        if (userMapper.selectCount(null) > 0) {
            log.info("用户表已有数据，跳过初始化");
            return;
        }
        log.info("开始初始化默认账号...");

        SysUser admin = new SysUser();
        admin.setUsername("admin");
        admin.setPassword("admin123");
        admin.setRealName("系统管理员");
        admin.setRole("ADMIN");
        admin.setCreditScore(100);
        admin.setPoints(0);
        admin.setStatus(1);
        userMapper.insert(admin);

        SysUser reader = new SysUser();
        reader.setUsername("reader");
        reader.setPassword("reader123");
        reader.setRealName("测试读者");
        reader.setRole("READER");
        reader.setCreditScore(100);
        reader.setPoints(0);
        reader.setStatus(1);
        userMapper.insert(reader);

        SysUser cataloger = new SysUser();
        cataloger.setUsername("cataloger");
        cataloger.setPassword("cataloger123");
        cataloger.setRealName("采编馆员");
        cataloger.setRole("CATALOGER");
        cataloger.setCreditScore(100);
        cataloger.setPoints(0);
        cataloger.setStatus(1);
        userMapper.insert(cataloger);

        SysUser circulation = new SysUser();
        circulation.setUsername("circulation");
        circulation.setPassword("circulation123");
        circulation.setRealName("流通馆员");
        circulation.setRole("CIRCULATION");
        circulation.setCreditScore(100);
        circulation.setPoints(0);
        circulation.setStatus(1);
        userMapper.insert(circulation);

        log.info("默认账号初始化完成: admin/admin123, reader/reader123, cataloger/cataloger123, circulation/circulation123");
    }
}
