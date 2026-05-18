package com.library.service;

import com.library.dto.request.ReviewRequest;

import java.util.List;
import java.util.Map;

public interface CommunityService {
    Map<String, Object> addReview(String username, ReviewRequest request);
    List<Map<String, Object>> getReviews(Long bookId);
    Map<String, Object> createBooklist(String username, Map<String, Object> request);
    List<Map<String, Object>> getMyBooklists(String username);
    Map<String, Object> checkin(String username);
    Map<String, Object> getCheckinStatus(String username);
    List<Map<String, Object>> getHot();
}
