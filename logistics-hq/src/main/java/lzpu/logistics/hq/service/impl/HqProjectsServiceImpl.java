package lzpu.logistics.hq.service.impl;

import java.util.List;

import lzpu.logistics.common.utils.DateUtils;
import lzpu.logistics.common.utils.PageUtils;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.domain.dto.AddProjectsDTO;
import lzpu.logistics.hq.mapper.HqPrepBudgetProcessMapper;
import lzpu.logistics.hq.service.IHqPrepBudgetProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.service.IHqProjectsService;

/**
 * 项目信息Service业务层处理
 *
 * @author lgt
 * @date 2024-11-20
 */
@Service
public class HqProjectsServiceImpl implements IHqProjectsService {
    @Autowired
    private HqProjectsMapper hqProjectsMapper;
    @Autowired
    private IHqPrepBudgetProcessService hqPrepBudgetProcessService;

    @Autowired
    HqPrepBudgetProcessMapper hqPrepBudgetProcessMapper;


    /**
     * 查询项目信息
     *
     * @param id 项目信息主键
     * @return 项目信息
     */
    @Override
    public HqProjects selectHqProjectsById(Long id) {
        // todo 规范链表查询
        HqProjects hqProjects = hqProjectsMapper.selectHqProjectsById(id);
        HqPrepBudgetProcess hqPrepBudgetProcess = hqPrepBudgetProcessService.selectAllByPjtNumber(hqProjects.getPjtNumber());
        if (hqPrepBudgetProcess != null) hqProjects.setNextUserId(hqPrepBudgetProcess.getNextUserId());
        return hqProjects;
    }

    /**
     * 查询项目信息列表
     *
     * @param hqProjects 项目信息
     * @return 项目信息
     */
    @Override
    public List<HqProjects> selectHqProjectsList(HqProjects hqProjects) {
        if (SecurityUtils.hasRole("construction")) {
            hqProjects.setConManagerId(SecurityUtils.getUserId());
        } else if (SecurityUtils.hasRole("supervisor")) {
            hqProjects.setSupervisorUserId(SecurityUtils.getUserId());
        }

        return hqProjectsMapper.selectHqProjectsList(hqProjects);
    }

    /**
     * 新增项目信息
     *
     * @param addProjectsDTO 项目信息
     * @return 结果
     */
    @Override
    public HqProjects insertHqProjects(AddProjectsDTO addProjectsDTO) {
        HqProjects hqProjects = new HqProjects();
        BeanUtils.copyBeanProp(hqProjects, addProjectsDTO);
        hqProjects.setCreatedBy(SecurityUtils.getUserId());
        hqProjects.setCreateTime(DateUtils.getNowDate());
        hqProjects.setPjtNumber("GT" + System.currentTimeMillis());
        if (addProjectsDTO.getSchoolDistrict().equals("社湾校区")) {
            hqProjects.setPjtNumber("SW" + System.currentTimeMillis());
        }
        HqPrepBudgetProcess process = new HqPrepBudgetProcess();
        process.setPjtNumber(hqProjects.getPjtNumber());
        process.setNextUserId(addProjectsDTO.getNextUserId());
        process.setApprovalUserId(addProjectsDTO.getPrincipalId());
        process.setLastProcId(-1L);
        process.setApprover(0L);
        process.setApprovalDep("后勤基建科");
        process.setPjtType(hqProjects.getPjtType());
        hqPrepBudgetProcessService.insertHqPrepBudgetProcess(process);
        hqProjectsMapper.insertHqProjects(hqProjects);
        return hqProjects;
    }

    /**
     * 修改项目信息
     *
     * @param addProjectsDTO 项目信息
     * @return 结果
     */
    @Override
    public int updateHqProjects(AddProjectsDTO addProjectsDTO) {
        // todo 改为规范用法 - 修改下一处理人
        HqProjects hqProjects = hqProjectsMapper.selectHqProjectsById(addProjectsDTO.getId());
        BeanUtils.copyBeanProp(hqProjects, addProjectsDTO);
        hqProjects.setUpdatedBy(SecurityUtils.getUserId());
        hqProjects.setUpdateTime(DateUtils.getNowDate());
        HqPrepBudgetProcess hqPrepBudgetProcess = hqPrepBudgetProcessService.selectAllByPjtNumber(hqProjects.getPjtNumber());
        hqPrepBudgetProcess.setNextUserId(addProjectsDTO.getNextUserId());
        hqPrepBudgetProcess.setPjtType(hqProjects.getPjtType());
        hqPrepBudgetProcessMapper.updateHqPrepBudgetProcess(hqPrepBudgetProcess);
        return hqProjectsMapper.updateHqProjects(hqProjects);
    }


    /**
     * 批量删除项目信息
     *
     * @param ids 需要删除的项目信息主键
     * @return 结果
     */
    @Override
    public int deleteHqProjectsByIds(Long[] ids) {
        return hqProjectsMapper.deleteHqProjectsByIds(ids);
    }

    /**
     * 删除项目信息信息
     *
     * @param id 项目信息主键
     * @return 结果
     */
    @Override
    public int deleteHqProjectsById(Long id) {
        return hqProjectsMapper.deleteHqProjectsById(id);
    }
}
