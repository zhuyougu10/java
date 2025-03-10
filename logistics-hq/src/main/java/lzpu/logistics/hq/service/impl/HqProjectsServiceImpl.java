package lzpu.logistics.hq.service.impl;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.github.pagehelper.PageHelper;
import lzpu.logistics.common.config.RuoYiConfig;
import lzpu.logistics.common.core.page.PageDomain;
import lzpu.logistics.common.core.page.TableSupport;
import lzpu.logistics.common.core.redis.RedisCache;
import lzpu.logistics.common.utils.DateUtils;
import lzpu.logistics.common.utils.SecurityUtils;
import lzpu.logistics.common.utils.StringUtils;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.common.utils.file.FileTypeUtils;
import lzpu.logistics.common.utils.sql.SqlUtil;
import lzpu.logistics.hq.domain.*;
import lzpu.logistics.hq.domain.dto.AddProjectsDTO;
import lzpu.logistics.hq.domain.dto.PackDTO;
import lzpu.logistics.hq.domain.vo.ReportVO;
import lzpu.logistics.hq.mapper.*;
import lzpu.logistics.hq.service.IHqPrepBudgetProcessService;
import lzpu.logistics.hq.service.IHqTodoService;
import lzpu.logistics.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.service.IHqProjectsService;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.stream.Collectors;
import java.util.zip.*;

import static lzpu.logistics.common.utils.PageUtils.startPage;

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
    @Autowired
    private HqApprovalMapper hqApprovalMapper;
    @Autowired
    private HqPayProcMapper hqPayProcMapper;
    @Autowired
    private HqFinPayMapper hqFinPayMapper;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private IHqTodoService hqTodoService;
    @Autowired
    private RedisCache redisCache;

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

        // 根据校区确定项目编号前缀
        String prefix = "GT";
        if ("社湾校区".equals(addProjectsDTO.getSchoolDistrict())) {
            prefix = "SW";
        }

        // 拼接完整的项目编号：前缀 + 年份 + 五位数序号
        int year = LocalDate.now().getYear();
        long sequence = getNextSequenceValue(prefix + year);
        String formattedSequence = String.format("%05d", sequence);
        String projectNumber = prefix + year + formattedSequence;
        hqProjects.setPjtNumber(projectNumber);

        // 准备流程信息并插入
        HqPrepBudgetProcess process = new HqPrepBudgetProcess();
        process.setPjtNumber(hqProjects.getPjtNumber());
        process.setNextUserId(addProjectsDTO.getNextUserId());
        process.setApprovalUserId(addProjectsDTO.getPrincipalId());
        process.setLastProcId(-1L);
        process.setApprover(0L);
        process.setApprovalDep(SecurityUtils.getLoginUser().getUser().getNickName());
        process.setPjtType(hqProjects.getPjtType());
        hqPrepBudgetProcessService.insertHqPrepBudgetProcess(process);

        // 将项目信息写入数据库
        hqProjectsMapper.insertHqProjects(hqProjects);
        return hqProjects;
    }

    private synchronized long getNextSequenceValue(String prefix) {
        return hqProjectsMapper.getNextSequence(prefix);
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
        List<Long> longList = Arrays.stream(ids).collect(Collectors.toList());
        List<HqProjects> hqProjects = hqProjectsMapper.selectList(new LambdaQueryWrapper<HqProjects>()
                .in(HqProjects::getId, longList));
        for (HqProjects project : hqProjects) {
            if (!Objects.equals(project.getCreatedBy(), SecurityUtils.getUserId())) {
                throw new RuntimeException("项目[" + project.getName() + "]不属于当前用户");
            }
        }

        List<String> pjtNumbers = hqProjects
                .stream()
                .map(HqProjects::getPjtNumber)
                .collect(Collectors.toList());
        // 提取的前置删除操作
        deleteHqRelatedDataByPjtNumbers(pjtNumbers, longList);
        return hqProjectsMapper.deleteHqProjectsByIds(ids);
    }

    // 提取的前置删除操作
    private void deleteHqRelatedDataByPjtNumbers(List<String> pjtNumbers, List<Long> pjtIds) {
        hqTodoService.remove(new LambdaQueryWrapper<HqTodo>().in(HqTodo::getProjId, pjtIds));
        hqPrepBudgetProcessMapper.delete(new LambdaQueryWrapper<HqPrepBudgetProcess>().in(HqPrepBudgetProcess::getPjtNumber, pjtNumbers));
        hqPreApprovalInfoMapper.delete(new LambdaQueryWrapper<HqPreApprovalInfo>().in(HqPreApprovalInfo::getPjtNumber, pjtNumbers));
        hqCountersignMapper.delete(new LambdaQueryWrapper<HqCountersign>().in(HqCountersign::getPjtNumber, pjtNumbers));
        hqCheckMapper.delete(new LambdaQueryWrapper<HqCheck>().in(HqCheck::getPjtNumber, pjtNumbers));
        hqSettlementReviewMapper.delete(new LambdaQueryWrapper<HqSettlementReview>().in(HqSettlementReview::getPjtNumber, pjtNumbers));
        hqEvaluationMapper.delete(new LambdaQueryWrapper<HqEvaluation>().in(HqEvaluation::getPjtNumber, pjtNumbers));
        hqReqMapper.delete(new LambdaQueryWrapper<HqReq>().in(HqReq::getPjtNumber, pjtNumbers));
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
        HqProjects query = new HqProjects();
        query.setYear(startTime);
        query = setProjectQueryByRole(query);
        List<HqProjects> hqProjects = hqProjectsMapper.selectHqProjectsList(query);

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
        // 获取相关数据
        HqProjects projects = getHqProject(pjtNumber);
        HqPrepBudgetProcess process = getPrepBudgetProcess(pjtNumber);
        HqPreApprovalInfo approvalInfo = getApprovalInfo(pjtNumber);
        HqCountersign countersign = getCountersign(pjtNumber);
        HqCheck check = getCheck(pjtNumber);
        HqEvaluation evaluation = getEvaluation(pjtNumber);
        HqSettlementReview review = getSettlementReview(pjtNumber);
        List<HqReq> hqReqs = getHqReqs(pjtNumber);

        // 初始化文件列表
        List<Map.Entry<String, String>> files = new ArrayList<>();
        String profile = RuoYiConfig.getProfile();
        String zipName = projects.getName() + "_" + projects.getPjtNumber();

        // 添加文件到文件列表
        addFileIfNotNull(files, "预算书", profile, process != null ? check != null ? check.getBudgetFile() : process.getAttachList() : null);
        addFileIfNotNull(files, "事前审批单", profile, approvalInfo != null ? approvalInfo.getPreApprAttach() : null);
        addFileIfNotNull(files, "合同会签单", profile, countersign != null ? countersign.getCountersignUrl() : null);
        addFileIfNotNull(files, "合同", profile, countersign != null ? countersign.getContractUrl() : null);
        addFileIfNotNull(files, "评分表", profile, evaluation != null ? evaluation.getEvaluationFilePath() : null);

        // 竣工图、结算送审书和验收报告
        if (check != null) {
            boolean isCheck = review != null;
            addFileIfNotNull(files, "竣工图", profile, isCheck ? review.getCompletionFile() : check.getCompletionFile());
            addFileIfNotNull(files, "结算送审书", profile, isCheck ? review.getSettlementFile() : check.getSettlementFile());
            addFileIfNotNull(files, "验收报告", profile, check.getCheckFile());
        }

        // 请款
        if (hqReqs != null && !hqReqs.isEmpty()) {
            for (int i = 0; i < hqReqs.size(); i++) {
                addFileForRequest(files, profile, hqReqs.get(i), i + 1);
            }
        }
        // 创建 ZIP 文件并写入响应
        writeZipResponse(response, zipName, files);
    }

    @Override
    public int setMaxAmount(BigDecimal maxAmount, BigDecimal singleMaxAmount) {
        if (maxAmount != null && singleMaxAmount != null) {
            redisCache.setCacheObject("maxAmount", maxAmount);
            redisCache.setCacheObject("singleMaxAmount", singleMaxAmount);
            return 1;
        }
        return 0;
    }

    @Override
    public Map<String, BigDecimal> getMaxAmount() {
        if (redisCache.hasKey("maxAmount") && redisCache.hasKey("singleMaxAmount")) {
            Map<String, BigDecimal> decimalMap = new HashMap<>();
            decimalMap.put("maxAmount", redisCache.getCacheObject("maxAmount"));
            decimalMap.put("singleMaxAmount", redisCache.getCacheObject("singleMaxAmount"));
            return decimalMap;
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int pack(PackDTO packDto) {
        Map<String, BigDecimal> maxAmountMap = getMaxAmount();
        BigDecimal maxAmount = maxAmountMap != null ? maxAmountMap.get("maxAmount") : null;
        BigDecimal singleMaxAmount = maxAmountMap != null ? maxAmountMap.get("singleMaxAmount") : null;
        BigDecimal amount = BigDecimal.ZERO;
        Date startDate = null;

        List<HqProjects> projects = hqProjectsMapper.selectBatchIds(packDto.getPjtIds());
        if (projects == null || projects.isEmpty()) {
            throw new RuntimeException("项目不存在，ID：" + packDto.getPjtIds());
        }

        HqProjects hqProjects = new HqProjects();
        for (HqProjects project : projects) {
            validateProjectStatus(project);
            if (singleMaxAmount != null && project.getActualCost() != null && project.getActualCost().compareTo(singleMaxAmount) > 0) {
                throw new RuntimeException("项目[" + project.getName() + "]金额超出限制，金额：" + project.getActualCost());
            }
            amount = amount.add(project.getActualCost() != null ? project.getActualCost() : BigDecimal.ZERO);
            startDate = (startDate == null || (project.getStartDate() != null && project.getStartDate().compareTo(startDate) < 0))
                    ? project.getStartDate()
                    : startDate;
            if (hqProjects.getId() != null && !project.getConManagerId().equals(hqProjects.getConManagerId())) {
                throw new RuntimeException("项目[" + project.getName() + "]不属于该施工方");
            }
            BeanUtils.copyProperties(project, hqProjects);
        }

        if (maxAmount != null && amount.compareTo(maxAmount) > 0) {
            throw new RuntimeException("项目总金额超出限制，总金额：" + amount);
        }

        // 根据校区确定项目编号前缀
        String prefix = "DB";
        int year = LocalDate.now().getYear();
        long sequence = getNextSequenceValue(prefix + year);
        String formattedSequence = String.format("%05d", sequence);
        String projectNumber = prefix + year + formattedSequence;
        hqProjects.setPjtNumber(projectNumber);
        hqProjects.setName(packDto.getPjtName());
        hqProjects.setActualCost(amount);
        hqProjects.setIsPkgPjt(1L);
        hqProjects.setStatus(3L);
        hqProjects.setStartDate(startDate);

        int result = hqProjectsMapper.insertHqProjects(hqProjects);
        if (result > 0) {
            updateChildProjects(packDto.getPjtIds(), hqProjects);
        }
        return result;
    }

    @Override
    public Map<String, Long> getFinishedCount() {
        // 已完成
        Long complete = hqProjectsMapper.selectCount(new LambdaQueryWrapper<HqProjects>().ge(HqProjects::getStatus, 5));
        // 未完成
        Long unfinished = hqProjectsMapper.selectCount(new LambdaQueryWrapper<HqProjects>().lt(HqProjects::getStatus, 4));
        return Map.of("complete", complete, "unfinished", unfinished);
    }


    private void validateProjectStatus(HqProjects project) {
        if (project.getIsPkgPjt() == 1) {
            throw new RuntimeException("项目[" + project.getName() + "]已打包，请勿重复打包");
        }
        if (project.getStatus() != 3) {
            throw new RuntimeException("项目[" + project.getName() + "]未在指定流程内,请确保项目处于[合同会签]流程");
        }
    }

    private void updateChildProjects(List<Long> pjtIds, HqProjects parentProject) {
        LambdaUpdateWrapper<HqProjects> updateWrapper = new LambdaUpdateWrapper<HqProjects>()
                .in(HqProjects::getId, pjtIds)
                .set(HqProjects::getIsPkgPjt, 1)
                .set(HqProjects::getFatherPjtId, parentProject.getId());
        int update = hqProjectsMapper.update(new HqProjects(), updateWrapper);
        if (update != pjtIds.size()) {
            throw new RuntimeException("更新子项目失败");
        }
        int info = hqPreApprovalInfoMapper.insertHqPreApprovalInfo(new HqPreApprovalInfo() {{
            setPjtNumber(parentProject.getPjtNumber());
            setApprovalUserId(parentProject.getPrincipalId());
        }});
        if (info != 1) {
            throw new RuntimeException("插入审批信息失败");
        }
    }

    // 从数据库获取项目数据
    private HqProjects getHqProject(String pjtNumber) {
        return hqProjectsMapper.selectOne(new LambdaQueryWrapper<HqProjects>().eq(HqProjects::getPjtNumber, pjtNumber));
    }

    // 获取预算书流程
    private HqPrepBudgetProcess getPrepBudgetProcess(String pjtNumber) {
        return hqPrepBudgetProcessMapper.selectOne(new LambdaQueryWrapper<HqPrepBudgetProcess>()
                .eq(HqPrepBudgetProcess::getPjtNumber, pjtNumber)
                .eq(HqPrepBudgetProcess::getProcName, 3)
                .orderByDesc(HqPrepBudgetProcess::getProcId)
                .last("limit 1"));
    }

    // 获取审批信息
    private HqPreApprovalInfo getApprovalInfo(String pjtNumber) {
        return hqPreApprovalInfoMapper.selectOneByPjtNumber(pjtNumber);
    }

    // 获取合同会签信息
    private HqCountersign getCountersign(String pjtNumber) {
        return hqCountersignMapper.selectOne(new LambdaQueryWrapper<HqCountersign>()
                .eq(HqCountersign::getPjtNumber, pjtNumber)
                .orderByDesc(HqCountersign::getId)
                .last("limit 1"));
    }

    // 获取检查信息
    private HqCheck getCheck(String pjtNumber) {
        return hqCheckMapper.selectOne(new LambdaQueryWrapper<HqCheck>()
                .eq(HqCheck::getPjtNumber, pjtNumber)
                .orderByDesc(HqCheck::getId)
                .last("limit 1"));
    }

    // 获取评估信息
    private HqEvaluation getEvaluation(String pjtNumber) {
        return hqEvaluationMapper.selectOne(new LambdaQueryWrapper<HqEvaluation>()
                .eq(HqEvaluation::getPjtNumber, pjtNumber)
                .orderByDesc(HqEvaluation::getId)
                .last("limit 1"));
    }

    // 获取结算审核信息
    private HqSettlementReview getSettlementReview(String pjtNumber) {
        return hqSettlementReviewMapper.selectOne(new LambdaQueryWrapper<HqSettlementReview>()
                .eq(HqSettlementReview::getPjtNumber, pjtNumber)
                .orderByDesc(HqSettlementReview::getId)
                .last("limit 1"));
    }

    // 获取请款信息
    private List<HqReq> getHqReqs(String pjtNumber) {

        List<HqReq> hqReqs = hqReqMapper.selectList(new LambdaQueryWrapper<HqReq>().eq(HqReq::getPjtNumber, pjtNumber));
        return hqReqs.stream()
                .filter(hqReq -> {
                    HqFinPay finPay = hqFinPayMapper.selectOne(new LambdaQueryWrapper<HqFinPay>()
                            .eq(HqFinPay::getReqId, hqReq.getId())
                            .eq(HqFinPay::getStatus, 1));
                    return finPay != null && Objects.equals(hqReq.getId(), finPay.getReqId());
                })
                .collect(Collectors.toList());
    }

    // 添加文件到文件列表
    private void addFileIfNotNull(List<Map.Entry<String, String>> files, String fileName, String profile, String filePath) {
        if (filePath != null && !filePath.isEmpty()) {
            filePath = profile + filePath.replace("/profile", "");
            files.add(Map.entry(fileName + "." + FileTypeUtils.getFileType(filePath), filePath));
        }
    }

    // 为请款添加相关文件
    private void addFileForRequest(List<Map.Entry<String, String>> files, String profile, HqReq req, int index) {
        HqFinPay finPay = hqFinPayMapper.selectOne(new LambdaQueryWrapper<HqFinPay>().eq(HqFinPay::getReqId, req.getId()));
        HqPayProc proc = hqPayProcMapper.selectOne(new LambdaQueryWrapper<HqPayProc>().eq(HqPayProc::getReqId, req.getId()));
        if (finPay != null && finPay.getStatus() == 1) {
            addFileIfNotNull(files, "第" + index + "次请款/相关材料", profile, req.getDocuments());
            addFileIfNotNull(files, "第" + index + "次请款/支付流程审批单", profile, proc.getApprovalForm());
            addFileIfNotNull(files, "第" + index + "次请款/支付凭证", profile, finPay.getVoucher());
        }
    }

    // 写入 ZIP 文件并返回响应
    private void writeZipResponse(HttpServletResponse response, String zipName, List<Map.Entry<String, String>> files) {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/zip");


        // 对文件名进行URL编码
        try {
            String encodedFileName = URLEncoder.encode(zipName, StandardCharsets.UTF_8.toString()).replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + ".zip\"");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            throw new RuntimeException("文件名编码失败", e);
        }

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

    public HqProjects setProjectQueryByRole(HqProjects hqProjects) {
        boolean hasSchool = SecurityUtils.hasRole("school");
        boolean hasConstruction = SecurityUtils.hasRole("construction");
        boolean hasSupervision = SecurityUtils.hasRole("supervision");
        boolean hasPay = SecurityUtils.hasRole("pay");
        String s = sysUserService.selectUserPostGroup(SecurityUtils.getUsername());
        boolean hasPost = !s.contains("干事");
        if (!hasPost && !hasPay) {
            if (hasSchool) {
                hqProjects.setPrincipalId(SecurityUtils.getUserId());
            } else if (hasConstruction) {
                hqProjects.setConManagerId(SecurityUtils.getUserId());
            } else if (hasSupervision) {
                hqProjects.setSupervisorUserId(SecurityUtils.getUserId());
            }
        }

        return hqProjects;
    }

    private void startOrderBy() {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        if (StringUtils.isNotEmpty(pageDomain.getOrderBy())) {
            String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
            PageHelper.orderBy(orderBy);
        }
    }


}
