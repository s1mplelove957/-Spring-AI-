package com.library.controller.reader;

import com.library.dto.response.Result;
import com.library.entity.SysNotification;
import com.library.entity.SysUser;
import com.library.service.ReaderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/reader")
public class ReaderController {

    private final ReaderService readerService;

    @GetMapping("/profile")
    public Result<SysUser> getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SysUser user = readerService.getUserProfile(authentication.getName());
        return Result.success(user);
    }

    @GetMapping("/credit")
    public Result<Integer> getCredit() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Integer credit = readerService.getCreditScore(authentication.getName());
        return Result.success(credit);
    }

    @GetMapping("/notifications")
    public Result<List<SysNotification>> getNotifications() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        List<SysNotification> notifications = readerService.getNotifications(authentication.getName());
        return Result.success(notifications);
    }

    @GetMapping("/borrow-history")
    public Result<List<Map<String, Object>>> getBorrowHistory() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        List<Map<String, Object>> history = readerService.getBorrowingHistory(authentication.getName());
        return Result.success(history);
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody SysUser sysUser) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        readerService.updateProfile(authentication.getName(), sysUser);
        return Result.success();
    }
}
