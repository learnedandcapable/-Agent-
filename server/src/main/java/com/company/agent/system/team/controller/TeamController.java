package com.company.agent.system.team.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.common.util.OperationLogHelper;
import com.company.agent.system.team.service.TeamService;
import com.company.agent.system.team.vo.TeamRequest;
import com.company.agent.system.team.vo.TeamVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 团队控制器
 */
@Slf4j
@RestController
@RequestMapping("/api")
public class TeamController {

    @Resource
    private TeamService teamService;

    @Resource
    private OperationLogHelper operationLogHelper;

    /**
     * 团队列表
     */
    @GetMapping("/team-list")
    public ApiResult<List<TeamVO>> list() {
        List<TeamVO> list = teamService.listAll();
        return ApiResult.success(list);
    }

    /**
     * 新建团队
     */
    @PostMapping("/team")
    public ApiResult<Long> create(@RequestBody TeamRequest request) {
        Long id = teamService.create(request);
        operationLogHelper.log("团队管理", "新建", request.getName());
        return ApiResult.success(id);
    }

    /**
     * 编辑团队
     */
    @PutMapping("/team")
    public ApiResult<Void> update(@RequestBody TeamRequest request) {
        teamService.update(request);
        operationLogHelper.log("团队管理", "编辑", request.getName());
        return ApiResult.success();
    }

    /**
     * 删除团队
     */
    @DeleteMapping("/team/{id}")
    public ApiResult<Void> delete(@PathVariable("id") Long id) {
        teamService.delete(id);
        operationLogHelper.log("团队管理", "删除", String.valueOf(id));
        return ApiResult.success();
    }
}
