package lzpu.logistics.hq.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lzpu.logistics.common.config.RuoYiConfig;
import lzpu.logistics.common.utils.DateUtils;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.common.utils.file.FileTypeUtils;
import lzpu.logistics.hq.domain.*;
import lzpu.logistics.hq.domain.dto.AddProjectsDTO;
import lzpu.logistics.hq.domain.vo.ReportVO;
import lzpu.logistics.hq.mapper.*;
import lzpu.logistics.hq.service.IHqPrepBudgetProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.service.IHqProjectsService;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.file.*;
import java.util.Map;
import java.util.zip.*;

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
        HqProjects projects = hqProjectsMapper.selectOne(new LambdaQueryWrapper<HqProjects>().eq(HqProjects::getPjtNumber, pjtNumber));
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
                .last("limit 1"));
        HqSettlementReview review = hqSettlementReviewMapper.selectOne(new LambdaQueryWrapper<HqSettlementReview>()
                .eq(HqSettlementReview::getPjtNumber, pjtNumber)
                .orderByDesc(HqSettlementReview::getId)
                .last("limit 1"));

        List<Map.Entry<String, String>> files = new ArrayList<>();
        String filePath;
        String profile = RuoYiConfig.getProfile();
        String zipName = projects.getName() + "_" + projects.getPjtNumber();

        // 预算书
        if (process != null) {
            filePath = profile + (check != null ? check.getBudgetFile() : process.getAttachList()).replace("/profile", "");
            files.add(Map.entry("预算书/预算书." + FileTypeUtils.getFileType(filePath), filePath));
        }

        // 事前审批单
        if (approvalInfo != null) {
            filePath = profile + approvalInfo.getPreApprAttach().replace("/profile", "");
            files.add(Map.entry("事前审批单/事前审批单." + FileTypeUtils.getFileType(filePath), filePath));
        }

        // 合同会签单和合同
        if (countersign != null) {
            filePath = profile + countersign.getCountersignUrl().replace("/profile", "");
            files.add(Map.entry("合同会签单/合同会签单." + FileTypeUtils.getFileType(filePath), filePath));
            filePath = profile + countersign.getContractUrl().replace("/profile", "");
            files.add(Map.entry("合同/合同." + FileTypeUtils.getFileType(filePath), filePath));
        }

        // 竣工图、结算送审书和验收报告
        if (check != null) {
            boolean isCheck = review != null;
            filePath = profile + (isCheck ? review.getCompletionFile() : check.getCompletionFile()).replace("/profile", "");
            files.add(Map.entry("竣工图/竣工图." + FileTypeUtils.getFileType(filePath), filePath));

            filePath = profile + (isCheck ? review.getSettlementFile() : check.getSettlementFile()).replace("/profile", "");
            files.add(Map.entry("结算送审书/结算送审书." + FileTypeUtils.getFileType(filePath), filePath));

            filePath = profile + check.getCheckFile().replace("/profile", "");
            files.add(Map.entry("验收报告/验收报告." + FileTypeUtils.getFileType(filePath), filePath));
        }

        // 评分表
        if (evaluation != null) {
            filePath = profile + evaluation.getEvaluationFilePath().replace("/profile", "");
            files.add(Map.entry("评分表/评分表." + FileTypeUtils.getFileType(filePath), filePath));
        }

        // 创建 ZIP 文件并写入响应
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + zipName + ".zip\"");

        try (ZipOutputStream zipOut = new ZipOutputStream(response.getOutputStream())) {
            for (Map.Entry<String, String> file : files) {
                File sourceFile = new File(file.getValue());
                if (sourceFile.exists()) {
                    try (FileInputStream fis = new FileInputStream(sourceFile)) {
                        zipOut.putNextEntry(new ZipEntry(zipName + "/" + file.getKey()));
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = fis.read(buffer)) > 0) {
                            zipOut.write(buffer, 0, len);
                        }
                        zipOut.closeEntry();
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("生成ZIP文件失败");
        }
    }

    //todo 请款


}
