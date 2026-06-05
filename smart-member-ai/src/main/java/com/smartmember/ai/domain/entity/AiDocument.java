package com.smartmember.ai.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smartmember.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * AI文档
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_ai_document")
public class AiDocument extends BaseEntity {

    private String docName;
    private String docType;
    private String fileUrl;
    private Long fileSize;
    private String category;
    private Integer chunkCount;
    private Integer parseStatus;
    private String parseError;
    private Integer status;
    private Long createBy;
}
