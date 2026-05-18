package com.library.dto.request;

import lombok.Data;

@Data
public class KnowledgeDocRequest {
    private String docName;
    private String docType;
    private String content;
}
