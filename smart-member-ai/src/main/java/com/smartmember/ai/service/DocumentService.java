package com.smartmember.ai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartmember.ai.domain.entity.AiDocument;
import com.smartmember.ai.domain.entity.AiDocumentChunk;
import com.smartmember.ai.mapper.AiDocumentChunkMapper;
import com.smartmember.ai.mapper.AiDocumentMapper;
import com.smartmember.common.ai.core.LlmProvider;
import com.smartmember.common.core.exception.BusinessException;
import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.ResultCode;
import com.smartmember.common.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * 知识库文档服务
 */
@Slf4j
@Service
public class DocumentService {

    @Resource
    private AiDocumentMapper documentMapper;

    @Resource
    private AiDocumentChunkMapper chunkMapper;

    @Resource
    private LlmProvider llmProvider;

    private static final String UPLOAD_DIR = "./upload/ai/";
    private static final int CHUNK_SIZE = 400;
    private static final int CHUNK_OVERLAP = 50;

    /**
     * 上传文档
     */
    @Transactional(rollbackFor = Exception.class)
    public AiDocument upload(MultipartFile file, String category) {
        String fileName = file.getOriginalFilename();
        String docType = getFileExtension(fileName);

        // 验证文件类型
        if (!isValidType(docType)) {
            throw new BusinessException(ResultCode.AI_DOCUMENT_PARSE_ERROR.getCode(), "不支持的文件类型: " + docType);
        }

        // 保存文件
        String filePath = UPLOAD_DIR + System.currentTimeMillis() + "." + docType;
        try {
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent());
            file.transferTo(path.toFile());
        } catch (IOException e) {
            throw new BusinessException(ResultCode.AI_DOCUMENT_PARSE_ERROR.getCode(), "文件保存失败");
        }

        // 创建文档记录
        AiDocument doc = new AiDocument();
        doc.setDocName(fileName);
        doc.setDocType(docType);
        doc.setFileUrl(filePath);
        doc.setFileSize(file.getSize());
        doc.setCategory(category != null ? category : "");
        doc.setParseStatus(0);
        doc.setStatus(1);
        doc.setCreateBy(SecurityUtils.getUserId());
        documentMapper.insert(doc);

        // 异步解析(实际项目中应使用MQ异步处理)
        try {
            parseDocument(doc.getId());
        } catch (Exception e) {
            log.error("文档解析失败: docId={}", doc.getId(), e);
            doc.setParseStatus(3);
            doc.setParseError(e.getMessage());
            documentMapper.updateById(doc);
        }

        return doc;
    }

    /**
     * 解析文档
     */
    @Transactional(rollbackFor = Exception.class)
    public void parseDocument(Long docId) {
        AiDocument doc = documentMapper.selectById(docId);
        if (doc == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }

        doc.setParseStatus(1); // 解析中
        documentMapper.updateById(doc);

        try {
            // 使用Tika解析文档
            Tika tika = new Tika();
            String text = tika.parseToString(new File(doc.getFileUrl()));

            // 文本清洗
            text = cleanText(text);

            // 智能切片
            List<String> chunks = chunkText(text);
            log.info("文档切片完成: docId={}, chunks={}", docId, chunks.size());

            // 保存切片
            int index = 0;
            for (String chunkContent : chunks) {
                if (chunkContent.trim().isEmpty()) continue;

                AiDocumentChunk chunk = new AiDocumentChunk();
                chunk.setDocumentId(docId);
                chunk.setChunkIndex(index++);
                chunk.setContent(chunkContent);
                chunk.setContentHash(md5(chunkContent));
                chunk.setTokenCount(estimateTokens(chunkContent));

                // 生成向量ID(简化处理)
                chunk.setVectorId(docId + "_" + chunk.getChunkIndex());

                chunkMapper.insert(chunk);
            }

            doc.setParseStatus(2); // 已解析
            doc.setChunkCount(index);
            documentMapper.updateById(doc);

        } catch (Exception e) {
            log.error("文档解析异常: docId={}", docId, e);
            doc.setParseStatus(3);
            doc.setParseError(e.getMessage());
            documentMapper.updateById(doc);
            throw new BusinessException(ResultCode.AI_DOCUMENT_PARSE_ERROR);
        }
    }

    /**
     * 文档列表
     */
    public PageResult<AiDocument> listDocuments(PageQuery query) {
        Page<AiDocument> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<AiDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiDocument::getDeleted, 0).orderByDesc(AiDocument::getCreateTime);
        documentMapper.selectPage(page, wrapper);
        return PageResult.of(page.getTotal(), page.getRecords());
    }

    /**
     * 删除文档
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteDocument(Long id) {
        AiDocument doc = documentMapper.selectById(id);
        if (doc == null) return;

        // 删除切片
        LambdaQueryWrapper<AiDocumentChunk> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiDocumentChunk::getDocumentId, id);
        chunkMapper.delete(wrapper);

        // 删除文档
        documentMapper.deleteById(id);

        // 删除文件
        try {
            Files.deleteIfExists(Paths.get(doc.getFileUrl()));
        } catch (IOException e) {
            log.warn("删除文件失败: {}", doc.getFileUrl());
        }
    }

    /**
     * 获取相关切片(向量检索)
     */
    public List<AiDocumentChunk> searchRelevantChunks(String question, int topK) {
        // 简化实现：基于关键词匹配
        // 生产环境应使用向量数据库进行语义检索
        LambdaQueryWrapper<AiDocumentChunk> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(AiDocumentChunk::getContent, question.substring(0, Math.min(question.length(), 10)))
                .last("LIMIT " + topK);
        return chunkMapper.selectList(wrapper);
    }

    // ==================== 私有方法 ====================

    private String cleanText(String text) {
        if (text == null) return "";
        // 去除多余空白
        text = text.replaceAll("[\\r\\n]+", "\n");
        text = text.replaceAll("[ \\t]+", " ");
        text = text.replaceAll("^\\s+|\\s+$", "");
        return text;
    }

    private List<String> chunkText(String text) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isEmpty()) return chunks;

        // 按段落切分
        String[] paragraphs = text.split("\n");
        StringBuilder currentChunk = new StringBuilder();

        for (String para : paragraphs) {
            para = para.trim();
            if (para.isEmpty()) continue;

            if (currentChunk.length() + para.length() > CHUNK_SIZE) {
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString().trim());
                    // 保留重叠部分
                    String last = currentChunk.toString();
                    currentChunk = new StringBuilder(
                            last.substring(Math.max(0, last.length() - CHUNK_OVERLAP)));
                }
            }
            currentChunk.append(para).append("\n");
        }

        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString().trim());
        }

        return chunks;
    }

    private String getFileExtension(String fileName) {
        if (fileName == null) return "";
        int lastDot = fileName.lastIndexOf('.');
        return lastDot >= 0 ? fileName.substring(lastDot + 1).toLowerCase() : "";
    }

    private boolean isValidType(String ext) {
        return "pdf".equals(ext) || "docx".equals(ext) || "doc".equals(ext)
                || "txt".equals(ext) || "md".equals(ext);
    }

    private String md5(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private int estimateTokens(String text) {
        // 粗略估计：中文1字≈1.5token，英文1词≈1token
        return (int) (text.length() * 1.2);
    }
}
