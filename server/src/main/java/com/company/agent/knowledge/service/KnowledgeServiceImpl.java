package com.company.agent.knowledge.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.agent.common.api.PageQuery;
import com.company.agent.common.api.PageResult;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.common.util.DataScopeHelper;
import com.company.agent.knowledge.entity.KnowledgeBase;
import com.company.agent.knowledge.entity.KnowledgeFile;
import com.company.agent.knowledge.entity.KnowledgeSlice;
import com.company.agent.knowledge.mapper.KnowledgeBaseMapper;
import com.company.agent.knowledge.mapper.KnowledgeFileMapper;
import com.company.agent.knowledge.mapper.KnowledgeSliceMapper;
import com.company.agent.knowledge.vo.KnowledgeBaseRequest;
import com.company.agent.knowledge.vo.KnowledgeBaseVO;
import com.company.agent.knowledge.vo.KnowledgeRetrievalItem;
import com.company.agent.knowledge.vo.KnowledgeRetrievalRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 知识库服务实现
 */
@Slf4j
@Service
public class KnowledgeServiceImpl implements KnowledgeService {

    @Resource
    private KnowledgeBaseMapper knowledgeBaseMapper;

    @Resource
    private KnowledgeFileMapper knowledgeFileMapper;

    @Resource
    private KnowledgeSliceMapper knowledgeSliceMapper;

    @Resource
    private DataScopeHelper dataScopeHelper;

    @Override
    public PageResult<KnowledgeBaseVO> pageKnowledgeBases(PageQuery query) {
        log.info("分页查询知识库列表 | query={}", query);
        Page<KnowledgeBase> page = new Page<>(query.getPage(), query.getPageSize());
        LambdaQueryWrapper<KnowledgeBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getKeyword()), KnowledgeBase::getName, query.getKeyword());
        // 数据权限：非 all 范围仅查看本团队知识库
        Long teamFilter = dataScopeHelper.resolveTeamFilter();
        if (teamFilter != null) {
            wrapper.eq(KnowledgeBase::getTeamId, teamFilter);
        }
        wrapper.orderByDesc(KnowledgeBase::getCreateTime);

        Page<KnowledgeBase> resultPage = knowledgeBaseMapper.selectPage(page, wrapper);
        List<KnowledgeBaseVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        log.info("分页查询知识库列表完成 | total={}", resultPage.getTotal());
        return new PageResult<>(voList, resultPage.getTotal(), query.getPage(), query.getPageSize());
    }

    @Override
    public KnowledgeBaseVO getKnowledgeBaseDetail(String id) {
        log.info("查询知识库详情 | id={}", id);
        KnowledgeBase kb = getKnowledgeBaseById(id);
        KnowledgeBaseVO vo = convertToVO(kb);
        log.info("查询知识库详情完成 | id={}", id);
        return vo;
    }

    @Override
    public String createKnowledgeBase(KnowledgeBaseRequest request) {
        log.info("新建知识库 | request={}", request);
        if (StrUtil.isBlank(request.getName())) {
            throw new ServiceException(400, "知识库名称不能为空");
        }
        KnowledgeBase kb = new KnowledgeBase();
        kb.setName(request.getName());
        kb.setDescription(request.getDescription());
        kb.setFileCount(0);
        kb.setSliceCount(0);
        kb.setStatus("idle");
        kb.setChunkSize(request.getChunkSize() == null ? 500 : request.getChunkSize());
        kb.setOverlap(request.getOverlap() == null ? 50 : request.getOverlap());
        kb.setTopK(request.getTopK() == null ? 5 : request.getTopK());
        kb.setSimilarityThreshold(request.getSimilarityThreshold() == null
                ? new BigDecimal("0.60") : request.getSimilarityThreshold());
        kb.setEmbeddingModelId(parseLong(request.getEmbeddingModelId()));
        kb.setTeamId(parseLong(request.getTeamId()));
        kb.setCreatorId(StpUtil.getLoginIdAsLong());
        knowledgeBaseMapper.insert(kb);
        log.info("新建知识库完成 | id={}", kb.getId());
        return String.valueOf(kb.getId());
    }

    @Override
    public void updateKnowledgeBase(KnowledgeBaseRequest request) {
        log.info("编辑知识库 | request={}", request);
        if (StrUtil.isBlank(request.getId())) {
            throw new ServiceException(400, "知识库 ID 不能为空");
        }
        KnowledgeBase kb = getKnowledgeBaseById(request.getId());
        kb.setName(StrUtil.isBlank(request.getName()) ? kb.getName() : request.getName());
        kb.setDescription(request.getDescription());
        if (request.getChunkSize() != null) {
            kb.setChunkSize(request.getChunkSize());
        }
        if (request.getOverlap() != null) {
            kb.setOverlap(request.getOverlap());
        }
        if (request.getTopK() != null) {
            kb.setTopK(request.getTopK());
        }
        if (request.getSimilarityThreshold() != null) {
            kb.setSimilarityThreshold(request.getSimilarityThreshold());
        }
        if (StrUtil.isNotBlank(request.getEmbeddingModelId())) {
            kb.setEmbeddingModelId(parseLong(request.getEmbeddingModelId()));
        }
        if (StrUtil.isNotBlank(request.getTeamId())) {
            kb.setTeamId(parseLong(request.getTeamId()));
        }
        knowledgeBaseMapper.updateById(kb);
        log.info("编辑知识库完成 | id={}", request.getId());
    }

    @Override
    public void deleteKnowledgeBase(String id) {
        log.info("删除知识库 | id={}", id);
        KnowledgeBase kb = getKnowledgeBaseById(id);
        knowledgeBaseMapper.deleteById(kb.getId());
        log.info("删除知识库完成 | id={}", id);
    }

    @Override
    public List<KnowledgeFile> listFiles(String kbId) {
        log.info("查询知识库文件列表 | kbId={}", kbId);
        if (StrUtil.isBlank(kbId)) {
            return Collections.emptyList();
        }
        Long longKbId = parseLong(kbId);
        LambdaQueryWrapper<KnowledgeFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeFile::getKbId, longKbId);
        wrapper.orderByDesc(KnowledgeFile::getCreateTime);
        List<KnowledgeFile> files = knowledgeFileMapper.selectList(wrapper);
        log.info("查询知识库文件列表完成 | kbId={} | size={}", kbId, files.size());
        return files;
    }

    @Override
    public void deleteFile(String id) {
        log.info("删除知识库文件 | id={}", id);
        Long longId = parseLong(id);
        KnowledgeFile file = knowledgeFileMapper.selectById(longId);
        if (file == null) {
            throw new ServiceException(404, "文件不存在");
        }
        knowledgeFileMapper.deleteById(longId);
        // 同步删除该文件的切片，并更新知识库统计
        removeSlicesByFileId(file);
        log.info("删除知识库文件完成 | id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteFiles(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new ServiceException(400, "请选择要删除的文件");
        }
        log.info("批量删除知识库文件 | ids={}", ids);
        List<Long> longIds = new java.util.ArrayList<>();
        for (String id : ids) {
            Long longId = parseLong(id);
            if (longId != null) {
                longIds.add(longId);
            }
        }
        List<KnowledgeFile> files = knowledgeFileMapper.selectBatchIds(longIds);
        knowledgeFileMapper.deleteBatchIds(longIds);
        for (KnowledgeFile file : files) {
            removeSlicesByFileId(file);
        }
        log.info("批量删除知识库文件完成 | count={}", longIds.size());
    }

    @Override
    public void updateFile(String id, String name) {
        log.info("编辑知识库文件 | id={} | name={}", id, name);
        if (StrUtil.isBlank(name)) {
            throw new ServiceException(400, "文件名称不能为空");
        }
        Long longId = parseLong(id);
        KnowledgeFile file = knowledgeFileMapper.selectById(longId);
        if (file == null) {
            throw new ServiceException(404, "文件不存在");
        }
        KnowledgeFile update = new KnowledgeFile();
        update.setId(longId);
        update.setName(name.trim());
        knowledgeFileMapper.updateById(update);
        log.info("编辑知识库文件完成 | id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replaceFile(String fileId, org.springframework.web.multipart.MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException(400, "上传文件不能为空");
        }
        if (StrUtil.isBlank(fileId)) {
            throw new ServiceException(400, "文件 ID 不能为空");
        }
        Long longFileId = parseLong(fileId);
        KnowledgeFile old = knowledgeFileMapper.selectById(longFileId);
        if (old == null) {
            throw new ServiceException(404, "文件不存在");
        }
        String originalName = file.getOriginalFilename();
        if (StrUtil.isBlank(originalName)) {
            throw new ServiceException(400, "文件名不能为空");
        }
        String ext = getFileExt(originalName).toLowerCase();
        if (!isSupportedFileType(ext)) {
            throw new ServiceException(400, "不支持的文件类型：" + ext);
        }

        // 删除旧切片
        LambdaQueryWrapper<KnowledgeSlice> sliceWrapper = new LambdaQueryWrapper<>();
        sliceWrapper.eq(KnowledgeSlice::getFileId, longFileId);
        List<KnowledgeSlice> oldSlices = knowledgeSliceMapper.selectList(sliceWrapper);
        knowledgeSliceMapper.delete(sliceWrapper);

        // 重新解析新文件内容
        String content = extractTextFromMultipartFile(file, ext);
        if (StrUtil.isBlank(content)) {
            throw new ServiceException(500, "文件内容为空或解析失败");
        }

        // 更新文件记录
        KnowledgeBase kb = getKnowledgeBaseById(String.valueOf(old.getKbId()));
        int chunkSize = kb.getChunkSize() == null ? 500 : kb.getChunkSize();
        int overlap = kb.getOverlap() == null ? 50 : kb.getOverlap();
        List<String> chunks = splitText(content, chunkSize, overlap);
        for (String chunk : chunks) {
            KnowledgeSlice slice = new KnowledgeSlice();
            slice.setKbId(old.getKbId());
            slice.setFileId(longFileId);
            slice.setContent(chunk);
            slice.setTokens(chunk.length());
            slice.setVectorStatus("done");
            knowledgeSliceMapper.insert(slice);
        }
        KnowledgeFile update = new KnowledgeFile();
        update.setId(longFileId);
        update.setName(originalName);
        update.setType(ext);
        update.setSize(file.getSize());
        update.setContent(content);
        update.setSliceCount(chunks.size());
        update.setStatus("ready");
        update.setErrorMsg(null);
        knowledgeFileMapper.updateById(update);

        // 更新知识库切片统计
        kb.setSliceCount(kb.getSliceCount() - oldSlices.size() + chunks.size());
        knowledgeBaseMapper.updateById(kb);
        log.info("覆盖上传文件完成 | fileId={} | sliceCount={}", longFileId, chunks.size());
    }

    /**
     * 删除文件对应的切片并同步知识库统计
     */
    private void removeSlicesByFileId(KnowledgeFile file) {
        LambdaQueryWrapper<KnowledgeSlice> sliceWrapper = new LambdaQueryWrapper<>();
        sliceWrapper.eq(KnowledgeSlice::getFileId, file.getId());
        List<KnowledgeSlice> slices = knowledgeSliceMapper.selectList(sliceWrapper);
        knowledgeSliceMapper.delete(sliceWrapper);
        KnowledgeBase kb = knowledgeBaseMapper.selectById(file.getKbId());
        if (kb != null && !CollectionUtils.isEmpty(slices)) {
            kb.setFileCount(Math.max(0, (kb.getFileCount() == null ? 0 : kb.getFileCount()) - 1));
            kb.setSliceCount(Math.max(0, (kb.getSliceCount() == null ? 0 : kb.getSliceCount()) - slices.size()));
            knowledgeBaseMapper.updateById(kb);
        }
    }

    @Override
    public Long createTextFile(String kbId, String name, String content) {
        log.info("手动录入文本 | kbId={} | name={} | contentLength={}", kbId, name, content.length());
        if (StrUtil.isBlank(kbId)) {
            throw new ServiceException(400, "知识库 ID 不能为空");
        }
        if (StrUtil.isBlank(name)) {
            throw new ServiceException(400, "文件名称不能为空");
        }
        if (StrUtil.isBlank(content)) {
            throw new ServiceException(400, "文本内容不能为空");
        }
        Long longKbId = parseLong(kbId);
        KnowledgeBase kb = getKnowledgeBaseById(kbId);

        // 创建文件记录
        KnowledgeFile file = new KnowledgeFile();
        file.setKbId(longKbId);
        file.setName(name);
        file.setType("txt");
        file.setSize((long) content.getBytes(java.nio.charset.StandardCharsets.UTF_8).length);
        file.setStorageUrl(null);
        file.setStatus("ready");
        file.setErrorMsg(null);
        knowledgeFileMapper.insert(file);

        // 按 chunkSize 切分文本写入切片表（按字符数模拟 token 切分）
        int chunkSize = kb.getChunkSize() == null ? 500 : kb.getChunkSize();
        int overlap = kb.getOverlap() == null ? 50 : kb.getOverlap();
        List<String> chunks = splitText(content, chunkSize, overlap);
        for (String chunk : chunks) {
            KnowledgeSlice slice = new KnowledgeSlice();
            slice.setKbId(longKbId);
            slice.setFileId(file.getId());
            slice.setContent(chunk);
            slice.setTokens(chunk.length());
            slice.setVectorStatus("done");
            knowledgeSliceMapper.insert(slice);
        }
        file.setSliceCount(chunks.size());
        knowledgeFileMapper.updateById(file);

        // 更新知识库文件数和切片数
        kb.setFileCount(kb.getFileCount() + 1);
        kb.setSliceCount(kb.getSliceCount() + chunks.size());
        knowledgeBaseMapper.updateById(kb);

        log.info("手动录入文本完成 | fileId={} | sliceCount={}", file.getId(), chunks.size());
        return file.getId();
    }

    @Override
    public Long createUrlFile(String kbId, String name, String url) {
        log.info("录入网页链接 | kbId={} | name={} | url={}", kbId, name, url);
        if (StrUtil.isBlank(kbId)) {
            throw new ServiceException(400, "知识库 ID 不能为空");
        }
        if (StrUtil.isBlank(name)) {
            throw new ServiceException(400, "文件名称不能为空");
        }
        if (StrUtil.isBlank(url)) {
            throw new ServiceException(400, "网页链接不能为空");
        }
        // 抓取网页文本内容
        String content = fetchUrlContent(url);
        if (StrUtil.isBlank(content)) {
            throw new ServiceException(500, "网页内容抓取失败或为空");
        }

        Long longKbId = parseLong(kbId);
        KnowledgeBase kb = getKnowledgeBaseById(kbId);

        // 创建文件记录
        KnowledgeFile file = new KnowledgeFile();
        file.setKbId(longKbId);
        file.setName(name);
        file.setType("url");
        file.setSize((long) content.getBytes(java.nio.charset.StandardCharsets.UTF_8).length);
        file.setStorageUrl(url);
        file.setStatus("ready");
        file.setErrorMsg(null);
        knowledgeFileMapper.insert(file);

        // 按 chunkSize 切分文本写入切片表
        int chunkSize = kb.getChunkSize() == null ? 500 : kb.getChunkSize();
        int overlap = kb.getOverlap() == null ? 50 : kb.getOverlap();
        List<String> chunks = splitText(content, chunkSize, overlap);
        for (String chunk : chunks) {
            KnowledgeSlice slice = new KnowledgeSlice();
            slice.setKbId(longKbId);
            slice.setFileId(file.getId());
            slice.setContent(chunk);
            slice.setTokens(chunk.length());
            slice.setVectorStatus("done");
            knowledgeSliceMapper.insert(slice);
        }
        file.setSliceCount(chunks.size());
        knowledgeFileMapper.updateById(file);

        // 更新知识库文件数和切片数
        kb.setFileCount(kb.getFileCount() + 1);
        kb.setSliceCount(kb.getSliceCount() + chunks.size());
        knowledgeBaseMapper.updateById(kb);

        log.info("录入网页链接完成 | fileId={} | sliceCount={}", file.getId(), chunks.size());
        return file.getId();
    }

    @Override
    public Long uploadFile(String kbId, org.springframework.web.multipart.MultipartFile file) {
        if (StrUtil.isBlank(kbId)) {
            throw new ServiceException(400, "知识库 ID 不能为空");
        }
        if (file == null || file.isEmpty()) {
            throw new ServiceException(400, "上传文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        if (StrUtil.isBlank(originalName)) {
            throw new ServiceException(400, "文件名不能为空");
        }
        String ext = getFileExt(originalName).toLowerCase();
        if (!isSupportedFileType(ext)) {
            throw new ServiceException(400, "不支持的文件类型：" + ext);
        }

        Long longKbId = parseLong(kbId);
        KnowledgeBase kb = getKnowledgeBaseById(kbId);

        // 提取文本内容（二进制文件先写入临时文件解析，解析后删除）
        String content = extractTextFromMultipartFile(file, ext);
        if (StrUtil.isBlank(content)) {
            throw new ServiceException(500, "文件内容为空或解析失败");
        }

        // 创建文件记录，原始文本内容落库
        KnowledgeFile knowledgeFile = new KnowledgeFile();
        knowledgeFile.setKbId(longKbId);
        knowledgeFile.setName(originalName);
        knowledgeFile.setType(ext);
        knowledgeFile.setSize(file.getSize());
        knowledgeFile.setContent(content);
        knowledgeFile.setStorageUrl(null);
        knowledgeFile.setStatus("ready");
        knowledgeFile.setErrorMsg(null);
        knowledgeFileMapper.insert(knowledgeFile);

        // 按 chunkSize 切分文本写入切片表
        int chunkSize = kb.getChunkSize() == null ? 500 : kb.getChunkSize();
        int overlap = kb.getOverlap() == null ? 50 : kb.getOverlap();
        List<String> chunks = splitText(content, chunkSize, overlap);
        for (String chunk : chunks) {
            KnowledgeSlice slice = new KnowledgeSlice();
            slice.setKbId(longKbId);
            slice.setFileId(knowledgeFile.getId());
            slice.setContent(chunk);
            slice.setTokens(chunk.length());
            slice.setVectorStatus("done");
            knowledgeSliceMapper.insert(slice);
        }
        knowledgeFile.setSliceCount(chunks.size());
        knowledgeFileMapper.updateById(knowledgeFile);

        // 更新知识库文件数和切片数
        kb.setFileCount(kb.getFileCount() + 1);
        kb.setSliceCount(kb.getSliceCount() + chunks.size());
        knowledgeBaseMapper.updateById(kb);

        log.info("上传文件完成 | fileId={} | name={} | sliceCount={}",
                knowledgeFile.getId(), originalName, chunks.size());
        return knowledgeFile.getId();
    }

    /**
     * 抓取网页文本内容（去除 HTML 标签）
     */
    private String fetchUrlContent(String url) {
        try {
            java.net.URLConnection conn = new java.net.URL(url).openConnection();
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            String charset = "UTF-8";
            String contentType = conn.getContentType();
            if (contentType != null) {
                java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                        "charset=([\\w-]+)").matcher(contentType);
                if (m.find()) {
                    charset = m.group(1);
                }
            }
            String html;
            try (java.io.InputStream is = conn.getInputStream();
                 java.io.BufferedReader reader = new java.io.BufferedReader(
                         new java.io.InputStreamReader(is, charset))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
                html = sb.toString();
            }
            // 移除 script/style 标签内容
            String text = html.replaceAll("(?is)<(script|style)[^>]*>.*?</\\1>", "");
            // 移除所有 HTML 标签
            text = text.replaceAll("(?s)<[^>]+>", " ");
            // 反转义常见 HTML 实体
            text = text.replace("&nbsp;", " ")
                    .replace("&amp;", "&")
                    .replace("&lt;", "<")
                    .replace("&gt;", ">")
                    .replace("&quot;", "\"")
                    .replace("&#39;", "'");
            // 压缩空白
            text = text.replaceAll("\\s+", " ").trim();
            return text;
        } catch (Exception e) {
            log.error("抓取网页内容失败 | url={} | error={}", url, e.getMessage());
            return null;
        }
    }
    /**
     * 从 MultipartFile 中提取文本内容。
     * 文本文件直接读取；二进制文件写入临时文件后解析，解析完删除临时文件。
     */
    private String extractTextFromMultipartFile(org.springframework.web.multipart.MultipartFile file, String ext) {
        if ("txt".equals(ext) || "md".equals(ext)) {
            try {
                return new String(file.getBytes(), java.nio.charset.StandardCharsets.UTF_8);
            } catch (Exception e) {
                throw new ServiceException(500, "文本文件读取失败：" + e.getMessage());
            }
        }

        java.io.File tempFile = null;
        try {
            tempFile = java.io.File.createTempFile("kb_upload_", "." + ext);
            file.transferTo(tempFile);
            String content = extractTextFromFile(tempFile, ext);
            return content;
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("文件解析异常 | error={}", e.getMessage(), e);
            throw new ServiceException(500, "文件解析失败：" + e.getMessage());
        } finally {
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    /**
     * 根据文件类型提取文本内容
     */
    private String extractTextFromFile(java.io.File tempFile, String ext) throws Exception {
        switch (ext) {
            case "pdf":
                return extractPdfText(tempFile);
            case "docx":
                return extractDocxText(tempFile);
            case "xlsx":
                return extractXlsxText(tempFile);
            default:
                throw new ServiceException(400, "暂不支持的文件解析类型：" + ext);
        }
    }

    /**
     * 提取 PDF 文本
     */
    private String extractPdfText(java.io.File tempFile) throws Exception {
        try (org.apache.pdfbox.pdmodel.PDDocument document = org.apache.pdfbox.pdmodel.PDDocument.load(tempFile)) {
            org.apache.pdfbox.text.PDFTextStripper stripper = new org.apache.pdfbox.text.PDFTextStripper();
            return stripper.getText(document);
        }
    }

    /**
     * 提取 Word 文本
     */
    private String extractDocxText(java.io.File tempFile) throws Exception {
        try (java.io.InputStream is = new java.io.FileInputStream(tempFile);
             org.apache.poi.xwpf.usermodel.XWPFDocument doc = new org.apache.poi.xwpf.usermodel.XWPFDocument(is)) {
            StringBuilder sb = new StringBuilder();
            for (org.apache.poi.xwpf.usermodel.XWPFParagraph p : doc.getParagraphs()) {
                sb.append(p.getText()).append('\n');
            }
            return sb.toString();
        }
    }

    /**
     * 提取 Excel 文本（所有 sheet 的单元格内容拼接）
     */
    private String extractXlsxText(java.io.File tempFile) throws Exception {
        try (java.io.InputStream is = new java.io.FileInputStream(tempFile);
             org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(is)) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                org.apache.poi.ss.usermodel.Sheet sheet = workbook.getSheetAt(i);
                sb.append("Sheet: ").append(sheet.getSheetName()).append('\n');
                for (org.apache.poi.ss.usermodel.Row row : sheet) {
                    for (org.apache.poi.ss.usermodel.Cell cell : row) {
                        String v = extractCellValue(cell);
                        if (StrUtil.isNotBlank(v)) {
                            sb.append(v).append('\t');
                        }
                    }
                    sb.append('\n');
                }
            }
            return sb.toString();
        }
    }

    private String extractCellValue(org.apache.poi.ss.usermodel.Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                return String.valueOf(cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    /**
     * 判断文件类型是否受支持
     */
    private boolean isSupportedFileType(String ext) {
        return "txt".equals(ext) || "md".equals(ext) || "pdf".equals(ext)
                || "docx".equals(ext) || "xlsx".equals(ext);
    }

    /**
     * 获取文件扩展名（不含点）
     */
    private String getFileExt(String filename) {
        if (StrUtil.isBlank(filename)) {
            return "";
        }
        int idx = filename.lastIndexOf('.');
        return idx > 0 && idx < filename.length() - 1 ? filename.substring(idx + 1) : "";
    }

    /**
     * 按指定大小和重叠度切分文本
     */
    private List<String> splitText(String text, int chunkSize, int overlap) {
        List<String> chunks = new java.util.ArrayList<>();
        int step = chunkSize - overlap;
        if (step <= 0) {
            step = chunkSize;
        }
        int len = text.length();
        int start = 0;
        while (start < len) {
            int end = Math.min(start + chunkSize, len);
            chunks.add(text.substring(start, end));
            if (end >= len) {
                break;
            }
            start += step;
        }
        return chunks;
    }

    @Override
    public List<KnowledgeRetrievalItem> retrievalTest(KnowledgeRetrievalRequest request) {
        log.info("知识库检索测试 | request={}", request);
        if (StrUtil.isBlank(request.getKbId()) || StrUtil.isBlank(request.getQuery())) {
            return Collections.emptyList();
        }
        Long kbId = parseLong(request.getKbId());
        KnowledgeBase kb = knowledgeBaseMapper.selectById(kbId);
        if (kb == null) {
            return Collections.emptyList();
        }

        // 读取该知识库所有有效切片
        LambdaQueryWrapper<KnowledgeSlice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KnowledgeSlice::getKbId, kbId);
        wrapper.orderByDesc(KnowledgeSlice::getCreateTime);
        List<KnowledgeSlice> slices = knowledgeSliceMapper.selectList(wrapper);
        if (slices.isEmpty()) {
            return Collections.emptyList();
        }

        // 基于 BM25 + 覆盖率 + 精确短语匹配计算文本相似度并排序
        String query = request.getQuery().trim().toLowerCase();
        int topK = kb.getTopK() == null ? 5 : kb.getTopK();
        double threshold = kb.getSimilarityThreshold() == null ? 0.50 : kb.getSimilarityThreshold().doubleValue();

        List<KnowledgeRetrievalItem> items = rankSlicesByRelevance(query, slices, threshold, topK);
        log.info("知识库检索测试完成 | kbId={} | query={} | candidates={} | result={}",
                request.getKbId(), query, slices.size(), items.size());
        return items;
    }

    /**
     * 对切片列表按与查询的相关性排序并返回 topK。
     */
    private List<KnowledgeRetrievalItem> rankSlicesByRelevance(String query, List<KnowledgeSlice> slices,
                                                               double threshold, int topK) {
        if (StrUtil.isBlank(query) || slices == null || slices.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> queryTerms = tokenizeTerms(query);
        if (queryTerms.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> uniqueQueryTerms = new HashSet<>(queryTerms);

        // 预计算所有切片的词频与文档长度
        List<Map<String, Integer>> docTermFrequencies = new java.util.ArrayList<>(slices.size());
        List<Integer> docLengths = new java.util.ArrayList<>(slices.size());
        int totalLength = 0;
        for (KnowledgeSlice slice : slices) {
            String content = StrUtil.blankToDefault(slice.getContent(), "").toLowerCase();
            List<String> terms = tokenizeTerms(content);
            Map<String, Integer> tf = new HashMap<>();
            for (String term : terms) {
                tf.put(term, tf.getOrDefault(term, 0) + 1);
            }
            docTermFrequencies.add(tf);
            docLengths.add(terms.size());
            totalLength += terms.size();
        }
        double avgDocLength = totalLength / (double) slices.size();

        // 计算查询词在切片集合中的文档频率 DF
        Map<String, Integer> dfMap = new HashMap<>();
        for (String term : uniqueQueryTerms) {
            int df = 0;
            for (Map<String, Integer> tf : docTermFrequencies) {
                if (tf.containsKey(term)) {
                    df++;
                }
            }
            dfMap.put(term, df);
        }

        // 计算每个切片的相关性原始分
        int docCount = slices.size();
        List<RetrievalScore> scores = new java.util.ArrayList<>(slices.size());
        for (int i = 0; i < slices.size(); i++) {
            KnowledgeSlice slice = slices.get(i);
            String content = StrUtil.blankToDefault(slice.getContent(), "").toLowerCase();
            Map<String, Integer> tf = docTermFrequencies.get(i);
            int docLength = docLengths.get(i);

            double bm25 = computeBm25(queryTerms, tf, docLength, avgDocLength, dfMap, docCount);
            double coverage = computeCoverage(uniqueQueryTerms, tf);
            double phraseScore = computePhraseScore(query, content);

            scores.add(new RetrievalScore(slice, bm25, coverage, phraseScore));
        }

        // 归一化：避免 BM25 绝对值过大淹没短语与覆盖信号
        final double maxBm25 = Math.max(scores.stream().mapToDouble(rs -> rs.bm25).max().orElse(1.0), 1.0);
        final double maxPhrase = Math.max(scores.stream().mapToDouble(rs -> rs.phraseScore).max().orElse(1.0), 1.0);

        // 对原始分做非线性缩放，使高相关文档接近 1，低相关文档接近 0
        List<KnowledgeRetrievalItem> items = scores.stream()
                .map(rs -> {
                    double bm25Norm = rs.bm25 / maxBm25;
                    double phraseNorm = rs.phraseScore / maxPhrase;
                    // 覆盖率作为门控：低覆盖文档整体降权，避免“只命中常见词”却得高分
                    double weighted = bm25Norm * 0.35 + phraseNorm * 0.35 + rs.coverage * 0.30;
                    double rawScore = weighted * (0.4 + 0.6 * rs.coverage);
                    double finalScore = 1.0 - Math.exp(-rawScore * 2.5);
                    KnowledgeRetrievalItem item = new KnowledgeRetrievalItem();
                    item.setSliceId(String.valueOf(rs.slice.getId()));
                    item.setContent(rs.slice.getContent());
                    item.setScore(BigDecimal.valueOf(finalScore).setScale(4, RoundingMode.HALF_UP));
                    return item;
                })
                .filter(item -> item.getScore().doubleValue() >= threshold)
                .sorted((a, b) -> Double.compare(b.getScore().doubleValue(), a.getScore().doubleValue()))
                .limit(topK)
                .collect(Collectors.toList());
        if (!items.isEmpty()) {
            RetrievalScore top = scores.stream()
                    .filter(rs -> String.valueOf(rs.slice.getId()).equals(items.get(0).getSliceId()))
                    .findFirst().orElse(null);
            log.info("检索得分明细 | sliceId={} | bm25={} | bm25Norm={} | phraseScore={} | phraseNorm={} | coverage={} | final={}",
                    items.get(0).getSliceId(), top == null ? 0 : top.bm25,
                    top == null ? 0 : top.bm25 / maxBm25,
                    top == null ? 0 : top.phraseScore,
                    top == null ? 0 : top.phraseScore / maxPhrase,
                    top == null ? 0 : top.coverage,
                    items.get(0).getScore());
        }
        return items;
    }

    /**
     * 计算查询与文档的连续中文短语匹配得分。
     * 仅对中文子串进行匹配，英文/数字由 BM25 负责；越长的连续中文匹配得分越高。
     */
    private double computePhraseScore(String query, String content) {
        if (StrUtil.isBlank(query) || StrUtil.isBlank(content)) {
            return 0.0;
        }
        String q = query.toLowerCase();
        String c = content.toLowerCase();
        double score = 0.0;
        int i = 0;
        while (i < q.length()) {
            if (!isChineseChar(q.charAt(i))) {
                i++;
                continue;
            }
            int chineseEnd = i;
            while (chineseEnd < q.length() && isChineseChar(q.charAt(chineseEnd))) {
                chineseEnd++;
            }
            String chinese = q.substring(i, chineseEnd);
            int maxLen = Math.min(chinese.length(), 8);
            boolean matched = false;
            for (int len = maxLen; len >= 2 && !matched; len--) {
                for (int start = 0; start <= chinese.length() - len; start++) {
                    String sub = chinese.substring(start, start + len);
                    if (c.contains(sub)) {
                        score += (double) len * len;
                        matched = true;
                        break;
                    }
                }
            }
            if (!matched && chinese.length() == 1 && c.contains(chinese)) {
                score += 1.0;
            }
            i = chineseEnd;
        }
        return score;
    }

    /**
     * BM25 得分（对查询词求和）。
     */
    private double computeBm25(List<String> queryTerms, Map<String, Integer> docTf, int docLength,
                               double avgDocLength, Map<String, Integer> dfMap, int docCount) {
        final double k1 = 1.5;
        final double b = 0.75;
        double score = 0.0;
        for (String term : queryTerms) {
            int tf = docTf.getOrDefault(term, 0);
            if (tf == 0) {
                continue;
            }
            int df = dfMap.getOrDefault(term, 0);
            double idf = Math.log((docCount - df + 0.5) / (df + 0.5) + 1.0);
            double denom = tf + k1 * (1.0 - b + b * docLength / avgDocLength);
            score += idf * tf * (k1 + 1.0) / denom;
        }
        return score;
    }

    /**
     * 查询词在文档中的覆盖率。
     */
    private double computeCoverage(Set<String> uniqueQueryTerms, Map<String, Integer> docTf) {
        if (uniqueQueryTerms.isEmpty()) {
            return 0.0;
        }
        int matched = 0;
        for (String term : uniqueQueryTerms) {
            if (docTf.containsKey(term)) {
                matched++;
            }
        }
        return (double) matched / uniqueQueryTerms.size();
    }

    /**
     * 分词：英文/数字连续串作为 term，中文按连续字符生成 2-gram（长度不足则保留单字）。
     */
    private List<String> tokenizeTerms(String text) {
        List<String> terms = new java.util.ArrayList<>();
        StringBuilder enSb = new StringBuilder();
        StringBuilder cnSb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (isChineseChar(ch)) {
                if (enSb.length() > 0) {
                    terms.add(enSb.toString());
                    enSb.setLength(0);
                }
                cnSb.append(ch);
            } else if (Character.isLetterOrDigit(ch)) {
                if (cnSb.length() > 0) {
                    addChineseTerms(terms, cnSb.toString());
                    cnSb.setLength(0);
                }
                enSb.append(ch);
            } else {
                if (enSb.length() > 0) {
                    terms.add(enSb.toString());
                    enSb.setLength(0);
                }
                if (cnSb.length() > 0) {
                    addChineseTerms(terms, cnSb.toString());
                    cnSb.setLength(0);
                }
            }
        }
        if (enSb.length() > 0) {
            terms.add(enSb.toString());
        }
        if (cnSb.length() > 0) {
            addChineseTerms(terms, cnSb.toString());
        }
        return terms;
    }

    private void addChineseTerms(List<String> terms, String chinese) {
        if (chinese.length() == 1) {
            terms.add(chinese);
            return;
        }
        for (int i = 0; i <= chinese.length() - 2; i++) {
            terms.add(chinese.substring(i, i + 2));
        }
    }

    private boolean isChineseChar(char ch) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(ch);
        return block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS;
    }

    /**
     * 检索打分中间对象。
     */
    private static class RetrievalScore {
        private final KnowledgeSlice slice;
        private final double bm25;
        private final double coverage;
        private final double phraseScore;

        RetrievalScore(KnowledgeSlice slice, double bm25, double coverage, double phraseScore) {
            this.slice = slice;
            this.bm25 = bm25;
            this.coverage = coverage;
            this.phraseScore = phraseScore;
        }
    }

    // ==================== 内部方法 ====================

    private KnowledgeBase getKnowledgeBaseById(String id) {
        Long longId = parseLong(id);
        KnowledgeBase kb = knowledgeBaseMapper.selectById(longId);
        if (kb == null) {
            throw new ServiceException(404, "知识库不存在");
        }
        return kb;
    }

    private KnowledgeBaseVO convertToVO(KnowledgeBase kb) {
        KnowledgeBaseVO vo = new KnowledgeBaseVO();
        vo.setId(String.valueOf(kb.getId()));
        vo.setName(kb.getName());
        vo.setDescription(kb.getDescription());
        vo.setFileCount(kb.getFileCount());
        vo.setSliceCount(kb.getSliceCount());
        vo.setStatus(kb.getStatus());
        vo.setChunkSize(kb.getChunkSize());
        vo.setOverlap(kb.getOverlap());
        vo.setTopK(kb.getTopK());
        vo.setSimilarityThreshold(kb.getSimilarityThreshold());
        vo.setEmbeddingModelId(kb.getEmbeddingModelId() == null ? null : String.valueOf(kb.getEmbeddingModelId()));
        vo.setTeamId(kb.getTeamId() == null ? null : String.valueOf(kb.getTeamId()));
        vo.setCreatorId(kb.getCreatorId() == null ? null : String.valueOf(kb.getCreatorId()));
        vo.setCreateTime(kb.getCreateTime());
        vo.setUpdateTime(kb.getUpdateTime());
        return vo;
    }

    private Long parseLong(String str) {
        if (StrUtil.isBlank(str)) {
            return null;
        }
        try {
            return Long.valueOf(str);
        } catch (NumberFormatException e) {
            throw new ServiceException(400, "ID 格式错误: " + str);
        }
    }
}
