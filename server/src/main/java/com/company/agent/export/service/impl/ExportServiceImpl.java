package com.company.agent.export.service.impl;

import com.company.agent.common.exception.ServiceException;
import com.company.agent.export.service.ExportService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据导出服务实现
 * 通过 JdbcTemplate 读取扁平数据，支持 JSON 与 Excel 两种格式。
 */
@Slf4j
@Service
public class ExportServiceImpl implements ExportService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** 导出格式常量 */
    private static final String FORMAT_JSON = "json";
    private static final String FORMAT_EXCEL = "excel";

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    public byte[] export(String type, String format) {
        if (!StringUtils.hasText(type) || !StringUtils.hasText(format)) {
            throw new ServiceException(400, "type 与 format 不能为空");
        }
        ExportSchema schema = resolveSchema(type);
        log.info("数据导出 | type={} | format={}", type, format);
        // 查询指定列
        String columns = String.join(",", schema.columns);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT " + columns + " FROM " + schema.table + " WHERE " + schema.filter
                        + " ORDER BY " + schema.orderBy + " DESC");
        if (FORMAT_JSON.equals(format)) {
            return exportJson(schema, rows);
        }
        if (FORMAT_EXCEL.equals(format)) {
            return exportExcel(schema, rows);
        }
        throw new ServiceException(400, "不支持的导出格式: " + format);
    }

    /**
     * JSON 导出：按 schema 列过滤，输出 [{列:值}] 数组
     */
    private byte[] exportJson(ExportSchema schema, List<Map<String, Object>> rows) {
        List<Map<String, Object>> result = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            for (int i = 0; i < schema.columns.length; i++) {
                item.put(schema.headers[i], row.get(schema.columns[i]));
            }
            result.add(item);
        }
        try {
            return MAPPER.writeValueAsBytes(result);
        } catch (IOException e) {
            log.error("JSON 导出失败 | type={} | error={}", schema.table, e.getMessage());
            throw new ServiceException(500, "JSON 导出失败");
        }
    }

    /**
     * Excel 导出：表头 + 数据行
     */
    private byte[] exportExcel(ExportSchema schema, List<Map<String, Object>> rows) {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet(schema.sheetName);
            CellStyle headerStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            // 表头
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < schema.headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(schema.headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, Math.min(30 * 256, Math.max(12 * 256, schema.headers[i].length() * 2 * 256)));
            }
            // 数据行
            int rowIdx = 1;
            for (Map<String, Object> row : rows) {
                Row dataRow = sheet.createRow(rowIdx++);
                for (int i = 0; i < schema.columns.length; i++) {
                    Cell cell = dataRow.createCell(i);
                    Object val = row.get(schema.columns[i]);
                    if (val == null) {
                        cell.setCellValue("");
                    } else if (val instanceof Number) {
                        cell.setCellValue(((Number) val).doubleValue());
                    } else {
                        cell.setCellValue(String.valueOf(val));
                    }
                }
            }
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            log.error("Excel 导出失败 | type={} | error={}", schema.table, e.getMessage());
            throw new ServiceException(500, "Excel 导出失败");
        }
    }

    /**
     * 解析导出 Schema
     */
    private ExportSchema resolveSchema(String type) {
        switch (type) {
            case "conversation":
                return new ExportSchema("conversation", "delete_flag = 0", "create_time",
                        new String[]{"id", "agent_name", "user_name", "message_count", "status", "satisfaction", "create_time"},
                        new String[]{"ID", "Agent", "用户", "消息数", "状态", "满意度", "创建时间"}, "会话记录");
            case "agent":
                return new ExportSchema("agent_info", "delete_flag = 0", "create_time",
                        new String[]{"id", "name", "scene", "status", "call_count", "success_rate", "avg_latency", "create_time"},
                        new String[]{"ID", "名称", "场景", "状态", "调用次数", "成功率", "平均耗时(ms)", "创建时间"}, "Agent数据");
            case "model":
                return new ExportSchema("model_info", "delete_flag = 0", "create_time",
                        new String[]{"id", "name", "provider", "status", "call_count", "success_rate", "avg_latency", "create_time"},
                        new String[]{"ID", "模型", "供应商", "状态", "调用次数", "成功率", "平均耗时(ms)", "创建时间"}, "模型数据");
            case "log":
                return new ExportSchema("operation_log", "1 = 1", "create_time",
                        new String[]{"id", "user_name", "module", "action", "target", "ip", "status", "create_time"},
                        new String[]{"ID", "操作人", "模块", "操作", "对象", "IP", "状态", "操作时间"}, "操作日志");
            default:
                throw new ServiceException(400, "不支持的导出类型: " + type);
        }
    }

    /**
     * 导出结构描述
     */
    private static class ExportSchema {
        private final String table;
        private final String filter;
        private final String orderBy;
        private final String[] columns;
        private final String[] headers;
        private final String sheetName;

        ExportSchema(String table, String filter, String orderBy,
                     String[] columns, String[] headers, String sheetName) {
            this.table = table;
            this.filter = filter;
            this.orderBy = orderBy;
            this.columns = columns;
            this.headers = headers;
            this.sheetName = sheetName;
        }
    }
}
