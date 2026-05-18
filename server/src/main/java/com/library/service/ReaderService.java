package com.library.service;

import com.library.entity.LibBorrowRecord;
import com.library.entity.SysNotification;
import com.library.entity.SysUser;

import java.util.List;
import java.util.Map;

public interface ReaderService {
    SysUser getUserProfile(String username);
    Integer getCreditScore(String username);
    List<SysNotification> getNotifications(String username);
    List<Map<String, Object>> getBorrowingHistory(String username);
    void updateProfile(String username, SysUser user);
}
