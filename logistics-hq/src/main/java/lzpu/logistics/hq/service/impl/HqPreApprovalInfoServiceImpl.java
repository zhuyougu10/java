package lzpu.logistics.hq.service.impl;

import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.HqCountersign;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.PreApprovalInfoDTO;
import lzpu.logistics.hq.mapper.HqCountersignMapper;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqPreApprovalInfoMapper;
import lzpu.logistics.hq.domain.HqPreApprovalInfo;
import lzpu.logistics.hq.service.IHqPreApprovalInfoService;
import org.springframework.transaction.annotation.Transactional;
import lzpu.logistics.hq.event.PreApprovalCompletedEvent;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;

/**
 * 事前审批信息Service业务层处理
 *
 * @author lgt
 * @date 2024-11-26
 */
@Service
public class HqPreApprovalInfoServiceImpl implements IHqPreApprovalInfoService {
    @Autowired
    private HqPreApprovalInfoMapper hqPreApprovalInfoMapper;

    @Autowired
    private HqProjectsMapper projectsMapper;
    @Autowired
    private HqCountersignMapper hqCountersignMapper;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    public HqPreApprovalInfo selectOneByPjtNumber(String pjtNumber) {
        return hqPreApprovalInfoMapper.selectOneByPjtNumber(pjtNumber);
    }

    @Override
    @Transactional
    public HqPreApprovalInfo preApproval(PreApprovalInfoDTO dto) {

        validateSubmitStatus(dto.getSubmit());
        if (dto.verifySubmission()) {
            throw new RuntimeException("请先完成事前审批");
        }

        HqProjects hqProjects = getProjectForApproval(dto.getPjtNumber());
        HqPreApprovalInfo info = hqPreApprovalInfoMapper.selectOneByPjtNumber(dto.getPjtNumber());
        updateProjectStatus(hqProjects, dto.getSubmit(), dto.getPjtPrice());
        BeanUtils.copyBeanProp(info, dto);
        int i = hqPreApprovalInfoMapper.updateHqPreApprovalInfo(info);
        if (i == 0) {
            throw new RuntimeException("更新事前审批信息失败");
        }

        // 发布领域事件
        eventPublisher.publishEvent(new PreApprovalCompletedEvent(this, info));

        return info;
    }

    /**
     * 验证提交状态是否合法。
     *
     * @param submit 提交状态
     */
    private void validateSubmitStatus(Long submit) {
        if (submit == null || submit < -1 || submit > 1) {
            throw new IllegalArgumentException("提交状态错误");
        }
    }

    /**
     * 获取符合审批条件的项目。
     *
     * @param pjtNumber 项目编号
     * @return 符合条件的项目
     */
    private HqProjects getProjectForApproval(String pjtNumber) {
        return projectsMapper.selectHqProjectsList(new HqProjects() {
                    {
                        setPjtNumber(pjtNumber);
                        setStatus(2L);
                    }
                }).stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("项目不存在或者不处于此流程"));
    }

    /**
     * 更新项目状态。
     *
     * @param hqProjects 项目实体
     * @param submit     提交状态
     * @param pjtPrice
     */
    private void updateProjectStatus(HqProjects hqProjects, Long submit, BigDecimal pjtPrice) {
        if (submit == -1) {
            hqProjects.setStatus(-1L);
        } else if (submit == 1) {
            hqProjects.setStatus(3L);
            hqProjects.setActualCost(pjtPrice);
            hqProjects.setUnpaid(pjtPrice);
            hqCountersignMapper.insert(new HqCountersign() {{
                setPjtNumber(hqProjects.getPjtNumber());
                setProcessStatus(1L);
                setOperatorOrg(0L);
                setApprovalUserId(hqProjects.getPrincipalId());
            }});
        }
        projectsMapper.updateHqProjects(hqProjects);
    }

}
