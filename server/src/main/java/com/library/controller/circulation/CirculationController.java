package com.library.controller.circulation;

import com.library.dto.request.BorrowRequest;
import com.library.dto.response.Result;
import com.library.entity.LibBorrowRecord;
import com.library.service.CirculationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/circulation")
public class CirculationController {

    private final CirculationService circulationService;

    @PreAuthorize("hasAnyRole('ADMIN', 'CIRCULATION', 'READER')")
    @PostMapping("/borrow")
    public Result<Map<String, Object>> borrow(@Valid @RequestBody BorrowRequest borrowRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> result = circulationService.borrow(authentication.getName(), borrowRequest);
        return Result.success(result);
    }

    @PostMapping("/return")
    public Result<Void> returnBook(@RequestParam Long instanceId) {
        circulationService.returnBook(instanceId);
        return Result.success();
    }

    @PostMapping("/return/{instanceId}")
    public Result<Void> returnBookByPath(@PathVariable Long instanceId) {
        circulationService.returnBook(instanceId);
        return Result.success();
    }

    @PostMapping("/renew/{recordId}")
    public Result<Void> renew(@PathVariable Long recordId) {
        circulationService.renewBook(recordId);
        return Result.success();
    }

    @PostMapping("/reserve")
    public Result<Map<String, Object>> reserve(
            @RequestParam(required = false) Long bookId,
            @RequestBody(required = false) Map<String, Object> request) {
        if (bookId == null && request != null && request.get("bookId") != null) {
            bookId = Long.valueOf(request.get("bookId").toString());
        }
        if (bookId == null) {
            throw new com.library.exception.BusinessException(400, "请提供图书ID");
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Map<String, Object> result = circulationService.reserve(authentication.getName(), bookId);
        return Result.success(result);
    }

    @GetMapping("/fines")
    public Result<List<Map<String, Object>>> getFines() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        List<Map<String, Object>> fines = circulationService.getFines(authentication.getName());
        return Result.success(fines);
    }

    @PostMapping("/fines/pay/{fineId}")
    public Result<Void> payFine(@PathVariable Long fineId) {
        circulationService.payFine(fineId);
        return Result.success();
    }

    @GetMapping("/records")
    public Result<List<Map<String, Object>>> getRecords() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        List<Map<String, Object>> records = circulationService.getRecords(authentication.getName());
        return Result.success(records);
    }

    @GetMapping("/reserve/pending")
    public Result<List<Map<String, Object>>> getPendingReservations() {
        List<Map<String, Object>> reservations = circulationService.getPendingReservations();
        return Result.success(reservations);
    }

    @PostMapping("/reserve/{id}/fulfill")
    public Result<Void> fulfillReservation(@PathVariable Long id) {
        circulationService.fulfillReservation(id);
        return Result.success();
    }

    @PostMapping("/reserve/{id}/cancel")
    public Result<Void> cancelReservation(@PathVariable Long id) {
        circulationService.cancelReservation(id);
        return Result.success();
    }
}
