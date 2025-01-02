package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.HqUnits;
import lzpu.logistics.hq.domain.dto.SignDTO;
import lzpu.logistics.hq.domain.dto.StartDTO;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import lzpu.logistics.hq.mapper.HqUnitsMapper;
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
            HqProjects hqProject = hqProjects.get(0);
//            LambdaQueryWrapper<HqProjects> projectsQueryWrapper = new LambdaQueryWrapper<>();
//            projectsQueryWrapper.eq(HqProjects::getPjtNumber, pjtNumber);
//            HqProjects hqProject = hqProjectsMapper.selectOne(projectsQueryWrapper);
            if (hqProject != null) {
                countersign.setSupervisorName(hqProject.getSupervisor().getUnitName());
                countersign.setSupervisorUserName(hqProject.getSupervisorUser().getUserName());
            }
        }
        return countersign;
    }


    @Override
    public int parallel(SignDTO signDTO) {
        HqCountersign countersign = getOne(new LambdaQueryWrapper<HqCountersign>().eq(HqCountersign::getPjtNumber, signDTO.getPjtNumber()));
        if (countersign != null && countersign.getProcessStatus() == 1L && signDTO.getCountersignUrl() != null) {
            countersign.setProcessStatus(2L);
        }
        BeanUtils.copyBeanProp(countersign, signDTO);
        return baseMapper.updateById(countersign);
    }

    @Override
    @Transactional
    public int start(StartDTO startDTO) {
        HqProjects projects = getProjects(startDTO.getPjtNumber());

        // 查询会签信息，校验合同签订状态
        HqCountersign countersign = getOne(new LambdaQueryWrapper<HqCountersign>()
                .eq(HqCountersign::getPjtNumber, startDTO.getPjtNumber())
                .eq(HqCountersign::getProcessStatus, 2L)
                .isNotNull(HqCountersign::getContractUrl));
        if (countersign == null) {
            throw new RuntimeException("请先完成合同签订");
        }

        if (!projects.getPrincipalId().equals(SecurityUtils.getUserId())
                && redisCache.getCacheObject("countersign:principal:" + startDTO.getPjtNumber()) == null) {
            throw new RuntimeException("请等待项目管理员发送开工通知");
        }

        // 如果项目中监督员信息未设置，则进行设置
        if (projects.getSupervisorUserId() == null || projects.getSupervisorId() == null) {
            projects.setSupervisorUserId(startDTO.getSupervisorUserId());
            projects.setSupervisorId(startDTO.getSupervisorId());
            hqProjectsMapper.updateHqProjects(projects);
        }

        // 获取当前用户ID
        Long userId = SecurityUtils.getUserId();
        String cacheKey = resolveCacheKey(userId, startDTO.getPjtNumber(), projects);

        if (SecurityUtils.getUserId().equals(projects.getPrincipalId())) {
            if (projects.getIsPkgPjt() == 1 && projects.getFatherPjtId() != null) {
                projects.setStatus(5L);
                int i = hqProjectsMapper.updateHqProjects(projects);
                if (i > 0) {
                    return baseMapper.updateById(countersign);
                }
            }
            countersign.setOperatorOrg(1L);
        }

        if (cacheKey != null) {
            redisCache.setCacheObject(cacheKey, userId);
        }

        // 校验所有角色是否已经完成会签
        if (isCountersignComplete(startDTO.getPjtNumber())) {
            countersign.setProcessStatus(3L);
            projects.setStatus(4L);
            hqProjectsMapper.updateHqProjects(projects);
        }

        // 更新会签记录
        return baseMapper.updateById(countersign);
    }

    private HqProjects getProjects(String pjtNumber) {
        // 查询项目，校验项目是否存在以及状态是否合法
        List<HqProjects> hqProjects = hqProjectsMapper.selectHqProjectsList(new HqProjects() {{
            setPjtNumber(pjtNumber);
            setStatus(3L);
        }});
        return hqProjects.stream().findFirst().orElseThrow(() -> new RuntimeException("项目不存在或不处于此流程"));
    }

    /**
     * 根据用户角色解析缓存键
     */
    private String resolveCacheKey(Long userId, String projectNumber, HqProjects projects) {
        if (userId.equals(projects.getPrincipalId())) {
            return "countersign:principal:" + projectNumber;
        } else if (userId.equals(projects.getConManagerId())) {
            return "countersign:conManager:" + projectNumber;
        }
        return null;
    }

    /**
     * 校验是否完成会签
     */
    private boolean isCountersignComplete(String projectNumber) {
        return redisCache.getCacheObject("countersign:principal:" + projectNumber) != null
                && redisCache.getCacheObject("countersign:conManager:" + projectNumber) != null;
    }

}
