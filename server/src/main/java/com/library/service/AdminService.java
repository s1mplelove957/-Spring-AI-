package com.library.service;

import com.library.dto.request.KnowledgeDocRequest;

import java.util.List;
import java.util.Map;

public interface AdminService {
    Map<String, Object> getDashboardStats();
    List<Map<String, Object>> getBorrowTrend();
    Map<String, Object> addBook(Map<String, Object> request);
    void updateBook(Map<String, Object> request);
    void deleteBook(Long id);
    Map<String, Object> listBooks(int page, int size, String keyword);
    Map<String, Object> listReaders(int page, int size, String keyword);
    void updateReaderCredit(Long id, Integer creditScore);
    Map<String, Object> listTickets(int page, int size, String status);
    void processTicket(Long id, Map<String, String> request);
    Map<String, Object> listReviews(int page, int size, String status);
    void approveReview(Long id);
    void rejectReview(Long id);
    Map<String, Object> addKnowledge(KnowledgeDocRequest request);
    Map<String, Object> listKnowledge(int page, int size, String docType);
    void deleteKnowledge(Long id);
    List<Map<String, Object>> getDicts(String dictType);
    Map<String, Object> addDict(Map<String, Object> request);
    List<Map<String, Object>> getConfigs();
    void updateConfigs(List<Map<String, Object>> configList);
    List<Map<String, Object>> getPermissions();
    void updatePermission(Map<String, Object> request);
}
