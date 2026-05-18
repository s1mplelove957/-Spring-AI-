package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.entity.LibBook;
import com.library.entity.LibBorrowRecord;
import com.library.entity.SysNotification;
import com.library.entity.SysUser;
import com.library.exception.BusinessException;
import com.library.mapper.LibBookMapper;
import com.library.mapper.LibBorrowRecordMapper;
import com.library.mapper.SysNotificationMapper;
import com.library.mapper.SysUserMapper;
import com.library.service.ReaderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReaderServiceImpl implements ReaderService {

    private final SysUserMapper userMapper;
    private final SysNotificationMapper notificationMapper;
    private final LibBorrowRecordMapper borrowRecordMapper;
    private final LibBookMapper bookMapper;

    @Override
    public SysUser getUserProfile(String username) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    @Override
    public Integer getCreditScore(String username) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user.getCreditScore();
    }

    @Override
    public List<SysNotification> getNotifications(String username) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return notificationMapper.selectList(
                new LambdaQueryWrapper<SysNotification>()
                        .eq(SysNotification::getUserId, user.getId())
                        .orderByDesc(SysNotification::getCreateTime)
        );
    }

    @Override
    public List<Map<String, Object>> getBorrowingHistory(String username) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        List<LibBorrowRecord> records = borrowRecordMapper.selectList(
                new LambdaQueryWrapper<LibBorrowRecord>()
                        .eq(LibBorrowRecord::getUserId, user.getId())
                        .orderByDesc(LibBorrowRecord::getCreateTime)
        );
        if (records.isEmpty()) {
            return List.of();
        }

        List<Long> bookIds = records.stream()
                .map(LibBorrowRecord::getBookId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, LibBook> bookMap = bookIds.isEmpty()
                ? Map.of()
                : bookMapper.selectBatchIds(bookIds).stream()
                .collect(Collectors.toMap(LibBook::getId, Function.identity()));

        List<Map<String, Object>> result = new ArrayList<>(records.size());
        for (LibBorrowRecord record : records) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", record.getId());
            item.put("userId", record.getUserId());
            item.put("instanceId", record.getInstanceId());
            item.put("bookId", record.getBookId());
            item.put("borrowTime", record.getBorrowTime());
            item.put("dueTime", record.getDueTime());
            item.put("returnTime", record.getReturnTime());
            item.put("renewCount", record.getRenewCount());
            item.put("status", record.getStatus());
            item.put("createTime", record.getCreateTime());

            LibBook book = bookMap.get(record.getBookId());
            if (book != null) {
                item.put("bookTitle", book.getTitle());
                item.put("title", book.getTitle());
                item.put("author", book.getAuthor());
            }
            result.add(item);
        }
        return result;
    }

    @Override
    public void updateProfile(String username, SysUser updatedUser) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (updatedUser.getRealName() != null) user.setRealName(updatedUser.getRealName());
        if (updatedUser.getPhone() != null) user.setPhone(updatedUser.getPhone());
        if (updatedUser.getEmail() != null) user.setEmail(updatedUser.getEmail());
        if (updatedUser.getAvatar() != null) user.setAvatar(updatedUser.getAvatar());
        userMapper.updateById(user);
        log.info("用户 {} 更新个人信息", username);
    }
}
