package com.library.controller.admin;

import com.library.dto.request.KnowledgeDocRequest;
import com.library.dto.response.Result;
import com.library.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('ADMIN', 'CATALOGER', 'CIRCULATION')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard/stats")
    public Result<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = adminService.getDashboardStats();
        return Result.success(stats);
    }

    @GetMapping("/dashboard/borrow-trend")
    public Result<List<Map<String, Object>>> getBorrowTrend() {
        List<Map<String, Object>> trend = adminService.getBorrowTrend();
        return Result.success(trend);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CATALOGER')")
    @PostMapping("/books")
    public Result<Map<String, Object>> addBook(@RequestBody Map<String, Object> request) {
        Map<String, Object> book = adminService.addBook(request);
        return Result.success(book);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CATALOGER')")
    @PutMapping("/books")
    public Result<Void> updateBook(@RequestBody Map<String, Object> request) {
        adminService.updateBook(request);
        return Result.success();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CATALOGER')")
    @DeleteMapping("/books/{id}")
    public Result<Void> deleteBook(@PathVariable Long id) {
        adminService.deleteBook(id);
        return Result.success();
    }

    @GetMapping("/books")
    public Result<Map<String, Object>> listBooks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Map<String, Object> result = adminService.listBooks(page, size, keyword);
        return Result.success(result);
    }

    @GetMapping("/readers")
    public Result<Map<String, Object>> listReaders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Map<String, Object> result = adminService.listReaders(page, size, keyword);
        return Result.success(result);
    }

    @PutMapping("/readers/{id}/credit")
    public Result<Void> updateReaderCredit(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        adminService.updateReaderCredit(id, request.get("creditScore"));
        return Result.success();
    }

    @GetMapping("/tickets")
    public Result<Map<String, Object>> listTickets(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        Map<String, Object> result = adminService.listTickets(page, size, status);
        return Result.success(result);
    }

    @PutMapping("/tickets/{id}")
    public Result<Void> processTicket(@PathVariable Long id, @RequestBody Map<String, String> request) {
        adminService.processTicket(id, request);
        return Result.success();
    }

    @GetMapping("/reviews")
    public Result<Map<String, Object>> listReviews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {
        Map<String, Object> result = adminService.listReviews(page, size, status);
        return Result.success(result);
    }

    @PutMapping("/reviews/{id}/approve")
    public Result<Void> approveReview(@PathVariable Long id) {
        adminService.approveReview(id);
        return Result.success();
    }

    @PutMapping("/reviews/{id}/reject")
    public Result<Void> rejectReview(@PathVariable Long id) {
        adminService.rejectReview(id);
        return Result.success();
    }

    @PostMapping("/knowledge")
    public Result<Map<String, Object>> addKnowledge(@Valid @RequestBody KnowledgeDocRequest request) {
        Map<String, Object> doc = adminService.addKnowledge(request);
        return Result.success(doc);
    }

    @GetMapping("/knowledge")
    public Result<Map<String, Object>> listKnowledge(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String docType) {
        Map<String, Object> result = adminService.listKnowledge(page, size, docType);
        return Result.success(result);
    }

    @DeleteMapping("/knowledge/{id}")
    public Result<Void> deleteKnowledge(@PathVariable Long id) {
        adminService.deleteKnowledge(id);
        return Result.success();
    }

    @GetMapping("/dicts")
    public Result<List<Map<String, Object>>> getDicts(@RequestParam(required = false) String dictType) {
        List<Map<String, Object>> dicts = adminService.getDicts(dictType);
        return Result.success(dicts);
    }

    @PostMapping("/dicts")
    public Result<Map<String, Object>> addDict(@RequestBody Map<String, Object> request) {
        Map<String, Object> dict = adminService.addDict(request);
        return Result.success(dict);
    }

    @GetMapping("/configs")
    public Result<List<Map<String, Object>>> getConfigs() {
        List<Map<String, Object>> configs = adminService.getConfigs();
        return Result.success(configs);
    }

    @PutMapping("/configs")
    public Result<Void> updateConfig(@RequestBody List<Map<String, Object>> configList) {
        adminService.updateConfigs(configList);
        return Result.success();
    }

    @GetMapping("/permissions")
    public Result<List<Map<String, Object>>> getPermissions() {
        List<Map<String, Object>> permissions = adminService.getPermissions();
        return Result.success(permissions);
    }

    @PostMapping("/permissions")
    public Result<Void> updatePermission(@RequestBody Map<String, Object> request) {
        adminService.updatePermission(request);
        return Result.success();
    }
}
