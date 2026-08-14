package com.company.agent.system.log.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.common.api.PageResult;
import com.company.agent.system.log.service.OperationLogService;
import com.company.agent.system.log.vo.OperationLogPageQuery;
import com.company.agent.system.log.vo.OperationLogVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 操作日志接口
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     */
    @GetMapping("/operation-log-list")
    public ApiResult<PageResult<OperationLogVO>> page(@Valid OperationLogPageQuery query) {
        return ApiResult.success(operationLogService.pageLogs(query));
    }
}
