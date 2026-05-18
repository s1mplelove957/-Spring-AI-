package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.LibActivity;
import com.library.entity.LibActivitySignup;
import com.library.entity.SysUser;
import com.library.exception.BusinessException;
import com.library.mapper.LibActivityMapper;
import com.library.mapper.LibActivitySignupMapper;
import com.library.mapper.SysUserMapper;
import com.library.service.ActivityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final LibActivityMapper activityMapper;
    private final LibActivitySignupMapper signupMapper;
    private final SysUserMapper userMapper;

    @Override
    public Map<String, Object> getActivities(int page, int size) {
        IPage<LibActivity> pageResult = activityMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<LibActivity>()
                        .orderByDesc(LibActivity::getCreateTime)
        );
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", pageResult.getCurrent());
        result.put("size", pageResult.getSize());
        return result;
    }

    @Override
    public Map<String, Object> getActivity(Long id) {
        LibActivity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException(404, "活动不存在");
        }
        Map<String, Object> result = new HashMap<>();
        result.put("id", activity.getId());
        result.put("title", activity.getTitle());
        result.put("description", activity.getDescription());
        result.put("activityType", activity.getActivityType());
        result.put("startTime", activity.getStartTime());
        result.put("endTime", activity.getEndTime());
        result.put("location", activity.getLocation());
        result.put("quota", activity.getQuota());
        result.put("signupCount", activity.getSignupCount());
        result.put("status", activity.getStatus());
        result.put("coverUrl", activity.getCoverUrl());
        result.put("createTime", activity.getCreateTime());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> signup(String username, Long activityId) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) throw new BusinessException(404, "用户不存在");

        LibActivity activity = activityMapper.selectById(activityId);
        if (activity == null) throw new BusinessException(404, "活动不存在");

        Long existingSignup = signupMapper.selectCount(
                new LambdaQueryWrapper<LibActivitySignup>()
                        .eq(LibActivitySignup::getUserId, user.getId())
                        .eq(LibActivitySignup::getActivityId, activityId)
        );
        if (existingSignup > 0) throw new BusinessException(400, "您已报名该活动");
        if (activity.getQuota() != null && activity.getSignupCount() != null
                && activity.getSignupCount() >= activity.getQuota()) {
            throw new BusinessException(400, "活动名额已满");
        }

        LibActivitySignup signup = new LibActivitySignup();
        signup.setUserId(user.getId());
        signup.setActivityId(activityId);
        signup.setSignupTime(LocalDateTime.now());
        signup.setCheckIn(false);
        signupMapper.insert(signup);
        activity.setSignupCount(activity.getSignupCount() != null ? activity.getSignupCount() + 1 : 1);
        activityMapper.updateById(activity);
        log.info("用户 {} 报名活动 {} 成功", username, activityId);

        Map<String, Object> result = new HashMap<>();
        result.put("signupId", signup.getId());
        result.put("activityTitle", activity.getTitle());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelSignup(String username, Long activityId) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) throw new BusinessException(404, "用户不存在");

        LibActivitySignup signup = signupMapper.selectOne(
                new LambdaQueryWrapper<LibActivitySignup>()
                        .eq(LibActivitySignup::getUserId, user.getId())
                        .eq(LibActivitySignup::getActivityId, activityId)
        );
        if (signup == null) throw new BusinessException(404, "未找到报名记录");

        signupMapper.deleteById(signup.getId());
        LibActivity activity = activityMapper.selectById(activityId);
        if (activity != null && activity.getSignupCount() != null && activity.getSignupCount() > 0) {
            activity.setSignupCount(activity.getSignupCount() - 1);
            activityMapper.updateById(activity);
        }
        log.info("用户 {} 取消报名活动 {} 成功", username, activityId);
    }

    @Override
    public Map<String, Object> getAdminActivities(int page, int size, String keyword, String type) {
        LambdaQueryWrapper<LibActivity> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(LibActivity::getTitle, keyword);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(LibActivity::getActivityType, type);
        }
        wrapper.orderByDesc(LibActivity::getCreateTime);
        
        IPage<LibActivity> pageResult = activityMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("page", pageResult.getCurrent());
        result.put("size", pageResult.getSize());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveActivity(Map<String, Object> activity) {
        Long id = activity.get("id") != null ? ((Number) activity.get("id")).longValue() : null;
        String title = (String) activity.get("title");
        String type = (String) activity.get("type");
        String location = (String) activity.get("location");
        String startTimeStr = (String) activity.get("startTime");
        String endTimeStr = (String) activity.get("endTime");
        Integer quota = activity.get("quota") != null ? ((Number) activity.get("quota")).intValue() : 50;
        String description = (String) activity.get("description");

        LocalDateTime startTime = null;
        LocalDateTime endTime = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if (startTimeStr != null && !startTimeStr.isEmpty()) {
            try {
                startTime = LocalDateTime.parse(startTimeStr, formatter);
            } catch (DateTimeParseException e) {
                startTime = LocalDateTime.parse(startTimeStr);
            }
        }
        if (endTimeStr != null && !endTimeStr.isEmpty()) {
            try {
                endTime = LocalDateTime.parse(endTimeStr, formatter);
            } catch (DateTimeParseException e) {
                endTime = LocalDateTime.parse(endTimeStr);
            }
        }

        if (id != null) {
            LibActivity existing = activityMapper.selectById(id);
            if (existing != null) {
                existing.setTitle(title);
                existing.setActivityType(type);
                existing.setLocation(location);
                existing.setStartTime(startTime);
                existing.setEndTime(endTime);
                existing.setQuota(quota);
                existing.setDescription(description);
                activityMapper.updateById(existing);
            }
        } else {
            LibActivity newActivity = new LibActivity();
            newActivity.setTitle(title);
            newActivity.setActivityType(type);
            newActivity.setLocation(location);
            newActivity.setStartTime(startTime);
            newActivity.setEndTime(endTime);
            newActivity.setQuota(quota);
            newActivity.setSignupCount(0);
            newActivity.setStatus("DRAFT");
            newActivity.setDescription(description);
            newActivity.setCreateTime(LocalDateTime.now());
            activityMapper.insert(newActivity);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteActivity(Long id) {
        activityMapper.deleteById(id);
        signupMapper.delete(new LambdaQueryWrapper<LibActivitySignup>()
                .eq(LibActivitySignup::getActivityId, id));
    }
}
