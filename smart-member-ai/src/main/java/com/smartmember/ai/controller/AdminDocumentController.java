package com.smartmember.ai.controller;

import com.smartmember.ai.domain.entity.AiDocument;
import com.smartmember.ai.service.DocumentService;
import com.smartmember.common.core.page.PageQuery;
import com.smartmember.common.core.page.PageResult;
import com.smartmember.common.core.result.R;
import com.smartmember.common.security.annotation.RequireAdmin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

/**
 * 知识库文档管理接口(管理后台)
 */
@Tag(name = "知识库文档管理")
@RestController
@RequestMapping("/api/admin/ai/document")
@RequireAdmin
public class AdminDocumentController {

    @Resource
    private DocumentService documentService;

    @Operation(summary ="上传文档")
    @PostMapping("/upload")
    public R<AiDocument> upload(@RequestParam("file") MultipartFile file,
                                 @RequestParam(required = false) String category) {
        return R.ok(documentService.upload(file, category));
    }

    @Operation(summary ="文档列表")
    @GetMapping("/list")
    public R<PageResult<AiDocument>> list(PageQuery query) {
        return R.ok(documentService.listDocuments(query));
    }

    @Operation(summary ="删除文档")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return R.ok();
    }

    @Operation(summary ="重新解析文档")
    @PostMapping("/{id}/reparse")
    public R<Void> reparse(@PathVariable Long id) {
        documentService.parseDocument(id);
        return R.ok();
    }
}
