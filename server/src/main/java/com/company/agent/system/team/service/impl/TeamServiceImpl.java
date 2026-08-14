package com.company.agent.system.team.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.system.team.entity.Team;
import com.company.agent.system.team.mapper.TeamMapper;
import com.company.agent.system.team.service.TeamService;
import com.company.agent.system.team.vo.TeamRequest;
import com.company.agent.system.team.vo.TeamVO;
import com.company.agent.system.user.entity.UserInfo;
import com.company.agent.system.user.mapper.UserInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 团队服务实现
 */
@Slf4j
@Service
public class TeamServiceImpl implements TeamService {

    @Resource
    private TeamMapper teamMapper;

    @Resource
    private UserInfoMapper userInfoMapper;

    @Override
    public List<TeamVO> listAll() {
        LambdaQueryWrapper<Team> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Team::getId);
        List<Team> teams = teamMapper.selectList(wrapper);
        if (teams.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        // 统计每个团队成员数量
        List<Long> teamIds = teams.stream().map(Team::getId).collect(Collectors.toList());
        List<Map<String, Object>> counts = userInfoMapper.selectMaps(
                new LambdaQueryWrapper<UserInfo>()
                        .select(UserInfo::getTeamId, UserInfo::getId)
                        .in(UserInfo::getTeamId, teamIds)
                        .groupBy(UserInfo::getTeamId));
        Map<Long, Long> countMap = counts.stream().collect(Collectors.toMap(
                m -> ((Number) m.get("team_id")).longValue(),
                m -> ((Number) m.get("id")).longValue()));
        log.info("查询团队列表 | size={}", teams.size());
        return teams.stream().map(t -> {
            TeamVO vo = toVO(t);
            vo.setMemberCount(countMap.getOrDefault(t.getId(), 0L));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(TeamRequest request) {
        log.info("新建团队 | request={}", request);
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new ServiceException(400, "团队名称不能为空");
        }
        checkNameUnique(request.getName(), null);
        Team team = new Team();
        BeanUtils.copyProperties(request, team);
        teamMapper.insert(team);
        log.info("新建团队成功 | id={}", team.getId());
        return team.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(TeamRequest request) {
        log.info("编辑团队 | id={}", request.getId());
        if (request.getId() == null) {
            throw new ServiceException(400, "团队ID不能为空");
        }
        Team exists = teamMapper.selectById(request.getId());
        if (exists == null) {
            throw new ServiceException(404, "团队不存在");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new ServiceException(400, "团队名称不能为空");
        }
        checkNameUnique(request.getName(), request.getId());
        Team update = new Team();
        update.setId(request.getId());
        update.setName(request.getName());
        update.setDescription(request.getDescription());
        teamMapper.updateById(update);
        log.info("编辑团队成功 | id={}", request.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除团队 | id={}", id);
        Team exists = teamMapper.selectById(id);
        if (exists == null) {
            throw new ServiceException(404, "团队不存在");
        }
        teamMapper.deleteById(id);
        // 解除团队成员归属
        LambdaUpdateWrapper<UserInfo> userWrapper = new LambdaUpdateWrapper<>();
        userWrapper.eq(UserInfo::getTeamId, id).set(UserInfo::getTeamId, null);
        userInfoMapper.update(null, userWrapper);
        log.info("删除团队成功 | id={}", id);
    }

    /**
     * 团队名称唯一性校验（编辑时排除自身）
     */
    private void checkNameUnique(String name, Long excludeId) {
        LambdaQueryWrapper<Team> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Team::getName, name);
        if (excludeId != null) {
            wrapper.ne(Team::getId, excludeId);
        }
        Long count = teamMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new ServiceException(400, "团队名称已存在");
        }
    }

    private TeamVO toVO(Team team) {
        TeamVO vo = new TeamVO();
        BeanUtils.copyProperties(team, vo);
        return vo;
    }
}
