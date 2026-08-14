package com.company.agent.export.service;

/**
 * 数据导出服务接口（会话记录 / Agent / 模型 / 日志 批量导出）
 */
public interface ExportService {

    /**
     * 导出数据
     *
     * @param type   数据类型：conversation / agent / model / log
     * @param format 导出格式：json / excel
     * @return 文件字节内容
     */
    byte[] export(String type, String format);
}
