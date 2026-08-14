package com.company.agent.agent.controller;

import com.company.agent.agent.service.AgentService;
import com.company.agent.agent.service.AgentChatService;
import com.company.agent.agent.service.AgentWorkflowService;
import com.company.agent.agent.vo.AgentChatRequest;
import com.company.agent.agent.vo.AgentChatVO;
import com.company.agent.agent.vo.AgentPageQuery;
import com.company.agent.agent.vo.AgentRequest;
import com.company.agent.agent.vo.AgentTemplateVO;
import com.company.agent.agent.vo.AgentVersionCompareVO;
import com.company.agent.agent.vo.AgentVersionRollbackRequest;
import com.company.agent.agent.vo.AgentVersionSaveRequest;
import com.company.agent.agent.vo.AgentVersionVO;
import com.company.agent.agent.vo.AgentVO;
import com.company.agent.agent.vo.WorkflowDebugRequest;
import com.company.agent.agent.vo.WorkflowDebugTraceVO;
import com.company.agent.agent.vo.WorkflowSaveRequest;
import com.company.agent.common.api.ApiResult;
import com.company.agent.common.api.PageResult;
import com.company.agent.common.util.OperationLogHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * Agent 控制器
 */
@Slf4j
@RestController
public class AgentController {

    @Resource
    private AgentService agentService;

    @Resource
    private OperationLogHelper operationLogHelper;

    @GetMapping("/api/agent-list")
    public ApiResult<PageResult<AgentVO>> list(AgentPageQuery query) {
        return ApiResult.success(agentService.pageAgents(query));
    }

    @GetMapping("/api/agent/template-list")
    public ApiResult<List<AgentTemplateVO>> templateList() {
        return ApiResult.success(agentService.listTemplates());
    }

    @GetMapping("/api/agent")
    public ApiResult<AgentVO> detail(@RequestParam("id") String id) {
        return ApiResult.success(agentService.getAgentDetail(id));
    }

    @PostMapping("/api/agent")
    public ApiResult<String> create(@RequestBody AgentRequest request) {
        String id = agentService.createAgent(request);
        operationLogHelper.log("Agent管理", "新建", request.getName());
        return ApiResult.success(id);
    }

    @PutMapping("/api/agent")
    public ApiResult<Void> update(@RequestBody AgentRequest request) {
        agentService.updateAgent(request);
        operationLogHelper.log("Agent管理", "编辑", request.getName());
        return ApiResult.success();
    }

    @DeleteMapping("/api/agent/{id}")
    public ApiResult<Void> delete(@PathVariable("id") String id) {
        agentService.deleteAgent(id);
        operationLogHelper.log("Agent管理", "删除", id);
        return ApiResult.success();
    }

    @PostMapping("/api/agent/publish/{id}")
    public ApiResult<Void> publish(@PathVariable("id") String id) {
        agentService.publishAgent(id);
        operationLogHelper.log("Agent管理", "发布", id);
        return ApiResult.success();
    }

    @PostMapping("/api/agent/offline/{id}")
    public ApiResult<Void> offline(@PathVariable("id") String id) {
        agentService.offlineAgent(id);
        operationLogHelper.log("Agent管理", "下线", id);
        return ApiResult.success();
    }

    @PostMapping("/api/agent/test/{id}")
    public ApiResult<Void> test(@PathVariable("id") String id) {
        agentService.testAgent(id);
        operationLogHelper.log("Agent管理", "测试", id);
        return ApiResult.success();
    }

    @GetMapping("/api/agent/version-list")
    public ApiResult<List<AgentVersionVO>> versionList(@RequestParam("agentId") String agentId) {
        return ApiResult.success(agentService.listVersions(agentId));
    }

    @PostMapping("/api/agent/version/save")
    public ApiResult<Void> saveVersion(@RequestBody AgentVersionSaveRequest request) {
        agentService.saveVersion(request);
        operationLogHelper.log("Agent管理", "保存版本", request.getVersion());
        return ApiResult.success();
    }

    @PostMapping("/api/agent/version/rollback")
    public ApiResult<Void> rollbackVersion(@RequestBody AgentVersionRollbackRequest request) {
        agentService.rollbackVersion(request);
        operationLogHelper.log("Agent管理", "回滚版本", request.getVersionId());
        return ApiResult.success();
    }

    @GetMapping("/api/agent/version/compare")
    public ApiResult<AgentVersionCompareVO> compareVersions(
            @RequestParam("baseId") String baseId,
            @RequestParam("targetId") String targetId) {
        return ApiResult.success(agentService.compareVersions(baseId, targetId));
    }

    // ==================== 工作流 ====================

    @Resource
    private AgentWorkflowService agentWorkflowService;

    @PostMapping("/api/agent/workflow/save")
    public ApiResult<Void> saveWorkflow(@RequestBody WorkflowSaveRequest request) {
        agentWorkflowService.saveWorkflow(request);
        operationLogHelper.log("Agent管理", "保存工作流", request.getAgentId());
        return ApiResult.success();
    }

    @GetMapping("/api/agent/workflow/get")
    public ApiResult<WorkflowSaveRequest> getWorkflow(@RequestParam("agentId") String agentId) {
        return ApiResult.success(agentWorkflowService.getWorkflow(agentId));
    }

    @PostMapping("/api/agent/workflow/debug")
    public ApiResult<List<WorkflowDebugTraceVO>> debugWorkflow(@RequestBody WorkflowDebugRequest request) {
        return ApiResult.success(agentWorkflowService.debugWorkflow(request));
    }

    // ==================== 对话调试 ====================

    @Resource
    private AgentChatService agentChatService;

    @PostMapping("/api/agent/debug/chat")
    public ApiResult<AgentChatVO> chat(@RequestBody AgentChatRequest request) {
        return ApiResult.success(agentChatService.chat(request));
    }
}
