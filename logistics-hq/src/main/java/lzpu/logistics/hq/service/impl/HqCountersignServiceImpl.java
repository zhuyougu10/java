package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.time.LocalDateTime;
import java.util.List;

import lombok.var;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.SignDTO;
import lzpu.logistics.hq.domain.dto.StartDTO;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqCountersignMapper;
import lzpu.logistics.hq.domain.HqCountersign;
import lzpu.logistics.hq.service.IHqCountersignService;
import org.springframework.transaction.annotation.Transactional;
import lzpu.logistics.hq.event.ContractStartedEvent;
import lzpu.logistics.hq.service.IHqProjectsService;
import org.springframework.context.ApplicationEventPublisher;


/**
 * 合同会签信息Service业务层处理
 *
 * @author lgt
 * @date 2024-11-26
 */
@Service
public class HqCountersignServiceImpl extends ServiceImpl<HqCountersignMapper, HqCountersign> implements IHqCountersignService {
    @Autowired
    private HqCountersignMapper hqCountersignMapper;
    @Autowired
    private HqProjectsMapper hqProjectsMapper;
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private IHqProjectsService projectsService;



    /**
     * 查询合同会签信息
     *
     * @param id 合同会签信息主键
     * @return 合同会签信息
     */
    @Override
    public HqCountersign selectHqCountersignById(Long id) {
        return hqCountersignMapper.selectHqCountersignById(id);
    }

    /**
     * 查询合同会签信息列表
     *
     * @param hqCountersign 合同会签信息
     * @return 合同会签信息
     */
    @Override
    public List<HqCountersign> selectHqCountersignList(HqCountersign hqCountersign) {
        HqProjects projects = getProjects(hqCountersign.getPjtNumber());
        List<HqCountersign> hqCountersigns = hqCountersignMapper.selectHqCountersignList(hqCountersign);
        if (projects.getSupervisorUserId() != null && projects.getSupervisorId() != null)
            hqCountersigns.forEach(countersign -> {
                countersign.setSupervisorUserName(projects.getSupervisorUser().getUserName());
                countersign.setSupervisorName(projects.getSupervisor().getUnitName());
            });
        return hqCountersigns;
    }

    @Override
    public HqCountersign selectHqCountersignByPjtNumber(String pjtNumber) {
        LambdaQueryWrapper<HqCountersign> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HqCountersign::getPjtNumber, pjtNumber);
        HqCountersign countersign = hqCountersignMapper.selectOne(queryWrapper);

        // 如果 countersign 不为空，则可以设置 supervisorName 和 supervisorUserName
        if (countersign != null) {
            //根据 pjtNumber 查 HqProjects
            List<HqProjects> hqProjects = hqProjectsMapper.selectHqProjectsList(new HqProjects() {{
                setPjtNumber(pjtNumber);
            }});
            if (!hqProjects.isEmpty()) {
            HqProjects hqProject = hqProjects.get(0);
            if (hqProject != null) {
                    if (hqProject.getSupervisor() != null) {
                countersign.setSupervisorName(hqProject.getSupervisor().getUnitName());
                    }
                    if (hqProject.getSupervisorUser() != null) {
                countersign.setSupervisorUserName(hqProject.getSupervisorUser().getUserName());
                    }
                    if (hqProject.getContractAmount() != null) {
                        countersign.setContractAmount(hqProject.getContractAmount().doubleValue());
                    }
                }
            }
            // 检查学校方是否已发送开工通知
            countersign.setPrincipalNotified(countersign.getPrincipalSignedAt() != null);
        }
        return countersign;
    }


    @Override
    @Transactional
    public int parallel(SignDTO signDTO) {
        // 1. 查找或创建 HqCountersign 记录
        HqCountersign countersign = getOne(new LambdaQueryWrapper<HqCountersign>().eq(HqCountersign::getPjtNumber, signDTO.getPjtNumber()));
        if (countersign == null) {
            countersign = new HqCountersign();
            countersign.setPjtNumber(signDTO.getPjtNumber());
            countersign.setProcessStatus(0L); // 初始状态
        }

        // 2. 将 DTO 中的非空属性复制到实体中
        String[] nullPropertyNames = getNullPropertyNames(signDTO);
        BeanUtils.copyProperties(signDTO, countersign, nullPropertyNames);

        // 3. 根据提交的字段更新流程状态和关联的项目信息
        if (signDTO.getCountersignUrl() != null) {
            countersign.setProcessStatus(1L); // 状态：完成会签单
        }

        if (signDTO.getContractUrl() != null) {
            countersign.setProcessStatus(2L); // 状态：完成合同签订
            if (signDTO.getContractAmount() != null) {
                HqProjects project = getProjects(signDTO.getPjtNumber());
                project.setContractAmount(signDTO.getContractAmount());
                hqProjectsMapper.updateHqProjects(project);
            }
        }

        if (signDTO.getSupervisorId() != null && signDTO.getSupervisorUserId() != null) {
            // 第3步完成，只更新项目信息，不改变会签状态
            HqProjects project = getProjects(signDTO.getPjtNumber());
            project.setSupervisorId(signDTO.getSupervisorId());
            project.setSupervisorUserId(signDTO.getSupervisorUserId());
            hqProjectsMapper.updateHqProjects(project);
        }

        // 4. 保存或更新 HqCountersign 记录
        return saveOrUpdate(countersign) ? 1 : 0;
    }

    @Override
    @Transactional
    public HqCountersign start(StartDTO startDTO) {
        HqProjects projects = getProjects(startDTO.getPjtNumber());
        HqCountersign countersign = validateCountersign(startDTO.getPjtNumber());

        // 在返回前，确保 contractAmount 有值
        if (countersign.getContractAmount() == null && projects.getContractAmount() != null) {
            countersign.setContractAmount(projects.getContractAmount().doubleValue());
        }

        updateSupervisorInfoIfNeeded(projects, startDTO);

        Long userId = SecurityUtils.getUserId();

        if (isProjectPrincipal(projects, userId)) {
            // 如果是校方负责人
            countersign.setPrincipalSignedAt(LocalDateTime.now());
            countersign.setOperatorOrg(1L); // 标记为校方操作
            // 对于打包项目，校方确认即开工
            /*if (isPackageProject(projects)) {
                projects.setStatus(5L); // 直接进入施工阶段
                updateProjectStatus(projects);
                updateCountersign(countersign);
                return countersign;
            }*/
        } else if (isConstructionManager(projects, userId)) {
            // 如果是施工方负责人，需要校验校方是否已确认
            validateConManagerCanProceed(countersign);
            countersign.setConManagerSignedAt(LocalDateTime.now());
        } else {
            throw new RuntimeException("当前用户无权执行此操作");
        }

        // 检查双方是否都已确认
        if (isCountersignComplete(countersign)) {
            countersign.setProcessStatus(3L); // 流程状态: 施工
            projects.setStatus(4L); // 项目状态: 施工
            hqProjectsMapper.updateHqProjects(projects);
        }

        if (!updateById(countersign)) {
            throw new RuntimeException("更新会签状态失败");
        }

        // 发布领域事件，通知待办等
        HqProjects project = hqProjectsMapper.selectOne(new LambdaQueryWrapper<HqProjects>()
                .eq(HqProjects::getPjtNumber, startDTO.getPjtNumber()).last("limit 1"));

        if (project != null) {
            eventPublisher.publishEvent(new ContractStartedEvent(this, countersign, project));
        }

        return countersign;
    }

    private HqProjects getProjects(String pjtNumber) {
        List<HqProjects> hqProjects = hqProjectsMapper.selectHqProjectsList(new HqProjects() {{
            setPjtNumber(pjtNumber);
            setStatus(3L);
        }});
        return hqProjects.stream().findFirst().orElseThrow(() -> new RuntimeException("项目不存在或不处于此流程"));
    }

    private boolean isCountersignComplete(HqCountersign countersign) {
        return countersign.getPrincipalSignedAt() != null && countersign.getConManagerSignedAt() != null;
    }

    /**
     * 验证会签信息.
     */
    private HqCountersign validateCountersign(String pjtNumber) {
        HqCountersign countersign = getOne(new LambdaQueryWrapper<HqCountersign>()
                .eq(HqCountersign::getPjtNumber, pjtNumber)
                .eq(HqCountersign::getProcessStatus, 2L)
                .isNotNull(HqCountersign::getContractUrl));
        if (countersign == null) {
            throw new RuntimeException("请先完成合同签订");
        }
        return countersign;
    }

    /**
     * 验证施工方是否可以进行开工操作（必须在校方操作之后）
     */
    private void validateConManagerCanProceed(HqCountersign countersign) {
        if (countersign.getPrincipalSignedAt() == null) {
            throw new RuntimeException("请等待项目管理员发送开工通知");
        }
    }


    private void updateSupervisorInfoIfNeeded(HqProjects projects, StartDTO startDTO) {
        if (startDTO.getSupervisorId() != null && startDTO.getSupervisorUserId() != null && projects.getSupervisorId() == null) {
            projects.setSupervisorId(startDTO.getSupervisorId());
            projects.setSupervisorUserId(startDTO.getSupervisorUserId());
            updateProjectStatus(projects);
        }
    }

    private boolean isProjectPrincipal(HqProjects projects, Long userId) {
        return userId.equals(projects.getPrincipalId());
    }

    private boolean isConstructionManager(HqProjects projects, Long userId) {
        return userId.equals(projects.getConManagerId());
    }

    /*private boolean isPackageProject(HqProjects projects) {
        // 假设项目类型ID为1表示"打包项目"
        return projects.getProjectTypeId() != null && projects.getProjectTypeId() == 1;
    }*/

    private int updateProjectStatus(HqProjects projects) {
        return hqProjectsMapper.updateHqProjects(projects);
    }

    private int updateCountersign(HqCountersign countersign) {
        return hqCountersignMapper.updateHqCountersign(countersign);
    }

    private static String[] getNullPropertyNames(Object source) {
        final var src = new org.springframework.beans.BeanWrapperImpl(source);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();
        java.util.Set<String> emptyNames = new java.util.HashSet<>();
        for (java.beans.PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) emptyNames.add(pd.getName());
        }
        String[] result = new String[emptyNames.size()];
        return emptyNames.toArray(result);
    }
}
