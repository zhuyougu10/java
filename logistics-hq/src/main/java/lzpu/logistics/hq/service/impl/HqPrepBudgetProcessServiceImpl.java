package lzpu.logistics.hq.service.impl;

import java.util.Date;
import java.util.List;

import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.hq.domain.HqPreApprovalInfo;
import lzpu.logistics.hq.domain.HqProjects;
import lzpu.logistics.hq.domain.dto.ApprovalDTO;
import lzpu.logistics.hq.mapper.HqPreApprovalInfoMapper;
import lzpu.logistics.hq.mapper.HqProjectsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqPrepBudgetProcessMapper;
import lzpu.logistics.hq.domain.HqPrepBudgetProcess;
import lzpu.logistics.hq.service.IHqPrepBudgetProcessService;
import org.springframework.transaction.annotation.Transactional;

/**
 * 编制预算审批过程Service业务层处理
 *
 * @author lgt
 * @date 2024-11-23
 */
@Service
public class HqPrepBudgetProcessServiceImpl implements IHqPrepBudgetProcessService {
    @Autowired
    private HqPrepBudgetProcessMapper hqPrepBudgetProcessMapper;
    @Autowired
    private HqProjectsMapper hqProjectsMapper;
    @Autowired
    private HqPreApprovalInfoMapper hqPreApprovalInfoMapper;


    @Override
    public HqPrepBudgetProcess selectById(Long id) {
        return hqPrepBudgetProcessMapper.selectHqPrepBudgetProcessByProcId(id);
    }

    @Override
    public List<HqProjects> getProjectSignList(int isSign) {

        return hqPrepBudgetProcessMapper.selectProjectSignList(isSign);
    }

    @Override
    public int insertHqPrepBudgetProcess(HqPrepBudgetProcess hqPrepBudgetProcess) {
        return hqPrepBudgetProcessMapper.insertHqPrepBudgetProcess(hqPrepBudgetProcess);
    }


    @Override
    public int updateApprovalUserId(Long procId, Long approvalUserId) {
        HqPrepBudgetProcess process = hqPrepBudgetProcessMapper.selectHqPrepBudgetProcessByProcId(procId);
        if (process.getProcName() != 2) {
            throw new RuntimeException("当前流程不是部门审批");
        } else if (process.getIsAgree() != 0) {
            throw new RuntimeException("当前流程已审批，请勿重复审批");
        }
        process.setApprovalUserId(approvalUserId);
        return hqPrepBudgetProcessMapper.updateHqPrepBudgetProcess(process);
    }

    @Override
    public List<HqPrepBudgetProcess> selectProjectFlowWithUsers(String pjtNumber) {
        return hqPrepBudgetProcessMapper.selectProjectFlowWithUsers(pjtNumber);
    }

    @Override
    public HqPrepBudgetProcess selectAllByPjtNumber(String pjtNumber) {
        return hqPrepBudgetProcessMapper.selectAllByPjtNumber(pjtNumber);
    }

    /**
     * 审批流程
     */
    @Override
    @Transactional
    public HqPrepBudgetProcess approval(ApprovalDTO approvalDTO) {
        // 查询当前流程记录
        HqPrepBudgetProcess currentProcess = getCurrentProcess(approvalDTO.getProcId());
        if (currentProcess.getProcName() != 1) {
            if (!SecurityUtils.getUserId().equals(currentProcess.getApprovalUserId())) {
                throw new RuntimeException("当前步骤您无权操作");
            }
        }
        // 验证流程状态是否允许审批
        validateApprovalState(currentProcess);

        // 更新当前流程的基础信息
        updateCurrentProcess(currentProcess, approvalDTO);

        HqPrepBudgetProcess nextProcess = null;
        // 根据审批结果处理逻辑
        if (approvalDTO.getIsAgree() == 1) {
            // 处理同意审批逻辑
            nextProcess = handleApproval(currentProcess, approvalDTO);
        } else if (approvalDTO.getIsAgree() == 2) {
            // 处理回退逻辑
            nextProcess = handleRejection(currentProcess);
        }

        // 更新当前流程记录
        hqPrepBudgetProcessMapper.updateHqPrepBudgetProcess(currentProcess);
        return nextProcess;
    }


    /**
     * 查询当前流程记录
     */
    private HqPrepBudgetProcess getCurrentProcess(Long procId) {
        HqPrepBudgetProcess currentProcess = hqPrepBudgetProcessMapper.selectHqPrepBudgetProcessByProcId(procId);
        if (currentProcess == null) {
            throw new RuntimeException("审批流程不存在");
        }
        return currentProcess;
    }

    /**
     * 验证当前流程状态是否合法
     */
    private void validateApprovalState(HqPrepBudgetProcess currentProcess) {
        if (currentProcess.getNextProcId() != null && currentProcess.getNextProcId() == -1) {
            throw new RuntimeException("流程已结束");
        }
        if (currentProcess.getIsAgree() != 0) {
            throw new RuntimeException("当前流程已审批，不能重复审批");
        }
    }

    /**
     * 更新当前流程的基础信息
     */
    private void updateCurrentProcess(HqPrepBudgetProcess currentProcess, ApprovalDTO approvalDTO) {
        currentProcess.setIsAgree(approvalDTO.getIsAgree());
        currentProcess.setDescription(approvalDTO.getDescription());
        currentProcess.setApprovalAt(new Date());
    }

    /**
     * 处理审批通过逻辑
     */
    private HqPrepBudgetProcess handleApproval(HqPrepBudgetProcess currentProcess, ApprovalDTO approvalDTO) {
        // 获取对应的项目记录
        HqProjects projects = getProjectByNumber(currentProcess.getPjtNumber());

        // 准备下一流程
        HqPrepBudgetProcess nextProcess = prepareNextProcess(currentProcess, projects, approvalDTO);

        // 插入下一流程并更新当前流程的下一流程ID
        Long nextProcId = insertNextProcess(nextProcess);
        currentProcess.setNextProcId(nextProcId);

        // 如果是预算阶段，更新预算信息
        if (currentProcess.getProcName() == 3 && approvalDTO.getBudget() != null) {
            projects.setBudget(approvalDTO.getBudget());
            hqProjectsMapper.updateHqProjects(projects);
        }
        return nextProcess;
    }

    /**
     * 根据项目编号查询项目记录
     */
    private HqProjects getProjectByNumber(String projectNumber) {
        return hqProjectsMapper.selectHqProjectsList(new HqProjects() {{
                    setPjtNumber(projectNumber);
                }}).stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("无法找到项目"));
    }

    /**
     * 准备下一流程的记录
     */
    private HqPrepBudgetProcess prepareNextProcess(HqPrepBudgetProcess currentProcess, HqProjects projects, ApprovalDTO approvalDTO) {
        HqPrepBudgetProcess nextProcess = getHqPrepBudgetProcess(currentProcess);
        // 根据当前流程名称决定下一流程配置
        if (currentProcess.getProcName() == 1) {
            configureProcessForFirstStage(currentProcess, projects, nextProcess);
        } else if (currentProcess.getProcName() == 2) {
            configureProcessForSecondStage(projects, nextProcess);
        } else if (currentProcess.getProcName() == 3) {
            configureProcessForThirdStage(currentProcess, projects, approvalDTO, nextProcess);
        } else if (currentProcess.getProcName() == 4) {
            finalizeProject(projects, nextProcess);
        }

        return nextProcess;
    }

    /**
     * 配置第一阶段流程（新建项目）
     */
    private void configureProcessForFirstStage(HqPrepBudgetProcess currentProcess, HqProjects projects, HqPrepBudgetProcess nextProcess) {
        if (!SecurityUtils.hasRole("school")) {
            throw new RuntimeException("新建失败，权限不足");
        }
        if (currentProcess.getPjtType() == 1) { // 一般项目
            nextProcess.setApprover(1L);
            nextProcess.setApprovalDep(projects.getContractor().getUnitName());
            nextProcess.setApprovalUserId(projects.getConManagerId());
        } else { // 其他项目
            nextProcess.setApprovalUserId(currentProcess.getNextUserId());
            nextProcess.setApprover(0L);
            nextProcess.setApprovalDep(SecurityUtils.getLoginUser().getUser().getNickName());
        }
    }

    /**
     * 配置第二阶段流程
     */
    private void configureProcessForSecondStage(HqProjects projects, HqPrepBudgetProcess nextProcess) {

        nextProcess.setApprover(1L);
        nextProcess.setApprovalDep(projects.getContractor().getUnitName());
        nextProcess.setApprovalUserId(projects.getConManagerId());
    }

    /**
     * 配置第三阶段流程（预算提交）
     */
    private void configureProcessForThirdStage(HqPrepBudgetProcess currentProcess, HqProjects projects, ApprovalDTO approvalDTO, HqPrepBudgetProcess nextProcess) {

        if (approvalDTO.getAttachList() == null || approvalDTO.getBudget() == null) {
            throw new RuntimeException("附件或预算不能为空");
        }
        currentProcess.setAttachList(approvalDTO.getAttachList());
        nextProcess.setApprover(0L);
        nextProcess.setApprovalDep(SecurityUtils.getLoginUser().getUser().getNickName());
        nextProcess.setApprovalUserId(projects.getPrincipalId());
    }

    /**
     * 完成项目并设置状态
     */
    private void finalizeProject(HqProjects projects, HqPrepBudgetProcess nextProcess) {

        nextProcess.setApprover(0L);
        nextProcess.setApprovalDep(SecurityUtils.getLoginUser().getUser().getNickName());
        nextProcess.setApprovalUserId(projects.getPrincipalId());
        nextProcess.setIsAgree(1L);
        nextProcess.setApprovalAt(new Date());
        projects.setStatus(2L);

        hqPreApprovalInfoMapper.insertHqPreApprovalInfo(new HqPreApprovalInfo() {{
            setPjtNumber(projects.getPjtNumber());
            setApprovalUserId(projects.getPrincipalId());
        }});

        hqProjectsMapper.updateHqProjects(projects);
    }

    /**
     * 处理回退逻辑
     */
    private HqPrepBudgetProcess handleRejection(HqPrepBudgetProcess currentProcess) {
        HqPrepBudgetProcess newProcess;

        if (currentProcess.getProcName() == 3) {
            // 特殊逻辑：回退到第一阶段流程
            HqPrepBudgetProcess firstProcess = findProcessByNameAndProject(1L, currentProcess.getPjtNumber());
            if (firstProcess == null) {
                throw new RuntimeException("无法找到流程1：新增项目");
            }
            newProcess = prepareNewProcessForRejection(currentProcess, firstProcess);
        } else {
            // 默认回退到上一流程
            HqPrepBudgetProcess lastProcess = hqPrepBudgetProcessMapper.selectHqPrepBudgetProcessByProcId(currentProcess.getLastProcId());
            if (lastProcess == null) {
                throw new RuntimeException("上一流程不存在，无法回退");
            }
            newProcess = prepareNewProcessForRejection(currentProcess, lastProcess);
        }

        // 插入新的回退流程
        Long newProcId = insertNextProcess(newProcess);

        // 更新当前流程的下一流程 ID
        currentProcess.setNextProcId(newProcId);

        // 更新当前流程记录
        hqPrepBudgetProcessMapper.updateHqPrepBudgetProcess(currentProcess);
        return newProcess;
    }

    /**
     * 准备回退时的新流程记录
     */
    private HqPrepBudgetProcess prepareNewProcessForRejection(HqPrepBudgetProcess currentProcess, HqPrepBudgetProcess targetProcess) {
        HqPrepBudgetProcess newProcess = new HqPrepBudgetProcess();
        newProcess.setPjtNumber(currentProcess.getPjtNumber());
        newProcess.setLastProcId(currentProcess.getProcId());
        newProcess.setProcName(targetProcess.getProcName()); // 设置回退流程的名称
        newProcess.setApprovalDep(targetProcess.getApprovalDep());
        newProcess.setApprovalUserId(targetProcess.getApprovalUserId());
        newProcess.setApprover(targetProcess.getApprover());
        newProcess.setIsAgree(0L); // 初始化为未审批状态
        return newProcess;
    }

    /**
     * 根据流程名称和项目编号查找流程
     */
    private HqPrepBudgetProcess findProcessByNameAndProject(Long procName, String projectNumber) {
        return hqPrepBudgetProcessMapper.selectHqPrepBudgetProcessList(
                new HqPrepBudgetProcess() {{
                    setProcName(procName);
                    setPjtNumber(projectNumber);
                }}
        ).stream().findFirst().orElse(null);
    }


    /**
     * 插入下一流程记录
     */
    private Long insertNextProcess(HqPrepBudgetProcess next) {
        if (next.getProcName() > 4) {
            next.setNextProcId(-1L); // 设置流程结束标识
        }
        hqPrepBudgetProcessMapper.insertHqPrepBudgetProcess(next);
        return next.getProcId();
    }

    /**
     * 创建下一流程记录的基础模板
     */
    private static HqPrepBudgetProcess getHqPrepBudgetProcess(HqPrepBudgetProcess currentProcess) {
        HqPrepBudgetProcess process = new HqPrepBudgetProcess();
        process.setPjtNumber(currentProcess.getPjtNumber());
        process.setLastProcId(currentProcess.getProcId());

        // 如果是一般项目，直接跳到预算提交阶段
        if (currentProcess.getPjtType() != null && currentProcess.getPjtType() == 1) {
            process.setProcName(3L);
        } else {
            process.setProcName(currentProcess.getProcName() + 1);
        }
        return process;
    }


}
