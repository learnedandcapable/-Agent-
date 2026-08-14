package com.company.agent.system.team.service;

import com.company.agent.system.team.vo.TeamRequest;
import com.company.agent.system.team.vo.TeamVO;

import java.util.List;

/**
 * 团队服务
 */
public interface TeamService {

    /**
     * 查询所有团队（含成员数量）
     */
    List<TeamVO> listAll();

    /**
     * 新建团队
     */
    Long create(TeamRequest request);

    /**
     * 编辑团队
     */
    void update(TeamRequest request);

    /**
     * 删除团队（逻辑删除，并解除团队成员归属）
     */
    void delete(Long id);
}
