package com.library.entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("lib_knowledge_doc")
public class LibKnowledgeDoc {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String docName;
    private String docType;
    private String content;
    private Integer chunkCount;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
