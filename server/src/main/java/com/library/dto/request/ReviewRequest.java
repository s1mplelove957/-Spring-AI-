package com.library.dto.request;

import lombok.Data;

@Data
public class ReviewRequest {
    private Long bookId;
    private Integer rating;
    private String content;
}
