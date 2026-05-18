package com.library.dto.request;

import lombok.Data;

@Data
public class BorrowRequest {
    private Long userId;
    private Long instanceId;
    private Long bookId;
}
