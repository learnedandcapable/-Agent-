package com.company.agent.monitor.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.monitor.entity.AlertInfo;
import com.company.agent.monitor.mapper.AlertInfoMapper;
import com.company.agent.monitor.vo.AgentMetricVO;
import com.company.agent.monitor.vo.AlertVO;
import com.company.agent.monitor.vo.ModelMetricVO;
import com.company.agent.monitor.vo.PlatformOverviewVO;
import com.company.agent.monitor.vo.ToolMetricVO;
import com.company.agent.monitor.vo.TrendPoint;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 监控服务实现
 * 数据来源：agent_info / conversation / conversation_message / conversation_trace /
 *          model_info / plugin_info / user_info 等真实业务表聚合
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MonitorServiceImpl implements MonitorService {

    private final AlertInfoMapper alertInfoMapper;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public PlatformOverviewVO getPlatformOverview() {
        log.info("查询平台总览");
        PlatformOverviewVO vo = new PlatformOverviewVO();

        // 活跃 Agent 数（已发布 + 草稿均统计，排除已删除）
        Integer activeAgents = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM agent_info WHERE delete_flag = 0 AND status IN ('published','draft')",
                Integer.class);
        vo.setActiveAgents(activeAgents == null ? 0 : activeAgents);

        // 总用户数
        Integer totalUsers = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_info WHERE delete_flag = 0",
                Integer.class);
        vo.setTotalUsers(totalUsers == null ? 0 : totalUsers);

        // 会话总数
        Long totalSessions = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM conversation",
                Long.class);
        vo.setTotalSessions(totalSessions == null ? 0L : totalSessions);

        // 有效会话数（message_count > 1 视为有效往返）
        Long validSessions = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM conversation WHERE message_count > 1",
                Long.class);
        vo.setValidSessions(validSessions == null ? 0L : validSessions);

        // 总访问量 = 会话总数 + 工具调用次数（近似平台访问量）
        Long toolCalls = jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(call_count), 0) FROM plugin_info WHERE delete_flag = 0",
                Long.class);
        vo.setToolCalls(toolCalls == null ? 0L : toolCalls);
        vo.setTotalVisits((totalSessions == null ? 0L : totalSessions) + (toolCalls == null ? 0L : toolCalls));

        // 知识库调用次数（暂以知识库文件数近似，后续可扩展埋点）
        Long knowledgeCalls = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM knowledge_file WHERE delete_flag = 0",
                Long.class);
        vo.setKnowledgeCalls(knowledgeCalls == null ? 0L : knowledgeCalls);

        // 访问趋势（最近 7 天会话数）
        vo.setVisitsTrend(buildSessionsTrend(7));
        // 会话趋势（最近 7 天会话数）
        vo.setSessionsTrend(buildSessionsTrend(7));

        return vo;
    }

    @Override
    public List<AgentMetricVO> getAgentMetrics() {
        log.info("查询 Agent 维度指标");
        List<AgentMetricVO> result = jdbcTemplate.query(
                "SELECT id, name, avatar, call_count, success_rate, avg_latency " +
                        "FROM agent_info WHERE delete_flag = 0 ORDER BY call_count DESC",
                (rs, rowNum) -> {
                    AgentMetricVO m = new AgentMetricVO();
                    m.setId(String.valueOf(rs.getLong("id")));
                    m.setName(rs.getString("name"));
                    m.setAvatar(rs.getString("avatar"));
                    m.setVisits(rs.getLong("call_count"));
                    BigDecimal successRate = rs.getBigDecimal("success_rate");
                    m.setSuccessRate(successRate == null ? BigDecimal.ZERO : successRate);
                    m.setErrorRate(successRate == null ? BigDecimal.valueOf(100) : BigDecimal.valueOf(100).subtract(successRate));
                    m.setAvgLatency(rs.getInt("avg_latency"));
                    // 满意度/使用占比暂以成功率近似
                    m.setSatisfaction(successRate == null ? BigDecimal.ZERO : successRate);
                    m.setUsageRate(BigDecimal.ZERO);
                    m.setTrend(Collections.emptyList());
                    return m;
                });
        // 计算 usageRate（占比 = 当前 Agent call_count / 总 call_count）
        long total = result.stream().mapToLong(AgentMetricVO::getVisits).sum();
        if (total > 0) {
            result.forEach(m -> m.setUsageRate(
                    BigDecimal.valueOf(m.getVisits())
                            .multiply(BigDecimal.valueOf(100))
                            .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)));
        }
        return result;
    }

    @Override
    public List<ModelMetricVO> getModelMetrics() {
        log.info("查询模型维度指标");
        return jdbcTemplate.query(
                "SELECT id, name, provider, call_count, success_rate, avg_latency " +
                        "FROM model_info WHERE delete_flag = 0 ORDER BY call_count DESC",
                (rs, rowNum) -> {
                    ModelMetricVO m = new ModelMetricVO();
                    m.setId(String.valueOf(rs.getLong("id")));
                    m.setName(rs.getString("name"));
                    m.setProvider(rs.getString("provider"));
                    m.setCallCount(rs.getLong("call_count"));
                    BigDecimal successRate = rs.getBigDecimal("success_rate");
                    m.setSuccessRate(successRate == null ? BigDecimal.ZERO : successRate);
                    m.setAvgLatency(rs.getInt("avg_latency"));
                    // 错误数 = 调用次数 * (1 - 成功率/100)
                    long calls = m.getCallCount() == null ? 0L : m.getCallCount();
                    double rate = successRate == null ? 0D : successRate.doubleValue();
                    m.setErrorCount(Math.round(calls * (100 - rate) / 100));
                    m.setTokenUsage(0L); // 暂无埋点
                    return m;
                });
    }

    @Override
    public List<ToolMetricVO> getToolMetrics() {
        log.info("查询工具维度指标");
        return jdbcTemplate.query(
                "SELECT id, name, call_count, fail_count, avg_latency " +
                        "FROM plugin_info WHERE delete_flag = 0 ORDER BY call_count DESC",
                (rs, rowNum) -> {
                    ToolMetricVO m = new ToolMetricVO();
                    m.setId(String.valueOf(rs.getLong("id")));
                    m.setName(rs.getString("name"));
                    m.setCallCount(rs.getLong("call_count"));
                    m.setFailCount(rs.getLong("fail_count"));
                    m.setAvgLatency(rs.getInt("avg_latency"));
                    long calls = m.getCallCount() == null ? 0L : m.getCallCount();
                    long fails = m.getFailCount() == null ? 0L : m.getFailCount();
                    if (calls > 0) {
                        m.setFailRate(BigDecimal.valueOf(fails)
                                .multiply(BigDecimal.valueOf(100))
                                .divide(BigDecimal.valueOf(calls), 2, RoundingMode.HALF_UP));
                    } else {
                        m.setFailRate(BigDecimal.ZERO);
                    }
                    return m;
                });
    }

    @Override
    public List<AlertVO> getAlertList() {
        log.info("查询告警列表");
        LambdaQueryWrapper<AlertInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(AlertInfo::getCreateTime);
        List<AlertInfo> alerts = alertInfoMapper.selectList(wrapper);
        return alerts.stream().map(this::toAlertVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resolveAlert(String id) {
        log.info("处理告警 | id={}", id);
        updateAlertStatus(id, "resolved");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ignoreAlert(String id) {
        log.info("忽略告警 | id={}", id);
        updateAlertStatus(id, "ignored");
    }

    /**
     * 构建最近 N 天会话趋势
     */
    private List<TrendPoint> buildSessionsTrend(int days) {
        // 查询最近 N 天每天会话数
        List<TrendPoint> dbPoints = jdbcTemplate.query(
                "SELECT DATE(create_time) AS d, COUNT(*) AS c FROM conversation " +
                        "WHERE create_time >= ? GROUP BY DATE(create_time) ORDER BY d",
                rs -> {
                    List<TrendPoint> list = new ArrayList<>();
                    while (rs.next()) {
                        Date d = rs.getDate("d");
                        long c = rs.getLong("c");
                        LocalDate ld = d.toLocalDate();
                        list.add(new TrendPoint(ld.getMonthValue() + "/" + ld.getDayOfMonth(), c));
                    }
                    return list;
                },
                LocalDateTime.now().minusDays(days - 1L));

        // 补齐缺失日期为 0
        List<TrendPoint> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String label = date.getMonthValue() + "/" + date.getDayOfMonth();
            Long value = dbPoints.stream()
                    .filter(p -> p.getDate().equals(label))
                    .map(TrendPoint::getValue)
                    .findFirst().orElse(0L);
            result.add(new TrendPoint(label, value));
        }
        return result;
    }

    /**
     * 更新告警状态
     */
    private void updateAlertStatus(String id, String status) {
        Long alertId = parseId(id);
        AlertInfo exists = alertInfoMapper.selectById(alertId);
        if (exists == null) {
            throw new ServiceException(404, "告警不存在");
        }
        AlertInfo update = new AlertInfo();
        update.setId(alertId);
        update.setStatus(status);
        update.setUpdateTime(LocalDateTime.now());
        alertInfoMapper.updateById(update);
    }

    /**
     * 告警实体转 VO
     */
    private AlertVO toAlertVO(AlertInfo entity) {
        AlertVO vo = new AlertVO();
        vo.setId(String.valueOf(entity.getId()));
        vo.setLevel(entity.getLevel());
        vo.setTitle(entity.getTitle());
        vo.setContent(entity.getContent());
        vo.setSource(entity.getSource());
        vo.setStatus(entity.getStatus());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }

    /**
     * 字符串 ID 转 Long
     */
    private Long parseId(String id) {
        if (!StringUtils.hasText(id)) {
            throw new ServiceException(400, "ID 不能为空");
        }
        try {
            return Long.valueOf(id);
        } catch (NumberFormatException e) {
            throw new ServiceException(400, "ID 格式错误");
        }
    }

    @Override
    public byte[] exportExcel(String type) {
        log.info("导出统计报表 Excel | type={}", type);
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if ("agent".equals(type)) {
                buildAgentSheet(wb);
            } else if ("model".equals(type)) {
                buildModelSheet(wb);
            } else if ("tool".equals(type)) {
                buildToolSheet(wb);
            } else if ("alert".equals(type)) {
                buildAlertSheet(wb);
            } else {
                buildOverviewSheet(wb);
                buildAgentSheet(wb);
                buildModelSheet(wb);
                buildToolSheet(wb);
                buildAlertSheet(wb);
            }
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            log.error("导出 Excel 失败 | type={} | error={}", type, e.getMessage());
            throw new ServiceException(500, "导出 Excel 失败");
        }
    }

    @Override
    @Scheduled(fixedDelay = 60000)
    public void autoGenerateAlerts() {
        log.info("开始扫描异常调用并自动产生告警");
        generateModelAlerts();
        generatePluginAlerts();
        log.info("异常告警扫描完成");
    }

    /**
     * 扫描最近 1 分钟模型调用失败 / 超时 / 限流记录并产生告警
     */
    private void generateModelAlerts() {
        LocalDateTime window = LocalDateTime.now().minusMinutes(1);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT model_id, COUNT(*) AS cnt, MAX(error_msg) AS err " +
                        "FROM model_call_log WHERE create_time >= ? " +
                        "AND status IN ('fail','limited') GROUP BY model_id",
                window);
        for (Map<String, Object> row : rows) {
            Number modelIdNum = (Number) row.get("model_id");
            if (modelIdNum == null) {
                continue;
            }
            Long modelId = modelIdNum.longValue();
            long cnt = ((Number) row.get("cnt")).longValue();
            String modelName = queryName("model_info", modelId);
            String title = "模型调用异常：" + modelName;
            String detail = "最近 1 分钟发生 " + cnt + " 次调用失败/超时/限流";
            String err = (String) row.get("err");
            if (StringUtils.hasText(err)) {
                detail += "，最后错误：" + truncate(err, 200);
            }
            createAlertIfAbsent("模型监控", title, "danger", detail);
        }
    }

    /**
     * 扫描最近 1 分钟插件调用失败记录并产生告警
     */
    private void generatePluginAlerts() {
        LocalDateTime window = LocalDateTime.now().minusMinutes(1);
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT plugin_id, COUNT(*) AS cnt, MAX(error_msg) AS err " +
                        "FROM plugin_log WHERE create_time >= ? AND status = 'fail' GROUP BY plugin_id",
                window);
        for (Map<String, Object> row : rows) {
            Number pluginIdNum = (Number) row.get("plugin_id");
            if (pluginIdNum == null) {
                continue;
            }
            Long pluginId = pluginIdNum.longValue();
            long cnt = ((Number) row.get("cnt")).longValue();
            String pluginName = queryName("plugin_info", pluginId);
            String title = "插件调用异常：" + pluginName;
            String detail = "最近 1 分钟发生 " + cnt + " 次插件调用失败";
            String err = (String) row.get("err");
            if (StringUtils.hasText(err)) {
                detail += "，最后错误：" + truncate(err, 200);
            }
            createAlertIfAbsent("插件监控", title, "warning", detail);
        }
    }

    /**
     * 同源同标题的未处理告警已存在时不再重复产生
     */
    private void createAlertIfAbsent(String source, String title, String level, String content) {
        LambdaQueryWrapper<AlertInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AlertInfo::getSource, source)
                .eq(AlertInfo::getTitle, title)
                .eq(AlertInfo::getStatus, "pending");
        Long exists = alertInfoMapper.selectCount(wrapper);
        if (exists != null && exists > 0) {
            return;
        }
        AlertInfo alert = new AlertInfo();
        alert.setLevel(level);
        alert.setTitle(title);
        alert.setContent(content);
        alert.setSource(source);
        alert.setStatus("pending");
        alertInfoMapper.insert(alert);
        log.info("自动产生告警 | source={} | title={}", source, title);
    }

    /**
     * 根据主键查询名称
     */
    private String queryName(String table, Long id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT name FROM " + table + " WHERE id = ?", String.class, id);
        } catch (Exception e) {
            return String.valueOf(id);
        }
    }

    /**
     * 构建平台总览 Sheet
     */
    private void buildOverviewSheet(Workbook wb) {
        PlatformOverviewVO o = getPlatformOverview();
        List<Object[]> rows = new ArrayList<>();
        rows.add(new Object[]{"活跃 Agent 数", o.getActiveAgents()});
        rows.add(new Object[]{"总用户数", o.getTotalUsers()});
        rows.add(new Object[]{"会话总数", o.getTotalSessions()});
        rows.add(new Object[]{"有效会话数", o.getValidSessions()});
        rows.add(new Object[]{"工具调用次数", o.getToolCalls()});
        rows.add(new Object[]{"知识库调用次数", o.getKnowledgeCalls()});
        rows.add(new Object[]{"总访问量", o.getTotalVisits()});
        createSheet(wb, "平台总览", new String[]{"指标", "数值"}, rows);
    }

    /**
     * 构建 Agent 维度 Sheet
     */
    private void buildAgentSheet(Workbook wb) {
        List<Object[]> rows = new ArrayList<>();
        for (AgentMetricVO m : getAgentMetrics()) {
            rows.add(new Object[]{
                    m.getName(), m.getVisits(), toPercent(m.getUsageRate()),
                    toPercent(m.getSuccessRate()), toPercent(m.getErrorRate()),
                    m.getAvgLatency()});
        }
        createSheet(wb, "Agent 指标", new String[]{"Agent", "访问量", "使用率(%)", "成功率(%)", "报错率(%)", "平均耗时(ms)"}, rows);
    }

    /**
     * 构建模型维度 Sheet
     */
    private void buildModelSheet(Workbook wb) {
        List<Object[]> rows = new ArrayList<>();
        for (ModelMetricVO m : getModelMetrics()) {
            rows.add(new Object[]{
                    m.getName(), m.getProvider(), m.getCallCount(),
                    toPercent(m.getSuccessRate()), m.getErrorCount(), m.getAvgLatency()});
        }
        createSheet(wb, "模型指标", new String[]{"模型", "服务商", "调用量", "成功率(%)", "异常次数", "平均耗时(ms)"}, rows);
    }

    /**
     * 构建工具维度 Sheet
     */
    private void buildToolSheet(Workbook wb) {
        List<Object[]> rows = new ArrayList<>();
        for (ToolMetricVO m : getToolMetrics()) {
            rows.add(new Object[]{
                    m.getName(), m.getCallCount(), m.getFailCount(),
                    toPercent(m.getFailRate()), m.getAvgLatency()});
        }
        createSheet(wb, "工具指标", new String[]{"插件", "调用次数", "失败次数", "失败率(%)", "平均耗时(ms)"}, rows);
    }

    /**
     * 构建告警记录 Sheet
     */
    private void buildAlertSheet(Workbook wb) {
        List<Object[]> rows = new ArrayList<>();
        for (AlertVO a : getAlertList()) {
            rows.add(new Object[]{
                    a.getTitle(), a.getLevel(), a.getSource(),
                    a.getStatus(), a.getContent(),
                    a.getCreateTime() == null ? "" : a.getCreateTime().toString()});
        }
        createSheet(wb, "告警记录", new String[]{"标题", "级别", "来源", "状态", "内容", "时间"}, rows);
    }

    /**
     * 通用建 Sheet 方法（带表头样式与列宽）
     */
    private void createSheet(Workbook wb, String sheetName, String[] headers, List<Object[]> rows) {
        Sheet sheet = wb.createSheet(sheetName);
        CellStyle headerStyle = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        headerStyle.setFont(font);
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, Math.min(30 * 256, Math.max(12 * 256, headers[i].length() * 2 * 256)));
        }
        int rowIdx = 1;
        for (Object[] data : rows) {
            Row row = sheet.createRow(rowIdx++);
            for (int i = 0; i < data.length; i++) {
                Cell cell = row.createCell(i);
                Object val = data[i];
                if (val == null) {
                    cell.setCellValue("");
                } else if (val instanceof Number) {
                    cell.setCellValue(((Number) val).doubleValue());
                } else {
                    cell.setCellValue(String.valueOf(val));
                }
            }
        }
    }

    /**
     * 小数比例（0.xx）转百分比值
     */
    private double toPercent(BigDecimal value) {
        return value == null ? 0D : value.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * 截断字符串
     */
    private String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max);
    }
}
