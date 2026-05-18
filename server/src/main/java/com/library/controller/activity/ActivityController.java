package com.library.controller.activity;

import com.library.dto.response.Result;
import com.library.service.ActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/activities")
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping
    public Result<Map<String, Object>> getActivities(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> result = activityService.getActivities(page, size);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getActivity(@PathVariable Long id) {
        Map<String, Object> activity = activityService.getActivity(id);
        return Result.success(activity);
    }

    @PostMapping("/{id}/signup")
    public Result<Map<String, Object>> signup(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> result = activityService.signup(authentication.getName(), id);
        return Result.success(result);
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancelSignup(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        activityService.cancelSignup(authentication.getName(), id);
        return Result.success();
    }

    @GetMapping("/admin")
    public Result<Map<String, Object>> getAdminActivities(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type) {
        Map<String, Object> result = activityService.getAdminActivities(page, size, keyword, type);
        return Result.success(result);
    }

    @PostMapping("/admin")
    public Result<Void> createActivity(@RequestBody Map<String, Object> activity) {
        activityService.saveActivity(activity);
        return Result.success();
    }

    @PutMapping("/admin")
    public Result<Void> updateActivity(@RequestBody Map<String, Object> activity) {
        activityService.saveActivity(activity);
        return Result.success();
    }

    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return Result.success();
    }
}
