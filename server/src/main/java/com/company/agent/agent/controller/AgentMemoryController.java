package com.company.agent.agent.controller;

import com.company.agent.agent.service.AgentMemoryService;
import com.company.agent.agent.vo.AgentMemoryRequest;
import com.company.agent.agent.vo.AgentMemoryVO;
import com.company.agent.common.api.ApiResult;
import com.company.agent.common.util.OperationLogHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * Agent 记忆管理接口
 */
@Slf4j
@RestController
public class AgentMemoryController {

    @Resource
    private AgentMemoryService agentMemoryService;

    @Resource
    private OperationLogHelper operationLogHelper;

    /**
     * 保存记忆（新增或更新）
     */
    @PostMapping("/api/agent/memory")
    public ApiResult<String> save(@RequestBody AgentMemoryRequest request) {
        String id = agentMemoryService.saveMemory(request);
        operationLogHelper.log("Agent记忆", "保存记忆", request.getAgentId());
        return ApiResult.success(id);
    }

    /**
     * 查询记忆列表
     */
    @GetMapping("/api/agent/memory-list")
    public ApiResult<List<AgentMemoryVO>> list(@RequestParam("agentId") String agentId,
                                               @RequestParam(value = "type", required = false) String type) {
        return ApiResult.success(agentMemoryService.listMemories(agentId, type));
    }

    /**
     * 删除记忆
     */
    @DeleteMapping("/api/agent/memory/{id}")
    public ApiResult<Void> delete(@PathVariable("id") String id) {
        agentMemoryService.deleteMemory(id);
        operationLogHelper.log("Agent记忆", "删除记忆", id);
        return ApiResult.success();
    }

    /**
     * 批量删除记忆
     */
    @PostMapping("/api/agent/memory/batch-delete")
    public ApiResult<Void> batchDelete(@RequestBody List<String> ids) {
        agentMemoryService.batchDeleteMemories(ids);
        operationLogHelper.log("Agent记忆", "批量删除记忆", String.valueOf(ids.size()));
        return ApiResult.success();
    }
}
