package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.dto.request.ReviewRequest;
import com.library.entity.*;
import com.library.exception.BusinessException;
import com.library.mapper.*;
import com.library.service.CommunityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {

    private final LibReviewMapper reviewMapper;
    private final LibBooklistMapper booklistMapper;
    private final LibCheckinMapper checkinMapper;
    private final SysUserMapper userMapper;
    private final LibBookMapper bookMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> addReview(String username, ReviewRequest request) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) throw new BusinessException(404, "用户不存在");

        Long existingReview = reviewMapper.selectCount(
                new LambdaQueryWrapper<LibReview>()
                        .eq(LibReview::getUserId, user.getId())
                        .eq(LibReview::getBookId, request.getBookId())
        );
        if (existingReview > 0) throw new BusinessException(400, "您已评价过该图书");
        if (request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new BusinessException(400, "评分必须在1-5之间");
        }
        LibReview review = new LibReview();
        review.setUserId(user.getId());
        review.setBookId(request.getBookId());
        review.setRating(request.getRating());
        review.setContent(request.getContent());
        review.setStatus("PENDING");
        review.setCreateTime(LocalDateTime.now());
        reviewMapper.insert(review);
        log.info("用户 {} 发布书评，待审核", username);

        Map<String, Object> result = new HashMap<>();
        result.put("id", review.getId());
        result.put("rating", review.getRating());
        result.put("status", review.getStatus());
        return result;
    }

    @Override
    public List<Map<String, Object>> getReviews(Long bookId) {
        List<LibReview> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<LibReview>()
                        .eq(LibReview::getBookId, bookId)
                        .eq(LibReview::getStatus, "APPROVED")
                        .orderByDesc(LibReview::getCreateTime)
        );
        return reviews.stream().map(r -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("rating", r.getRating());
            m.put("content", r.getContent());
            m.put("createTime", r.getCreateTime());
            if (r.getUserId() != null) {
                SysUser u = userMapper.selectById(r.getUserId());
                if (u != null) {
                    m.put("username", u.getUsername());
                    m.put("avatar", u.getAvatar());
                }
            }
            return m;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createBooklist(String username, Map<String, Object> request) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) throw new BusinessException(404, "用户不存在");

        LibBooklist booklist = new LibBooklist();
        booklist.setUserId(user.getId());
        booklist.setTitle((String) (request.get("title") != null ? request.get("title") : request.get("name")));
        booklist.setDescription((String) request.get("description"));
        Object bookIds = request.get("bookIds");
        if (bookIds instanceof Collection<?>) {
            booklist.setBookIds(((Collection<?>) bookIds).stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(",")));
        } else if (bookIds != null) {
            booklist.setBookIds(String.valueOf(bookIds));
        }
        booklist.setIsPublic(true);
        booklist.setCreateTime(LocalDateTime.now());
        booklistMapper.insert(booklist);
        log.info("用户 {} 创建书单 {}", username, booklist.getTitle());

        Map<String, Object> result = new HashMap<>();
        result.put("id", booklist.getId());
        result.put("title", booklist.getTitle());
        result.put("name", booklist.getTitle());
        return result;
    }

    @Override
    public List<Map<String, Object>> getMyBooklists(String username) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) throw new BusinessException(404, "用户不存在");
        List<LibBooklist> lists = booklistMapper.selectList(
                new LambdaQueryWrapper<LibBooklist>()
                        .eq(LibBooklist::getUserId, user.getId())
                        .orderByDesc(LibBooklist::getCreateTime)
        );
        return lists.stream().map(l -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", l.getId());
            m.put("title", l.getTitle());
            m.put("name", l.getTitle());
            m.put("description", l.getDescription());
            m.put("createTime", l.getCreateTime());
            return m;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> checkin(String username) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) throw new BusinessException(404, "用户不存在");

        boolean alreadyCheckedIn = checkinMapper.selectCount(
                new LambdaQueryWrapper<LibCheckin>()
                        .eq(LibCheckin::getUserId, user.getId())
                        .eq(LibCheckin::getCheckinDate, LocalDate.now())
        ) > 0;
        if (alreadyCheckedIn) throw new BusinessException(400, "今日已签到");

        LibCheckin checkin = new LibCheckin();
        checkin.setUserId(user.getId());
        checkin.setCheckinDate(LocalDate.now());
        checkin.setCreateTime(LocalDateTime.now());
        checkinMapper.insert(checkin);
        log.info("用户 {} 签到成功", username);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("date", LocalDate.now().toString());
        return result;
    }

    @Override
    public Map<String, Object> getCheckinStatus(String username) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (user == null) throw new BusinessException(404, "用户不存在");

        boolean checkedInToday = checkinMapper.selectCount(
                new LambdaQueryWrapper<LibCheckin>()
                        .eq(LibCheckin::getUserId, user.getId())
                        .eq(LibCheckin::getCheckinDate, LocalDate.now())
        ) > 0;
        long totalCheckins = checkinMapper.selectCount(
                new LambdaQueryWrapper<LibCheckin>().eq(LibCheckin::getUserId, user.getId())
        );

        Map<String, Object> result = new HashMap<>();
        result.put("checkedInToday", checkedInToday);
        result.put("totalCheckins", totalCheckins);
        return result;
    }

    @Override
    public List<Map<String, Object>> getHot() {
        List<LibReview> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<LibReview>()
                        .eq(LibReview::getStatus, "APPROVED")
                        .orderByDesc(LibReview::getRating)
                        .orderByDesc(LibReview::getCreateTime)
                        .last("LIMIT 10")
        );
        return reviews.stream().map(r -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("rating", r.getRating());
            m.put("content", r.getContent());
            m.put("createTime", r.getCreateTime());
            if (r.getUserId() != null) {
                SysUser u = userMapper.selectById(r.getUserId());
                if (u != null) m.put("username", u.getUsername());
            }
            if (r.getBookId() != null) {
                LibBook b = bookMapper.selectById(r.getBookId());
                if (b != null) {
                    m.put("bookId", b.getId());
                    m.put("bookTitle", b.getTitle());
                }
            }
            return m;
        }).collect(Collectors.toList());
    }
}
