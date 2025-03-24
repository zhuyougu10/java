package lzpu.logistics.hq.service.impl;

import java.util.Date;
import java.util.List;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.AcceptanceNoticeDTO;
import lzpu.logistics.hq.domain.dto.AddFileDTO;
import lzpu.logistics.hq.domain.dto.AuditingCheckDTO;
import lzpu.logistics.hq.domain.dto.SupervisorAuditingDTO;
import lzpu.logistics.hq.mapper.HqPrepBudgetProcessMapper;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import lzpu.logistics.hq.service.IHqCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqCheckMapper;
import lzpu.logistics.hq.domain.HqCheck;

/**
 * 验收Service业务层处理
 *
 * @author lgt
 * @date 2024-12-09
 */
@Service
public class HqCheckServiceImpl extends ServiceImpl<HqCheckMapper, HqCheck> implements IHqCheckService {
    @Autowired
    private HqCheckMapper hqCheckMapper;
    @Autowired
    private HqPrepBudgetProcessMapper budgetProcessMapper;
    @Autowired
    private HqProjectsMapper hqProjectsMapper;

    /**
     * 查询验收
     *
     * @param pjtNumber 验收主键
     * @return 验收
     */
    @Override
    public HqCheck selectHqCheckByPjtNumber(String pjtNumber) {
        return hqCheckMapper.selectHqCheckByPjtNumber(pjtNumber);
    }

    /**
     * 查询验收列表
     *
     * @param hqCheck 验收
     * @return 验收
     */
    @Override
    public List<HqCheck> selectHqCheckList(HqCheck hqCheck) {
        return hqCheckMapper.selectHqCheckList(hqCheck);
    }


    /**
     * 新增验收
     *
     * @param dto 验收
     * @return 结果
     */
    @Override
    public HqCheck insertHqCheck(AddFileDTO dto) {
        validateProject(dto.getPjtNumber());
        HqCheck check = baseMapper.selectHqCheckByPjtNumber(dto.getPjtNumber());

        if (dto.getBudgetFile() == null) {
            dto.setBudgetFile(budgetProcessMapper
                    .selectHqPrepBudgetProcessList(new HqPrepBudgetProcess() {{
                        setPjtNumber(dto.getPjtNumber());
                        setProcName(3L);
                    }})
                    .stream()
                    .reduce((first, second) -> second)
                    .orElseThrow(() -> new RuntimeException("未找到该项目预算书，请手动上传")).getAttachList());
        }
        if (check != null) {
            BeanUtils.copyProperties(dto, check);
            check.setCheckUnit(0L);
            check.setStatus(2L);
            boolean update = updateById(check);
            if (!update) {
                throw new RuntimeException("更新验收信息失败");
            }
            return check;
        }
        check = new HqCheck();
        BeanUtils.copyProperties(dto, check);
        check.setCheckUnit(0L);
        check.setStatus(2L);
        boolean save = save(check);
        if (!save) {
            throw new RuntimeException("保存验收信息失败");
        }
        return check;
    }


    /**
     * 修改验收
     *
     * @param dto 验收
     * @return 结果
     */
    @Override
    public HqCheck updateHqCheck(AuditingCheckDTO dto) {
        validateProject(dto.getPjtNumber());
        HqCheck check = selectHqCheckByPjtNumber(dto.getPjtNumber());
        if (check == null) {
            throw new RuntimeException("未找到项目,请检查");
        }

        String unqualifiedList = check.getUnqualifiedList();
        if (unqualifiedList != null && !unqualifiedList.isEmpty()) {
            boolean adopt = unqualifiedList.contains("0");
            if (adopt) {
                throw new RuntimeException("项目已通过审核,请勿重复操作");
            }
        }

        BeanUtils.copyProperties(dto, check);
        if (!dto.getUnqualifiedList().isEmpty() && !dto.getUnqualifiedList().contains("0")) {
            check.setStatus(1L);
            check.setCheckUnit(1L);
        }
        boolean update = updateById(check);
        if (!update) {
            throw new RuntimeException("更新验收信息失败");
        }
        return check;
    }


    /**
     * 批量删除验收
     *
     * @param ids 需要删除的验收主键
     * @return 结果
     */
    @Override
    public int deleteHqCheckByIds(Long[] ids) {
        return hqCheckMapper.deleteHqCheckByIds(ids);
    }

    /**
     * 删除验收信息
     *
     * @param id 验收主键
     * @return 结果
     */
    @Override
    public int deleteHqCheckById(Long id) {
        return hqCheckMapper.deleteHqCheckById(id);
    }

    @Override
    public HqCheck acceptanceNotice(AcceptanceNoticeDTO dto) {
        validateProject(dto.getPjtNumber());
        HqCheck hqCheck = hqCheckMapper.selectHqCheckByPjtNumber(dto.getPjtNumber());
        BeanUtils.copyProperties(dto, hqCheck);
        hqCheck.setStatus(3L);
        hqCheck.setCheckUnit(2L);
        boolean update = updateById(hqCheck);
        if (!update) {
            throw new RuntimeException("更新验收信息失败");
        }
        return hqCheck;
    }

    @Override
    public HqCheck supervisorAuditing(SupervisorAuditingDTO dto) {
        // 验证项目是否存在并处于正确的流程
        HqProjects projects = validateProject(dto.getPjtNumber());
        // 根据项目编号查询验收信息
        HqCheck check = selectHqCheckByPjtNumber(dto.getPjtNumber());
        // 将DTO中的属性复制到验收对象中
        BeanUtils.copyProperties(dto, check);
        // 更新验收状态
        updateCheckStatus(dto, check, projects);
        // 更新验收信息
        boolean update = updateById(check);
        if (!update) {
            throw new RuntimeException("更新验收信息失败");
        }
        return check;
    }

    private void updateCheckStatus(SupervisorAuditingDTO dto, HqCheck check, HqProjects projects) {
        if (dto.getCheckStatus() == 3L) {
            // 如果验收状态为3，设置验收状态和单位
            check.setStatus(1L);
            check.setCheckUnit(1L);
            check.setCheckAddress(null);
        } else {
            // 否则，更新项目状态和实际结束日期
            projects.setStatus(6L);
            projects.setActualEndDate(new Date());
            hqProjectsMapper.updateHqProjects(projects);
        }
    }

    private HqProjects validateProject(String pjtNumber) {
        return hqProjectsMapper.selectHqProjectsList(new HqProjects() {{
                    setPjtNumber(pjtNumber);
                    setStatus(5L);
                }}).stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("项目不存在或不处于此流程"));
    }
}
