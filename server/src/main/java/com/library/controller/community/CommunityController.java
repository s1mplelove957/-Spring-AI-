package com.library.controller.community;

import com.library.dto.request.ReviewRequest;
import com.library.dto.response.Result;
import com.library.service.CommunityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/community")
public class CommunityController {

    private final CommunityService communityService;

    @PostMapping("/reviews")
    public Result<Map<String, Object>> addReview(@Valid @RequestBody ReviewRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> review = communityService.addReview(authentication.getName(), request);
        return Result.success(review);
    }

    @GetMapping("/reviews/{bookId}")
    public Result<List<Map<String, Object>>> getReviews(@PathVariable Long bookId) {
        List<Map<String, Object>> reviews = communityService.getReviews(bookId);
        return Result.success(reviews);
    }

    @PostMapping("/booklists")
    public Result<Map<String, Object>> createBooklist(@RequestBody Map<String, Object> request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> booklist = communityService.createBooklist(authentication.getName(), request);
        return Result.success(booklist);
    }

    @GetMapping("/booklists")
    public Result<List<Map<String, Object>>> getMyBooklists() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        List<Map<String, Object>> booklists = communityService.getMyBooklists(authentication.getName());
        return Result.success(booklists);
    }

    @PostMapping("/checkin")
    public Result<Map<String, Object>> checkin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> result = communityService.checkin(authentication.getName());
        return Result.success(result);
    }

    @GetMapping("/checkin-status")
    public Result<Map<String, Object>> getCheckinStatus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> status = communityService.getCheckinStatus(authentication.getName());
        return Result.success(status);
    }

    @GetMapping("/hot")
    public Result<List<Map<String, Object>>> getHot() {
        List<Map<String, Object>> hot = communityService.getHot();
        return Result.success(hot);
    }
}
