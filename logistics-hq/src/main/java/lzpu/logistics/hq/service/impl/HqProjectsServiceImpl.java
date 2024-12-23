package lzpu.logistics.hq.service.impl;

import java.util.ArrayList;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lzpu.logistics.common.utils.DateUtils;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.*;
import lzpu.logistics.hq.domain.dto.AddProjectsDTO;
import lzpu.logistics.hq.domain.vo.ReportVO;
import lzpu.logistics.hq.mapper.*;
import lzpu.logistics.hq.service.IHqPrepBudgetProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.service.IHqProjectsService;

import javax.servlet.http.HttpServletResponse;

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
    private HqPrepBudgetProcessMapper hqPrepBudgetProcessMapper;
    @Autowired
    private HqPreApprovalInfoMapper hqPreApprovalInfoMapper;
    @Autowired
    private HqCountersignMapper hqCountersignMapper;
    @Autowired
    private HqCheckMapper hqCheckMapper;
    @Autowired
    private HqSettlementReviewMapper hqSettlementReviewMapper;
    @Autowired
    private HqEvaluationMapper hqEvaluationMapper;
    @Autowired
    private HqReqMapper hqReqMapper;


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

    @Override
    public List<ReportVO> listByStartTime(Integer startTime) {
        List<HqProjects> hqProjects = hqProjectsMapper.selectHqProjectsList(new HqProjects() {{
            setYear(startTime);
        }});
        List<ReportVO> reportVOList = BeanUtils.copyList(hqProjects, ReportVO.class);
        for (ReportVO vo : reportVOList) {
            for (HqProjects project : hqProjects) {
                if (vo.getPjtNumber().equals(project.getPjtNumber())) {
                    switch (project.getStatus().intValue()) {
                        case 1:
                            vo.setStatus("编制预算");
                            break;
                        case 2:
                            vo.setStatus("事前审批");
                            break;
                        case 3:
                            vo.setStatus("合同会签");
                            break;
                        case 4:
                            vo.setStatus("施工");
                            break;
                        case 5:
                            vo.setStatus("验收");
                            break;
                        case 6:
                            vo.setStatus("评价送审与结款");
                            break;

                        default:
                            vo.setStatus("项目终止");
                            break;
                    }
                    if (project.getPjtType() == 1) {
                        vo.setPjtType("一般项目");
                    } else if (project.getPjtType() == 2) {
                        vo.setPjtType("紧急项目");
                    }
                    vo.setPrincipal(project.getPrincipal().getNickName());
                    vo.setContractor(project.getContractor().getUnitName());
                    vo.setConManager(project.getConManager().getNickName());
                    vo.setConManagerPhone(project.getConManager().getPhonenumber());
                }
            }
        }
        return reportVOList;
    }

    @Override
    public void downloadZip(String pjtNumber, HttpServletResponse response) {
        HqPrepBudgetProcess process = hqPrepBudgetProcessMapper.selectOne(new LambdaQueryWrapper<HqPrepBudgetProcess>()
                .eq(HqPrepBudgetProcess::getPjtNumber, pjtNumber)
                .eq(HqPrepBudgetProcess::getProcName, 3)
                .orderByDesc(HqPrepBudgetProcess::getProcId)
                .last("limit 1"));
        HqPreApprovalInfo approvalInfo = hqPreApprovalInfoMapper.selectOneByPjtNumber(pjtNumber);
        HqCountersign countersign = hqCountersignMapper.selectOne(new LambdaQueryWrapper<HqCountersign>()
                .eq(HqCountersign::getPjtNumber, pjtNumber)
                .orderByDesc(HqCountersign::getId)
                .last("limit 1"));
        HqCheck check = hqCheckMapper.selectOne(new LambdaQueryWrapper<HqCheck>()
                .eq(HqCheck::getPjtNumber, pjtNumber)
                .orderByDesc(HqCheck::getId)
                .last("limit 1"));
        HqEvaluation evaluation = hqEvaluationMapper.selectOne(new LambdaQueryWrapper<HqEvaluation>()
                .eq(HqEvaluation::getPjtNumber, pjtNumber)
                .orderByDesc(HqEvaluation::getId)
                .last("limit"));
        HqSettlementReview review = hqSettlementReviewMapper.selectOne(new LambdaQueryWrapper<HqSettlementReview>()
                .eq(HqSettlementReview::getPjtNumber, pjtNumber)
                .orderByDesc(HqSettlementReview::getId)
                .last("limit 1"));

        List<String> fileNames = new ArrayList<>();
        //预算书
        if (process != null) {
            fileNames.add(check != null ? check.getBudgetFile() : process.getAttachList());
        }
        //事前审批单
        if (approvalInfo != null) {
            fileNames.add(approvalInfo.getPreApprAttach());
        }
        //合同会签单
        //合同
        if (countersign != null) {
            fileNames.add(countersign.getCountersignUrl());
            fileNames.add(countersign.getContractUrl());
        }
        //竣工图
        //结算送审书
        //验收报告
        if (check != null) {
            boolean isCheck = review != null;
            fileNames.add(isCheck ? review.getCompletionFile() : check.getCompletionFile());
            fileNames.add(isCheck ? review.getSettlementFile() : check.getSettlementFile());
        }
        //评分表
        if (evaluation != null) {
            fileNames.add(evaluation.getEvaluationFilePath());
        }
        //支付流程审批单
        //支付凭证
        //相关材料
        //todo 待完善

    }
}
