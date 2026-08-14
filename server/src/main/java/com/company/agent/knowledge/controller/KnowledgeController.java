package com.company.agent.knowledge.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.common.api.PageQuery;
import com.company.agent.common.api.PageResult;
import com.company.agent.common.util.OperationLogHelper;
import com.company.agent.knowledge.entity.KnowledgeFile;
import com.company.agent.knowledge.service.KnowledgeService;
import com.company.agent.knowledge.vo.KnowledgeBaseRequest;
import com.company.agent.knowledge.vo.KnowledgeBaseVO;
import com.company.agent.knowledge.vo.KnowledgeRetrievalItem;
import com.company.agent.knowledge.vo.KnowledgeRetrievalRequest;
import com.company.agent.knowledge.vo.KnowledgeTextInputRequest;
import com.company.agent.knowledge.vo.KnowledgeUrlInputRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

/**
 * 知识库控制器
 */
@Slf4j
@RestController
public class KnowledgeController {

    @Resource
    private KnowledgeService knowledgeService;

    @Resource
    private OperationLogHelper operationLogHelper;

    /**
     * 分页查询知识库列表
     */
    @GetMapping("/api/knowledge-list")
    public ApiResult<PageResult<KnowledgeBaseVO>> list(PageQuery query) {
        return ApiResult.success(knowledgeService.pageKnowledgeBases(query));
    }

    /**
     * 查询知识库详情
     */
    @GetMapping("/api/knowledge/{id}")
    public ApiResult<KnowledgeBaseVO> detail(@PathVariable("id") String id) {
        return ApiResult.success(knowledgeService.getKnowledgeBaseDetail(id));
    }

    /**
     * 新建知识库
     */
    @PostMapping("/api/knowledge")
    public ApiResult<String> create(@RequestBody KnowledgeBaseRequest request) {
        String id = knowledgeService.createKnowledgeBase(request);
        operationLogHelper.log("知识库", "新建", request.getName());
        return ApiResult.success(id);
    }

    /**
     * 编辑知识库
     */
    @PutMapping("/api/knowledge")
    public ApiResult<Void> update(@RequestBody KnowledgeBaseRequest request) {
        knowledgeService.updateKnowledgeBase(request);
        operationLogHelper.log("知识库", "编辑", request.getName());
        return ApiResult.success();
    }

    /**
     * 删除知识库
     */
    @DeleteMapping("/api/knowledge/{id}")
    public ApiResult<Void> delete(@PathVariable("id") String id) {
        knowledgeService.deleteKnowledgeBase(id);
        operationLogHelper.log("知识库", "删除", id);
        return ApiResult.success();
    }

    /**
     * 知识库文件列表
     */
    @GetMapping("/api/knowledge/file-list")
    public ApiResult<List<KnowledgeFile>> fileList(@RequestParam("kbId") String kbId) {
        return ApiResult.success(knowledgeService.listFiles(kbId));
    }

    /**
     * 删除知识库文件
     */
    @DeleteMapping("/api/knowledge/file/{id}")
    public ApiResult<Void> deleteFile(@PathVariable("id") String id) {
        knowledgeService.deleteFile(id);
        operationLogHelper.log("知识库", "删除文件", id);
        return ApiResult.success();
    }

    /**
     * 批量删除知识库文件
     */
    @PostMapping("/api/knowledge/file/batch-delete")
    public ApiResult<Void> batchDeleteFile(@RequestBody List<String> ids) {
        knowledgeService.batchDeleteFiles(ids);
        operationLogHelper.log("知识库", "批量删除文件", ids.size() + " 个");
        return ApiResult.success();
    }

    /**
     * 编辑知识库文件名称
     */
    @PutMapping("/api/knowledge/file")
    public ApiResult<Void> updateFile(@RequestParam("id") String id,
                                      @RequestParam("name") String name) {
        knowledgeService.updateFile(id, name);
        operationLogHelper.log("知识库", "编辑文件", name);
        return ApiResult.success();
    }

    /**
     * 覆盖上传文件（重新解析）
     */
    @PostMapping("/api/knowledge/file/replace")
    public ApiResult<Void> replaceFile(@RequestParam("fileId") String fileId,
                                       @RequestPart("file") MultipartFile file) {
        knowledgeService.replaceFile(fileId, file);
        operationLogHelper.log("知识库", "覆盖上传", file.getOriginalFilename());
        return ApiResult.success();
    }

    /**
     * 上传文件
     */
    @PostMapping("/api/knowledge/file/upload")
    public ApiResult<String> uploadFile(@RequestParam("kbId") String kbId,
                                        @RequestPart("file") MultipartFile file) {
        Long fileId = knowledgeService.uploadFile(kbId, file);
        operationLogHelper.log("知识库", "上传文件", file.getOriginalFilename());
        return ApiResult.success(String.valueOf(fileId));
    }

    /**
     * 手动录入文本
     */
    @PostMapping("/api/knowledge/file/text")
    public ApiResult<String> createTextFile(@RequestBody KnowledgeTextInputRequest request) {
        Long fileId = knowledgeService.createTextFile(request.getKbId(), request.getName(), request.getContent());
        operationLogHelper.log("知识库", "录入文本", request.getName());
        return ApiResult.success(String.valueOf(fileId));
    }

    /**
     * 录入网页链接
     */
    @PostMapping("/api/knowledge/file/url")
    public ApiResult<String> createUrlFile(@RequestBody KnowledgeUrlInputRequest request) {
        Long fileId = knowledgeService.createUrlFile(request.getKbId(), request.getName(), request.getUrl());
        operationLogHelper.log("知识库", "录入网页", request.getName());
        return ApiResult.success(String.valueOf(fileId));
    }

    /**
     * 检索测试
     */
    @PostMapping("/api/knowledge/retrieval-test")
    public ApiResult<List<KnowledgeRetrievalItem>> retrievalTest(@RequestBody KnowledgeRetrievalRequest request) {
        return ApiResult.success(knowledgeService.retrievalTest(request));
    }
}
