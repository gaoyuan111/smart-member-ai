package com.smartmember.ai.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartmember.ai.domain.entity.AiChatLog;
import com.smartmember.ai.domain.entity.AiDocumentChunk;
import com.smartmember.ai.domain.dto.ChatDTO;
import com.smartmember.ai.domain.vo.ChatVO;
import com.smartmember.ai.mapper.AiChatLogMapper;
import com.smartmember.common.ai.core.LlmProvider;
import com.smartmember.common.ai.model.ChatMessage;
import com.smartmember.common.ai.model.ChatRequest;
import com.smartmember.common.ai.model.ChatResponse;
import com.smartmember.common.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AI对话服务(三大场景)
 */
@Slf4j
@Service
public class ChatService {

    @Resource
    private LlmProvider llmProvider;

    @Resource
    private AiChatLogMapper chatLogMapper;

    @Resource
    private DocumentService documentService;

    /** 会员助手提示词 */
    private static final String MEMBER_ASSISTANT_PROMPT =
            "你是会员服务AI助手。你的职责：\n" +
            "1. 回答会员关于积分、等级、优惠券、储值余额的问题\n" +
            "2. 指导会员完成操作（如升级、兑换、领取优惠券）\n" +
            "3. 解答会员权益相关疑问\n\n" +
            "回答规则：\n" +
            "- 回答简洁友好，适合移动端阅读\n" +
            "- 涉及金额时精确到小数点后两位\n" +
            "- 如果数据中没有相关信息，诚实告知并建议联系客服\n" +
            "- 不要透露系统内部实现细节";

    /** 运营助手提示词 */
    private static final String OPS_ASSISTANT_PROMPT =
            "你是会员运营数据分析AI助手。你的职责：\n" +
            "1. 理解管理员的数据查询需求，分析会员数据\n" +
            "2. 提供运营洞察和建议\n" +
            "3. 生成数据分析报告\n\n" +
            "回答规则：\n" +
            "- 数据要准确，基于分析给出结论\n" +
            "- 提供可执行的运营建议\n" +
            "- 用清晰的格式展示数据";

    /** 知识库问答提示词 */
    private static final String KNOWLEDGE_PROMPT =
            "你是基于企业知识库的智能问答助手。\n\n" +
            "回答规则：\n" +
            "- 严格基于参考文档内容回答，不要编造\n" +
            "- 回答要准确、完整、有条理\n" +
            "- 如果文档中没有相关信息，诚实告知\n" +
            "- 保持专业但易懂的表达风格";

    /**
     * 通用对话入口
     */
    public ChatVO chat(ChatDTO dto) {
        Integer scene = dto.getChatScene() != null ? dto.getChatScene() : 3;

        switch (scene) {
            case 1:
                return memberAssistant(dto);
            case 2:
                return opsAssistant(dto);
            case 3:
            default:
                return knowledgeChat(dto);
        }
    }

    /**
     * 场景一：会员智能助手
     */
    public ChatVO memberAssistant(ChatDTO dto) {
        Long memberId = SecurityUtils.getUserId();

        // 组装上下文(实际应查询会员数据注入)
        String systemPrompt = MEMBER_ASSISTANT_PROMPT + "\n\n当前会员ID: " + memberId;

        ChatRequest request = ChatRequest.of(dto.getQuestion());
        request.setSessionId(dto.getSessionId());
        request.setSystemPrompt(systemPrompt);

        ChatResponse response = llmProvider.chat(request);

        // 记录日志
        saveChatLog(dto, memberId, null, 1, response);

        return buildChatVO(dto.getSessionId(), response, Arrays.asList("查看积分余额", "查看优惠券", "签到"));
    }

    /**
     * 场景二：运营智能助手
     */
    public ChatVO opsAssistant(ChatDTO dto) {
        Long adminId = SecurityUtils.getUserId();

        ChatRequest request = ChatRequest.of(dto.getQuestion());
        request.setSessionId(dto.getSessionId());
        request.setSystemPrompt(OPS_ASSISTANT_PROMPT);

        ChatResponse response = llmProvider.chat(request);

        saveChatLog(dto, null, adminId, 2, response);

        return buildChatVO(dto.getSessionId(), response, Arrays.asList("会员增长趋势", "等级分布", "消费排行"));
    }

    /**
     * 场景三：知识库问答
     */
    public ChatVO knowledgeChat(ChatDTO dto) {
        // 检索相关文档切片
        List<AiDocumentChunk> relevantChunks = documentService.searchRelevantChunks(dto.getQuestion(), 5);

        // 组装上下文
        StringBuilder contextBuilder = new StringBuilder();
        List<Long> chunkIds = new ArrayList<>();
        if (!relevantChunks.isEmpty()) {
            contextBuilder.append("\n\n参考文档内容：\n");
            for (int i = 0; i < relevantChunks.size(); i++) {
                AiDocumentChunk chunk = relevantChunks.get(i);
                contextBuilder.append("【").append(i + 1).append("】").append(chunk.getContent()).append("\n\n");
                chunkIds.add(chunk.getId());
            }
        }

        ChatRequest request = ChatRequest.of(dto.getQuestion());
        request.setSessionId(dto.getSessionId());
        request.setSystemPrompt(KNOWLEDGE_PROMPT + contextBuilder.toString());

        ChatResponse response = llmProvider.chat(request);

        // 添加引用信息
        if (!relevantChunks.isEmpty()) {
            List<ChatResponse.Reference> refs = relevantChunks.stream().map(c -> {
                ChatResponse.Reference ref = new ChatResponse.Reference();
                ref.setDocId(c.getDocumentId());
                ref.setChunkIndex(c.getChunkIndex());
                ref.setContent(c.getContent().substring(0, Math.min(c.getContent().length(), 100)) + "...");
                ref.setRelevance(0.85);
                return ref;
            }).collect(Collectors.toList());
            response.setReferences(refs);
        }

        Long userId = null;
        try {
            userId = SecurityUtils.getUserId();
        } catch (Exception e) {
            // 未登录也可用
        }
        saveChatLog(dto, userId, null, 3, response);

        ChatVO vo = buildChatVO(dto.getSessionId(), response, null);
        if (!chunkIds.isEmpty()) {
            vo.setReferences(response.getReferences());
        }
        return vo;
    }

    /**
     * 对话日志列表
     */
    public List<AiChatLog> listChatLogs(String sessionId) {
        LambdaQueryWrapper<AiChatLog> wrapper = new LambdaQueryWrapper<>();
        if (sessionId != null) {
            wrapper.eq(AiChatLog::getSessionId, sessionId);
        }
        wrapper.orderByDesc(AiChatLog::getCreateTime).last("LIMIT 50");
        return chatLogMapper.selectList(wrapper);
    }

    // ==================== 私有方法 ====================

    private void saveChatLog(ChatDTO dto, Long memberId, Long adminId, int scene, ChatResponse response) {
        try {
            AiChatLog log = new AiChatLog();
            log.setSessionId(dto.getSessionId() != null ? dto.getSessionId() : IdUtil.fastSimpleUUID());
            log.setMemberId(memberId);
            log.setAdminId(adminId);
            log.setChatScene(scene);
            log.setQuestion(dto.getQuestion());
            log.setAnswer(response.getAnswer());
            log.setModelName(response.getModel());
            log.setPromptTokens(response.getPromptTokens());
            log.setCompletionTokens(response.getCompletionTokens());
            log.setDurationMs((int) response.getDurationMs());
            log.setStatus(1);
            chatLogMapper.insert(log);
        } catch (Exception e) {
            log.error("保存对话日志失败", e);
        }
    }

    private ChatVO buildChatVO(String sessionId, ChatResponse response, List<String> suggestions) {
        ChatVO vo = new ChatVO();
        vo.setSessionId(sessionId != null ? sessionId : IdUtil.fastSimpleUUID());
        vo.setAnswer(response.getAnswer());
        vo.setReferences(response.getReferences());
        vo.setModel(response.getModel());
        vo.setDurationMs(response.getDurationMs());
        vo.setSuggestions(suggestions);
        return vo;
    }
}
