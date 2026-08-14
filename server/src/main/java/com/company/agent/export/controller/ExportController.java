package com.company.agent.export.controller;

import com.company.agent.common.util.OperationLogHelper;
import com.company.agent.export.service.ExportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * 数据导出接口（会话记录 / Agent / 模型 / 日志 批量导出）
 */
@Slf4j
@RestController
public class ExportController {

    @Resource
    private ExportService exportService;

    @Resource
    private OperationLogHelper operationLogHelper;

    /**
     * 批量导出
     *
     * @param type   数据类型：conversation / agent / model / log
     * @param format 导出格式：json / excel
     */
    @GetMapping("/api/export")
    public ResponseEntity<byte[]> export(@RequestParam("type") String type,
                                         @RequestParam(value = "format", defaultValue = "json") String format)
            throws UnsupportedEncodingException {
        byte[] data = exportService.export(type, format);
        String ext = "excel".equals(format) ? "xlsx" : "json";
        String filename = URLEncoder.encode(type + "-export." + ext, "UTF-8");
        operationLogHelper.log("数据导出", "导出", type + "/" + format);
        return ResponseEntity.ok()
                .contentType("excel".equals(format)
                        ? MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                        : MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .body(data);
    }
}
