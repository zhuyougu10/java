package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Date;
import java.util.List;

import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.common.exception.ServiceException;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.HqTodo;
import lzpu.logistics.hq.domain.dto.AddShigoongApprDTO;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqShigoongApprMapper;
import lzpu.logistics.hq.domain.HqShigoongAppr;
import lzpu.logistics.hq.service.IHqShigoongApprService;
import lzpu.logistics.hq.event.RectificationSubmittedEvent;
import org.springframework.context.ApplicationEventPublisher;
import lzpu.logistics.hq.event.ProjectFinishedEvent;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lzpu.logistics.hq.service.IHqProjectsService;

/**
 * 施工审批流程信息Service业务层处理
 *
 * @author lgt
 * @date 2024-11-28
 */
@Service
public class HqShigoongApprServiceImpl extends ServiceImpl<HqShigoongApprMapper, HqShigoongAppr> implements IHqShigoongApprService {

    @Autowired
    private HqShigoongApprMapper hqShigoongApprMapper;
    @Autowired
    private HqProjectsMapper hqProjectsMapper;
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private IHqProjectsService iHqProjectsService;

    /**
     * 查询施工审批流程信息
     *
     * @param id 施工审批流程信息主键
     * @return 施工审批流程信息
     */
    @Override
    public HqShigoongAppr selectHqShigoongApprById(Long id) {
        return hqShigoongApprMapper.selectHqShigoongApprById(id);
    }

    /**
     * 查询施工审批流程信息列表
     *
     * @param hqShigoongAppr 施工审批流程信息
     * @return 施工审批流程信息
     */
    @Override
    public List<HqShigoongAppr> selectHqShigoongApprList(HqShigoongAppr hqShigoongAppr) {
        return hqShigoongApprMapper.selectHqShigoongApprList(hqShigoongAppr);
    }

    /**
     * 新增施工审批流程信息
     *
     * @param dto 施工审批流程信息
     * @return 结果
     */
    @Override
    public HqShigoongAppr insertHqShigoongAppr(AddShigoongApprDTO dto) {
        validatePermissions();
        validateProject(dto.getPjtNumber());

        HqShigoongAppr lastAppr = getExistingShigoongAppr(dto.getPjtNumber());

        HqShigoongAppr newAppr = new HqShigoongAppr();
        BeanUtils.copyProperties(dto, newAppr);

        if (lastAppr != null) {
            newAppr.setCheckRound(lastAppr.getCheckRound() + 1);
        } else {
            newAppr.setCheckRound(1L);
        }

        if (dto.getContent() == null) {
            newAppr.setContent("常规检查");
        }
        newAppr.setFeedback(null);
        newAppr.setOperatorOrg(getOperatorOrg());
        int i = baseMapper.insert(newAppr);
        if (i == 0) {
            throw new RuntimeException("新增失败");
        }

        // 发布领域事件
        eventPublisher.publishEvent(new RectificationSubmittedEvent(this, newAppr));

        return newAppr;
    }

    private void validatePermissions() {
        boolean school = SecurityUtils.hasRole("school");
        boolean supervisor = SecurityUtils.hasRole("supervision");
        if (!school && !supervisor) {
            throw new RuntimeException("权限不足");
        }
    }

    private HqProjects validateProject(String pjtNumber) {
        return hqProjectsMapper.selectHqProjectsList(new HqProjects() {{
                    setPjtNumber(pjtNumber);
                    setStatus(4L);
                }}).stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("项目不存在或不处于此流程"));
    }

    private HqShigoongAppr getExistingShigoongAppr(String pjtNumber) {
        LambdaQueryChainWrapper<HqShigoongAppr> wrapper = lambdaQuery().eq(HqShigoongAppr::getPjtNumber, pjtNumber);
        wrapper.eq(HqShigoongAppr::getOperatorOrg, getOperatorOrg());
        return wrapper.list().stream().reduce((first, second) -> second).orElse(null);
    }

    private Long getOperatorOrg() {
        return SecurityUtils.hasRole("school") ? 0L : 1L;
    }


    /**
     * 修改施工审批流程信息
     *
     * @param hqShigoongAppr 施工审批流程信息
     * @return 结果
     */
    @Override
    public int updateHqShigoongAppr(HqShigoongAppr hqShigoongAppr) {
        return hqShigoongApprMapper.updateHqShigoongAppr(hqShigoongAppr);
    }

    /**
     * 批量删除施工审批流程信息
     *
     * @param ids 需要删除的施工审批流程信息主键
     * @return 结果
     */
    @Override
    public int deleteHqShigoongApprByIds(Long[] ids) {
        return hqShigoongApprMapper.deleteHqShigoongApprByIds(ids);
    }

    /**
     * 删除施工审批流程信息信息
     *
     * @param id 施工审批流程信息主键
     * @return 结果
     */
    @Override
    public int deleteHqShigoongApprById(Long id) {
        return hqShigoongApprMapper.deleteHqShigoongApprById(id);
    }

    @Override
    public HqProjects toBeFinished(String pjtNumber) {
        HqProjects project = hqProjectsMapper.selectOne(new LambdaQueryWrapper<HqProjects>()
                .eq(HqProjects::getPjtNumber, pjtNumber));
        
        if (project == null) {
            throw new ServiceException("项目不存在，项目编号：" + pjtNumber);
        }
        
        project.setStatus(5L);
        hqProjectsMapper.updateById(project);

        // 发布领域事件
        eventPublisher.publishEvent(new ProjectFinishedEvent(this, project));

        return project;
    }
}
