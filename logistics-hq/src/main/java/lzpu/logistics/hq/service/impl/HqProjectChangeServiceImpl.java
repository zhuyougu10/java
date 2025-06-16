package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lzpu.logistics.common.utils.DateUtils;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.hq.domain.HqProjectChange;
import lzpu.logistics.hq.domain.dto.AuditDto;
import lzpu.logistics.hq.domain.dto.HqProjectChangeDto;
import lzpu.logistics.hq.event.ProjectChangeAuditedEvent;
import lzpu.logistics.hq.event.ProjectChangeRequestedEvent;
import lzpu.logistics.hq.mapper.HqProjectChangeMapper;
import lzpu.logistics.hq.service.IHqProjectChangeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 项目变更Service业务层处理
 *
 * @author gpt
 * @date 2024-07-26
 */
@Service
public class HqProjectChangeServiceImpl implements IHqProjectChangeService {

    @Autowired
    private HqProjectChangeMapper hqProjectChangeMapper;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    public HqProjectChange insertHqProjectChange(HqProjectChangeDto projectChangeDto) {
        HqProjectChange projectChange = new HqProjectChange();
        BeanUtils.copyProperties(projectChangeDto, projectChange);
        projectChange.setStatus("0"); // 0: 待审核
        projectChange.setCreateBy(SecurityUtils.getUsername());
        projectChange.setCreateTime(DateUtils.getNowDate());
        hqProjectChangeMapper.insert(projectChange);
        
        eventPublisher.publishEvent(new ProjectChangeRequestedEvent(this, projectChange));
        
        return projectChange;
    }

    @Override
    public List<HqProjectChange> selectHqProjectChangeListByProjectId(Long projectId) {
        return hqProjectChangeMapper.selectList(new LambdaQueryWrapper<HqProjectChange>()
                .eq(HqProjectChange::getProjectId, projectId)
                .orderByDesc(HqProjectChange::getCreateTime));
    }

    @Override
    public int auditProjectChange(Long changeId, AuditDto auditDto) {
        HqProjectChange projectChange = hqProjectChangeMapper.selectById(changeId);
        projectChange.setStatus(auditDto.getStatus());
        projectChange.setRemark(auditDto.getRemark());
        projectChange.setUpdateBy(SecurityUtils.getUsername());
        projectChange.setUpdateTime(DateUtils.getNowDate());
        int rows = hqProjectChangeMapper.updateById(projectChange);
        
        eventPublisher.publishEvent(new ProjectChangeAuditedEvent(this, projectChange));
        
        return rows;
    }
} 