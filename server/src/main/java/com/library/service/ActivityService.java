package com.library.service;

import java.util.Map;

public interface ActivityService {
    Map<String, Object> getActivities(int page, int size);
    Map<String, Object> getActivity(Long id);
    Map<String, Object> signup(String username, Long activityId);
    void cancelSignup(String username, Long activityId);
    Map<String, Object> getAdminActivities(int page, int size, String keyword, String type);
    void saveActivity(Map<String, Object> activity);
    void deleteActivity(Long id);
}
