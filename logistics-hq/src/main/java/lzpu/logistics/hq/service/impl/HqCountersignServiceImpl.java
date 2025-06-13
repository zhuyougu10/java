package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

import lzpu.logistics.common.core.redis.RedisCache;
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
    private RedisCache redisCache;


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
            String cacheKey = "project:countersign:principal:" + pjtNumber;
            countersign.setSchoolNotified(redisCache.getCacheObject(cacheKey) != null);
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

        validateProjectPrincipal(projects, startDTO.getPjtNumber());

        updateSupervisorInfoIfNeeded(projects, startDTO);

        Long userId = SecurityUtils.getUserId();
        String cacheKey = resolveCacheKey(userId, startDTO.getPjtNumber(), projects);

        if (isProjectPrincipal(projects)) {
            if (isPackageProject(projects)) {
                projects.setStatus(5L);
                if (updateProjectStatus(projects) > 0) {
                    int i = updateCountersign(countersign);
                    if (i == 0) {
                        throw new RuntimeException("操作失败");
                    }
                    return countersign;
                }
            }
            countersign.setOperatorOrg(1L);
        }

        cacheUserRole(cacheKey, userId);

        if (isCountersignComplete(startDTO.getPjtNumber())) {
            countersign.setProcessStatus(3L);
            projects.setStatus(4L);
            hqProjectsMapper.updateHqProjects(projects);
        }

        int i = updateCountersign(countersign);
        if (i == 0) {
            throw new RuntimeException("操作失败");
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

    private String resolveCacheKey(Long userId, String projectNumber, HqProjects projects) {
        if (userId.equals(projects.getPrincipalId())) {
            return "project:countersign:principal:" + projectNumber;
        } else if (userId.equals(projects.getConManagerId())) {
            return "project:countersign:conManager:" + projectNumber;
        }
        return null;
    }

    private boolean isCountersignComplete(String projectNumber) {
        return redisCache.getCacheObject("project:countersign:principal:" + projectNumber) != null
                && redisCache.getCacheObject("project:countersign:conManager:" + projectNumber) != null;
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
     * 验证当前用户是否为项目主体。
     */
    private void validateProjectPrincipal(HqProjects projects, String pjtNumber) {
        if (!projects.getPrincipalId().equals(SecurityUtils.getUserId())
                && redisCache.getCacheObject("project:countersign:principal:" + pjtNumber) == null) {
            throw new RuntimeException("请等待项目管理员发送开工通知");
        }
    }

    /**
     * 如果未设置，则更新主管信息。
     */
    private void updateSupervisorInfoIfNeeded(HqProjects projects, StartDTO startDTO) {
        if (projects.getSupervisorUserId() == null || projects.getSupervisorId() == null) {
            projects.setSupervisorUserId(startDTO.getSupervisorUserId());
            projects.setSupervisorId(startDTO.getSupervisorId());
            hqProjectsMapper.updateHqProjects(projects);
        }
    }

    /**
     * 检查当前用户是否为项目主体。
     */
    private boolean isProjectPrincipal(HqProjects projects) {
        return SecurityUtils.getUserId().equals(projects.getPrincipalId());
    }

    /**
     * 检查项目是否为包项目。
     */
    private boolean isPackageProject(HqProjects projects) {
        return projects.getIsPkgPjt() == 1 && projects.getFatherPjtId() != null;
    }

    /**
     * 更新项目状态。
     */
    private int updateProjectStatus(HqProjects projects) {
        return hqProjectsMapper.updateHqProjects(projects);
    }

    /**
     * 更新会签信息。
     */
    private int updateCountersign(HqCountersign countersign) {
        return baseMapper.updateById(countersign);
    }

    /**
     * 缓存用户角色信息。
     */
    private void cacheUserRole(String cacheKey, Long userId) {
        if (cacheKey != null) {
            redisCache.setCacheObject(cacheKey, userId);
        }
    }

    private static String[] getNullPropertyNames(Object source) {
        final org.springframework.beans.BeanWrapper src = new org.springframework.beans.BeanWrapperImpl(source);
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
