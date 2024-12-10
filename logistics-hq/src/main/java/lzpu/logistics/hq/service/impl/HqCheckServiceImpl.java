package lzpu.logistics.hq.service.impl;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.AddFileDTO;
import lzpu.logistics.hq.domain.dto.AuditingCheckDTO;
import lzpu.logistics.hq.domain.dto.SupervisorAuditingDTO;
import lzpu.logistics.hq.mapper.HqPrepBudgetProcessMapper;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import lzpu.logistics.hq.service.IHqCheckService;
import org.jetbrains.annotations.NotNull;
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
    public boolean insertHqCheck(AddFileDTO dto) {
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
            return updateById(check);
        }
        check = new HqCheck();
        BeanUtils.copyProperties(dto, check);
        check.setCheckUnit(0L);
        check.setStatus(2L);
        return save(check);
    }


    /**
     * 修改验收
     *
     * @param dto 验收
     * @return 结果
     */
    @Override
    public boolean updateHqCheck(AuditingCheckDTO dto) {
        validateProject(dto.getPjtNumber());
        HqCheck check = selectHqCheckByPjtNumber(dto.getPjtNumber());
        if (check == null) {
            throw new RuntimeException("未找到项目,请检查");
        }

        List<Long> checkUnqualifiedList = Arrays.stream(check.getUnqualifiedList().replaceAll("[\\[\\]\\s]", "").split(","))
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());

        if (!checkUnqualifiedList.isEmpty()) {
            boolean adopt = checkUnqualifiedList.contains(0L);
            if (adopt) {
                throw new RuntimeException("项目已通过审核,请勿重复操作");
            }
        }

        BeanUtils.copyProperties(dto, check);
        check.setUnqualifiedList(dto.getUnqualifiedList().stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",")));

        if (!dto.getUnqualifiedList().isEmpty() && !dto.getUnqualifiedList().contains(0L)) {
            check.setStatus(1L);
            check.setCheckUnit(1L);
        }
        return updateById(check);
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
    public boolean supervisorAuditing(SupervisorAuditingDTO dto) {
        validateProject(dto.getPjtNumber());
        HqCheck check = selectHqCheckByPjtNumber(dto.getPjtNumber());
        BeanUtils.copyProperties(dto, check);
        return updateById(check);
    }

    private void validateProject(String pjtNumber) {
        hqProjectsMapper.selectHqProjectsList(new HqProjects() {{
                    setPjtNumber(pjtNumber);
                    setStatus(5L);
                }}).stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("项目不存在或不处于此流程"));
    }
}
