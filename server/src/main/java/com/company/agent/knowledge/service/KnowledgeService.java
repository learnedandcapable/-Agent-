package com.company.agent.knowledge.service;

import com.company.agent.common.api.PageQuery;
import com.company.agent.common.api.PageResult;
import com.company.agent.knowledge.entity.KnowledgeFile;
import com.company.agent.knowledge.vo.KnowledgeBaseRequest;
import com.company.agent.knowledge.vo.KnowledgeBaseVO;
import com.company.agent.knowledge.vo.KnowledgeRetrievalItem;
import com.company.agent.knowledge.vo.KnowledgeRetrievalRequest;

import java.util.List;

/**
 * 知识库服务接口
 */
public interface KnowledgeService {

    /**
     * 分页查询知识库列表
     */
    PageResult<KnowledgeBaseVO> pageKnowledgeBases(PageQuery query);

    /**
     * 查询知识库详情
     */
    KnowledgeBaseVO getKnowledgeBaseDetail(String id);

    /**
     * 新建知识库
     */
    String createKnowledgeBase(KnowledgeBaseRequest request);

    /**
     * 编辑知识库
     */
    void updateKnowledgeBase(KnowledgeBaseRequest request);

    /**
     * 删除知识库
     */
    void deleteKnowledgeBase(String id);

    /**
     * 查询知识库文件列表
     */
    List<KnowledgeFile> listFiles(String kbId);

    /**
     * 删除文件
     */
    void deleteFile(String id);

    /**
     * 批量删除文件
     */
    void batchDeleteFiles(List<String> ids);

    /**
     * 编辑文件名称
     */
    void updateFile(String id, String name);

    /**
     * 覆盖上传文件：删除原文件切片并重新解析
     */
    void replaceFile(String fileId, org.springframework.web.multipart.MultipartFile file);

    /**
     * 手动录入文本：创建文件记录并按切片大小切分内容写入切片表
     */
    Long createTextFile(String kbId, String name, String content);

    /**
     * 录入网页链接：抓取网页文本，创建文件记录并切分写入切片表
     */
    Long createUrlFile(String kbId, String name, String url);

    /**
     * 上传文件：保存文件、提取文本、创建记录并切分写入切片表
     */
    Long uploadFile(String kbId, org.springframework.web.multipart.MultipartFile file);

    /**
     * 检索测试（返回模拟结果）
     */
    List<KnowledgeRetrievalItem> retrievalTest(KnowledgeRetrievalRequest request);
}
