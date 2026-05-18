package com.library.service;

import java.util.List;
import java.util.Map;

public interface OpacService {
    Map<String, Object> search(String keyword, String clcCategory, int page, int size);
    Map<String, Object> getDetail(Long bookId);
    List<Map<String, Object>> getHot();
    List<Map<String, Object>> getNew();
    List<Map<String, Object>> getCategories();
}
