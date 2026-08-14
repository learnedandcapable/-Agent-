package com.company.agent.system.log.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.agent.common.api.PageResult;
import com.company.agent.system.log.entity.OperationLog;
import com.company.agent.system.log.mapper.OperationLogMapper;
import com.company.agent.system.log.vo.OperationLogPageQuery;
import com.company.agent.system.log.vo.OperationLogVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 操作日志服务实现
 * 异步方法 recordLog 通过 logExecutor 线程池执行
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    @Override
    public PageResult<OperationLogVO> pageLogs(OperationLogPageQuery query) {
        log.info("分页查询操作日志 | query={}", query);
        int page = query.getPage() == null ? 1 : query.getPage();
        int pageSize = query.getPageSize() == null ? 20 : query.getPageSize();

        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword();
            wrapper.and(w -> w.like(OperationLog::getUserName, kw)
                    .or().like(OperationLog::getTarget, kw));
        }
        if (StringUtils.hasText(query.getModule())) {
            wrapper.eq(OperationLog::getModule, query.getModule());
        }
        if (StringUtils.hasText(query.getStatus())) {
            wrapper.eq(OperationLog::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);

        Page<OperationLog> pageResult = operationLogMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<OperationLogVO> voList = pageResult.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        log.info("分页查询操作日志完成 | total={}", pageResult.getTotal());
        return new PageResult<>(voList, pageResult.getTotal(), page, pageSize);
    }

    /**
     * 异步记录操作日志
     * 使用 logExecutor 线程池，避免阻塞业务线程
     */
    @Async("logExecutor")
    @Override
    public void recordLog(OperationLog logEntity) {
        try {
            operationLogMapper.insert(logEntity);
            log.info("操作日志记录成功 | module={} | action={} | target={}",
                    logEntity.getModule(), logEntity.getAction(), logEntity.getTarget());
        } catch (Exception e) {
            // 日志记录失败不影响主流程
            log.error("操作日志记录失败 | module={} | action={} | target={}",
                    logEntity.getModule(), logEntity.getAction(), logEntity.getTarget(), e);
        }
    }

    /**
     * 实体转 VO
     */
    private OperationLogVO toVO(OperationLog entity) {
        OperationLogVO vo = new OperationLogVO();
        vo.setId(String.valueOf(entity.getId()));
        vo.setUserId(entity.getUserId() == null ? null : String.valueOf(entity.getUserId()));
        vo.setUserName(entity.getUserName());
        vo.setModule(entity.getModule());
        vo.setAction(entity.getAction());
        vo.setTarget(entity.getTarget());
        vo.setIp(entity.getIp());
        vo.setStatus(entity.getStatus());
        vo.setDetail(entity.getDetail());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}
