package lzpu.logistics.hq.service;

import java.util.List;

import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.domain.dto.ApprovalDTO;

/**
 * 编制预算审批过程Service接口
 *
 * @author lgt
 * @date 2024-11-23
 */
public interface IHqPrepBudgetProcessService {
    /**
     * 查询编制预算审批过程
     *
     * @param procId 编制预算审批过程主键
     * @return 编制预算审批过程
     */
    public HqPrepBudgetProcess selectHqPrepBudgetProcessByProcId(Long procId);

    /**
     * 查询编制预算审批过程列表
     *
     * @param hqPrepBudgetProcess 编制预算审批过程
     * @return 编制预算审批过程集合
     */
    public List<HqPrepBudgetProcess> selectHqPrepBudgetProcessList(HqPrepBudgetProcess hqPrepBudgetProcess);

    /**
     * 新增编制预算审批过程
     *
     * @param hqPrepBudgetProcess 编制预算审批过程
     * @return 结果
     */
    public int insertHqPrepBudgetProcess(HqPrepBudgetProcess hqPrepBudgetProcess);

    /**
     * 修改编制预算审批过程
     *
     * @param hqPrepBudgetProcess 编制预算审批过程
     * @return 结果
     */
    public int updateHqPrepBudgetProcess(HqPrepBudgetProcess hqPrepBudgetProcess);

    /**
     * 批量删除编制预算审批过程
     *
     * @param procIds 需要删除的编制预算审批过程主键集合
     * @return 结果
     */
    public int deleteHqPrepBudgetProcessByProcIds(Integer[] procIds);

    /**
     * 删除编制预算审批过程信息
     *
     * @param procId 编制预算审批过程主键
     * @return 结果
     */
    public int deleteHqPrepBudgetProcessByProcId(Integer procId);

    int approval(ApprovalDTO approvalDTO);

    int updateApprovalUserId(Long procId, Long approvalUserId);

    List<HqPrepBudgetProcess> selectProjectFlowWithUsers(String pjtNumber);

    HqPrepBudgetProcess selectAllByPjtNumber(String pjtNumber);
}
