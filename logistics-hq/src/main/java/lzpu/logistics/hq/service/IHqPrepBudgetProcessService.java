package lzpu.logistics.hq.service;

import java.util.List;

import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.ApprovalDTO;
import lzpu.logistics.hq.domain.vo.ProjectSignVO;

/**
 * 编制预算审批过程Service接口
 *
 * @author lgt
 * @date 2024-11-23
 */
public interface IHqPrepBudgetProcessService {
    int insertHqPrepBudgetProcess(HqPrepBudgetProcess hqPrepBudgetProcess);

    HqPrepBudgetProcess approval(ApprovalDTO approvalDTO);

    int updateApprovalUserId(Long procId, Long approvalUserId);

    int updateApprovalUser(HqPrepBudgetProcess hqPrepBudgetProcess);

    List<HqPrepBudgetProcess> selectProjectFlowWithUsers(String pjtNumber);

    HqPrepBudgetProcess selectAllByPjtNumber(String pjtNumber);

    HqPrepBudgetProcess selectById(Long id);

    HqProjects getProjectByNumber(String projectNumber);

    List<ProjectSignVO> getProjectSignList(int isSign);
}
