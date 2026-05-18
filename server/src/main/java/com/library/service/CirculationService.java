package com.library.service;

import com.library.dto.request.BorrowRequest;
import com.library.entity.LibBorrowRecord;
import com.library.entity.LibFine;

import java.util.List;
import java.util.Map;

public interface CirculationService {
    Map<String, Object> borrow(String username, BorrowRequest request);
    LibBorrowRecord returnBook(Long instanceId);
    LibBorrowRecord renewBook(Long borrowRecordId);
    Map<String, Object> reserve(String username, Long bookId);
    List<Map<String, Object>> getFines(String username);
    void payFine(Long fineId);
    List<Map<String, Object>> getRecords(String username);
    List<Map<String, Object>> getPendingReservations();
    void fulfillReservation(Long reservationId);
    void cancelReservation(Long reservationId);
}
