package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lzpu.logistics.common.utils.PageUtils;
import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.*;
import lzpu.logistics.hq.domain.dto.ApplyForDTO;
import lzpu.logistics.hq.mapper.*;
import lzpu.logistics.hq.service.IHqReqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HqReqServiceImpl extends ServiceImpl<HqReqMapper, HqReq> implements IHqReqService {

    @Autowired
    private HqProjectsMapper projectsMapper;

    @Autowired
    private HqApprovalMapper approvalMapper;

    @Autowired
    private HqFinPayMapper finPayMapper;

    @Autowired
    private HqPayProcMapper payProcMapper;

    @Autowired
    private HqPreApprovalInfoMapper approvalInfoMapper;

    /**
     * 提交请款申请
     *
     * @param dto 请款申请数据传输对象
     * @return 是否保存成功
     */
    @Override
    @Transactional
    public boolean submit(ApplyForDTO dto) {
        HqProjects project = getProject(dto.getPjtNumber(), dto.getProcess());
        validateSubmission(dto, project);
        HqReq req = buildRequest(dto, project);
        boolean isSaved = save(req);
        if (isSaved) {
            saveRequestDependencies(req, project);
        }
        return isSaved;
    }

    /**
     * 审批请款申请
     *
     * @param hqApproval 审批信息
     * @return 更新审批记录的数量
     */
    @Override
    @Transactional
    public int approve(HqApproval hqApproval) {
        HqReq request = validateRequestExistence(hqApproval.getReqId());
        validateApprovalState(hqApproval);

        if (hqApproval.getStatus() == 1) {
            processApproval(hqApproval, request);
        }

        return approvalMapper.updateById(hqApproval);
    }

    /**
     * 上传付款流程信息
     *
     * @param hqPayProc 付款流程信息
     * @return 插入付款流程记录的数量
     */
    @Override
    @Transactional
    public int upload(HqPayProc hqPayProc) {
        HqReq request = validateRequestExistence(hqPayProc.getReqId());

        if (request.getPayStatus() != 2L) {
            throw new RuntimeException("请款流程状态错误");
        }

        if (payProcMapper.selectOne(new LambdaQueryWrapper<HqPayProc>().eq(HqPayProc::getReqId, hqPayProc.getReqId())) != null) {
            throw new RuntimeException("流程已提交，请勿重复提交");
        }

        return payProcMapper.insert(hqPayProc);
    }

    /**
     * 完成纸质材料接收
     *
     * @param reqId 请款ID
     * @return 完成纸质材料接收
     */
    @Override
    @Transactional
    public int finish(Long reqId) {
        HqReq request = validateRequestExistence(reqId);

        if (request.getPayStatus() != 2L) {
            throw new RuntimeException("请款流程状态错误");
        }

        HqPayProc process = validateProcessExistence(reqId);

        request.setPayStatus(3L);
        updateById(request);

        process.setPaperStatus(1L);
        return payProcMapper.updateById(process);
    }

    /**
     * 处理付款
     *
     * @param hqFinPay 付款信息
     * @return 是否处理成功
     */
    @Override
    @Transactional
    public boolean pay(HqFinPay hqFinPay) {
        HqReq request = validateRequestExistence(hqFinPay.getReqId());
        HqProjects project = getProject(request.getPjtNumber(), null);
        validatePayStatusForPayment(request);
        processPayment(hqFinPay, request, project);
        return true;
    }

    @Override
    public List<HqApproval> approvalList(Long reqId) {
        return approvalMapper.selectList(new LambdaQueryWrapper<HqApproval>().eq(HqApproval::getReqId, reqId));
    }

    @Override
    public HqApproval approvalDetail(Long id) {
        return approvalMapper.selectById(id);
    }

    @Override
    public HqPayProc payProc(Long reqId) {
        return payProcMapper.selectOne(new LambdaQueryWrapper<HqPayProc>().eq(HqPayProc::getReqId, reqId));
    }

    @Override
    public HqFinPay finPay(Long reqId) {
        return finPayMapper.selectOne(new LambdaQueryWrapper<HqFinPay>().eq(HqFinPay::getReqId, reqId));
    }

    @Override
    public List<HqFinPay> finPayList(String pjtNumber) {
        List<Long> reqIds = lambdaQuery()
                .eq(HqReq::getPjtNumber, pjtNumber)
                .list().stream()
                .map(HqReq::getId)
                .collect(Collectors.toList());
        PageUtils.startPage();
        return finPayMapper.selectList(new LambdaQueryWrapper<HqFinPay>().in(HqFinPay::getReqId, reqIds).orderByDesc(HqFinPay::getId));
    }

    /**
     * 验证请款是否存在
     *
     * @param reqId 请款ID
     * @return 请款对象
     */
    private HqReq validateRequestExistence(Long reqId) {
        HqReq request = getById(reqId);
        if (request == null) {
            throw new RuntimeException("请款不存在");
        }
        return request;
    }

    /**
     * 验证并初始化请款提交
     *
     * @param dto     请款申请数据传输对象
     * @param project 项目信息
     */
    private void validateSubmission(ApplyForDTO dto, HqProjects project) {
        HqReq lastRequest = getLastRequest(dto.getPjtNumber());
        if (lastRequest != null) {
            validateApprovalStatus(lastRequest);
            validatePayStatus(lastRequest);
            validateUnpaidAmount(project);
        } else {
            initializeProjectAmounts(project, dto.getPjtNumber());
        }
        validateAmount(dto.getAmount(), project.getUnpaid());
    }

    /**
     * 获取最后一条请款记录
     *
     * @param projectNumber 项目编号
     * @return 最后一条请款记录
     */
    private HqReq getLastRequest(String projectNumber) {
        return lambdaQuery()
                .eq(HqReq::getPjtNumber, projectNumber)
                .orderByDesc(HqReq::getId)
                .last("limit 1")
                .one();
    }

    /**
     * 验证付款状态是否允许支付
     *
     * @param request 请款对象
     */
    private void validatePayStatusForPayment(HqReq request) {
        if (request.getPayStatus() != 3L && request.getPayStatus() != 4L) {
            throw new RuntimeException("请款流程状态错误");
        }
    }

    /**
     * 验证审批状态
     *
     * @param request 请款对象
     */
    private void validateApprovalStatus(HqReq request) {
        HqApproval approval = approvalMapper.selectOne(new LambdaQueryWrapper<HqApproval>().eq(HqApproval::getReqId, request.getId()));

        if (approval != null && approval.getStatus() == 0) {
            throw new RuntimeException("请款已提交，请勿重复提交");
        }
    }

    /**
     * 验证付款状态
     *
     * @param request 请款对象
     */
    private void validatePayStatus(HqReq request) {
        if (request.getPayStatus() >= 2L) {
            HqFinPay finPay = finPayMapper.selectOne(new LambdaQueryWrapper<HqFinPay>().eq(HqFinPay::getReqId, request.getId()));
            if (finPay == null || finPay.getStatus() == 0) {
                throw new RuntimeException("上一请款流程尚未完成，请先完成上一流程");
            }
        }
    }

    /**
     * 验证未付款金额是否大于零
     *
     * @param project 项目信息
     */
    private void validateUnpaidAmount(HqProjects project) {
        if (project.getUnpaid().compareTo(BigDecimal.ZERO) == 0) {
            throw new RuntimeException("款项已支付完毕，请勿重复提交");
        }
    }

    /**
     * 初始化项目金额
     *
     * @param project       项目信息
     * @param projectNumber 项目编号
     */
    private void initializeProjectAmounts(HqProjects project, String projectNumber) {
        project.setPaid(BigDecimal.ZERO);
        BigDecimal projectPrice = approvalInfoMapper.selectOneByPjtNumber(projectNumber).getPjtPrice();
        project.setUnpaid(projectPrice);
    }

    /**
     * 构建请款对象
     *
     * @param dto     请款申请数据传输对象
     * @param project 项目信息
     * @return 请款对象
     */
    private HqReq buildRequest(ApplyForDTO dto, HqProjects project) {
        HqReq req = new HqReq();
        BeanUtils.copyProperties(dto, req);
        return req;
    }

    /**
     * 保存请款依赖关系
     *
     * @param request 请款对象
     * @param project 项目信息
     */
    private void saveRequestDependencies(HqReq request, HqProjects project) {
        int projectUpdated = projectsMapper.updateById(project);
        int approvalInserted = approvalMapper.insert(new HqApproval(null, request.getId(), 0L, null, null));

        if (projectUpdated < 1 || approvalInserted < 1) {
            throw new RuntimeException("请款流程提交失败，请联系管理员确认");
        }
    }

    /**
     * 验证审批状态是否允许修改
     *
     * @param hqApproval 审批信息
     */
    private void validateApprovalState(HqApproval hqApproval) {
        HqApproval existingApproval = approvalMapper.selectOne(new LambdaQueryWrapper<HqApproval>().eq(HqApproval::getReqId, hqApproval.getReqId()));
        if (existingApproval != null && existingApproval.getStatus() != 0) {
            throw new RuntimeException("已审核，请勿重复提交");
        }
    }

    /**
     * 处理审批
     *
     * @param hqApproval 审批信息
     * @param request    请款对象
     */
    private void processApproval(HqApproval hqApproval, HqReq request) {
        HqProjects project = getProject(request.getPjtNumber(), null);
        validateAmount(hqApproval.getApprovedAmt(), project.getUnpaid());
        request.setPayStatus(2L);
        updateById(request);
    }

    /**
     * 验证付款流程是否存在
     *
     * @param reqId 请款ID
     * @return 付款流程对象
     */
    private HqPayProc validateProcessExistence(Long reqId) {
        HqPayProc process = payProcMapper.selectOne(new LambdaQueryWrapper<HqPayProc>().eq(HqPayProc::getReqId, reqId));
        if (process == null) {
            throw new RuntimeException("流程不存在，请联系管理员确认");
        }
        return process;
    }

    /**
     * 处理付款
     *
     * @param hqFinPay 付款信息
     * @param request  请款对象
     * @param project  项目信息
     */
    private void processPayment(HqFinPay hqFinPay, HqReq request, HqProjects project) {
        HqFinPay existingPayment = finPayMapper.selectOne(new LambdaQueryWrapper<HqFinPay>().eq(HqFinPay::getReqId, hqFinPay.getReqId()));

        if (existingPayment != null && existingPayment.getStatus() == 1) {
            throw new RuntimeException("已付款，请勿重复提交");
        }

        if (hqFinPay.getPayAmt() != null) {
            validateAmount(hqFinPay.getPayAmt(), project.getUnpaid());
            updateProjectAmounts(project, hqFinPay.getPayAmt());
        }

        finalizePayment(hqFinPay, request, project, existingPayment);
    }

    /**
     * 更新项目金额
     *
     * @param project 项目信息
     * @param amount  付款金额
     */
    private void updateProjectAmounts(HqProjects project, BigDecimal amount) {
        project.setPaid(project.getPaid().add(amount));
        project.setUnpaid(project.getUnpaid().subtract(amount));
    }

    /**
     * 完成付款
     *
     * @param hqFinPay        付款信息
     * @param request         请款对象
     * @param project         项目信息
     * @param existingPayment 已有付款信息
     */
    private void finalizePayment(HqFinPay hqFinPay, HqReq request, HqProjects project, HqFinPay existingPayment) {
        if (existingPayment != null) {
            BeanUtils.copyProperties(hqFinPay, existingPayment);
            finPayMapper.updateById(existingPayment);
        } else {
            request.setPayStatus(4L);
            saveDependenciesAfterPayment(request, project, hqFinPay);
        }
    }

    /**
     * 保存付款后的依赖关系
     *
     * @param request  请款对象
     * @param project  项目信息
     * @param hqFinPay 付款信息
     */
    private void saveDependenciesAfterPayment(HqReq request, HqProjects project, HqFinPay hqFinPay) {
        updateById(request);
        projectsMapper.updateById(project);
        finPayMapper.insert(hqFinPay);
    }

    /**
     * 验证请款金额是否合法
     *
     * @param amount 请款金额
     * @param unpaid 未付款金额
     */
    private void validateAmount(BigDecimal amount, BigDecimal unpaid) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("请款金额必须大于0");
        } else if (amount.compareTo(unpaid) > 0) {
            throw new RuntimeException("请款金额不能大于未付款金额");
        }
    }

    /**
     * 获取项目信息
     *
     * @param projectNumber 项目编号
     * @param process       流程状态
     * @return 项目信息
     */
    private HqProjects getProject(String projectNumber, Long process) {
        return projectsMapper.selectHqProjectsList(new HqProjects() {{
            setPjtNumber(projectNumber);
            setStatus(process);
        }}).stream().findFirst().orElseThrow(() -> new RuntimeException("项目不存在或不处于此流程"));
    }
}
