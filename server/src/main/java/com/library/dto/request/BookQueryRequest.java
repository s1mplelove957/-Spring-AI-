package com.library.dto.request;

import lombok.Data;

@Data
public class BookQueryRequest {
    private String keyword;
    private String clcCategory;
    private Integer page;
    private Integer size;
}
