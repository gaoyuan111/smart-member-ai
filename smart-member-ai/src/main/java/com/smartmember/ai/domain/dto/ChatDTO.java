package com.smartmember.ai.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * AI对话请求
 */
@Data
public class ChatDTO {

    private String sessionId;

    @NotBlank(message = "问题不能为空")
    private String question;

    /** 对话场景 1-会员助手 2-运营助手 3-知识库问答 */
    private Integer chatScene;
}
