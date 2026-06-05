package com.smartmember.ai.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * AI对话记录
 */
@Data
@TableName("t_ai_chat_log")
public class AiChatLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private String sessionId;
    private Long memberId;
    private Long adminId;
    private Integer chatScene;
    private String question;
    private String answer;
    private String contextDocs;
    private String contextChunks;
    private String modelName;
    private Integer promptTokens;
    private Integer completionTokens;
    private Integer durationMs;
    private Integer satisfaction;
    private Integer status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
