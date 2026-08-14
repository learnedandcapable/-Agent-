package com.company.agent.system.log.service;

import com.company.agent.common.api.PageResult;
import com.company.agent.system.log.entity.OperationLog;
import com.company.agent.system.log.vo.OperationLogPageQuery;
import com.company.agent.system.log.vo.OperationLogVO;

/**
 * 操作日志服务接口
 */
public interface OperationLogService {

    /**
     * 分页查询操作日志
     * 支持 keyword 搜 userName/target、module 筛选、status 筛选
     */
    PageResult<OperationLogVO> pageLogs(OperationLogPageQuery query);

    /**
     * 记录操作日志（异步）
     * 注意：异步方法必须通过注入的 bean 调用，不能在同类内部直接调用
     */
    void recordLog(OperationLog logEntity);
}
