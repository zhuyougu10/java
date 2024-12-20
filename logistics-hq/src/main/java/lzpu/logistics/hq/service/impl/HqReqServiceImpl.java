package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import lzpu.logistics.common.utils.bean.BeanUtils;
import lzpu.logistics.hq.domain.*;
import lzpu.logistics.hq.domain.dto.ApplyForDTO;
import lzpu.logistics.hq.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.service.IHqReqService;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 请款Service业务层处理
 *
 * @author lgt
 * @date 2024-12-19
 */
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

    @Override
    @Transactional
    public int submit(ApplyForDTO dto) {
        projectsMapper.selectHqProjectsList(new HqProjects() {{
            setPjtNumber(dto.getPjtNumber());
        }}).stream().findFirst().orElseThrow(() -> new RuntimeException("项目不存在"));

        HqApproval approval = new HqApproval();
        HqReq req = getOne(new LambdaQueryWrapper<HqReq>()
                .eq(HqReq::getPjtNumber, dto.getPjtNumber())
                .eq(HqReq::getProcess, dto.getProcess()));

        BigDecimal price = approvalInfoMapper.selectOneByPjtNumber(dto.getPjtNumber()).getPjtPrice();

        if (req == null) {
            req = new HqReq();
            req.setUnpaid(price);
            if (dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("请款金额必须大于0");
            } else if (dto.getAmount().compareTo(req.getUnpaid()) > 0) {
                throw new RuntimeException("请款金额不能大于未付款金额");
            }
            BeanUtils.copyProperties(dto, req);
            req.setUnpaid(price);
            boolean save = save(req);
            if (save) {
                approval.setReqId(req.getId());
            }
        } else {
            BeanUtils.copyBeanProp(req, dto);
            req.setUnpaid(price);
            if (dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("请款金额必须大于0");
            } else if (dto.getAmount().compareTo(req.getUnpaid()) > 0) {
                throw new RuntimeException("请款金额不能大于未付款金额");
            }
            updateById(req);
            approval.setReqId(req.getId());
        }
        HqApproval approval1 = approvalMapper.selectOne(new LambdaQueryWrapper<HqApproval>().eq(HqApproval::getReqId, req.getId()));
        if (approval1 != null) {
            throw new RuntimeException("已提交审核，请勿重复提交");
        }
        approval.setStatus(0L);
        return approvalMapper.insert(approval);
    }


    @Override
    @Transactional
    public int approve(HqApproval hqApproval) {

        HqReq req = getById(hqApproval.getReqId());
        if (req == null) {
            throw new RuntimeException("请款不存在");
        }
        HqApproval approval = approvalMapper.selectOne(new LambdaQueryWrapper<HqApproval>().eq(HqApproval::getReqId, hqApproval.getReqId()));
        if (approval != null && approval.getStatus() != 0) {
            throw new RuntimeException("已审核，请勿重复提交");
        }
        if (hqApproval.getStatus() == 1) {
            if (hqApproval.getApprovedAmt().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("请款金额必须大于0");
            }

            if (hqApproval.getApprovedAmt().compareTo(req.getUnpaid()) > 0) {
                throw new RuntimeException("请款金额不能大于未付金额");
            }
            req.setId(hqApproval.getReqId());
            req.setPayStatus(2L);
            updateById(req);
        } else if (hqApproval.getStatus() == 2) {
            req.setId(hqApproval.getReqId());
            req.setPayStatus(1L);
            updateById(req);
        }
        return approvalMapper.updateById(hqApproval);
    }

    @Override
    @Transactional
    public int upload(HqPayProc hqPayProc) {
        HqReq req = getById(hqPayProc.getReqId());
        if (req == null) {
            throw new RuntimeException("请款不存在");
        } else if (req.getPayStatus() != 2L) {
            throw new RuntimeException("请款流程状态错误");
        }
        HqPayProc proc = payProcMapper.selectOne(new LambdaQueryWrapper<HqPayProc>().eq(HqPayProc::getReqId, hqPayProc.getReqId()));
        if (proc != null) {
            throw new RuntimeException("流程已提交，请勿重复提交");
        }
        return payProcMapper.insert(hqPayProc);
    }

    @Override
    public int finish(Long reqId) {
        HqReq req = getById(reqId);
        if (Objects.isNull(req)) {
            throw new RuntimeException("请款不存在");
        }
        if (req.getPayStatus() != 2) {
            throw new RuntimeException("请款流程状态错误,请勿重复提交");
        }
        HqPayProc proc = payProcMapper.selectOne(new LambdaQueryWrapper<HqPayProc>().eq(HqPayProc::getReqId, reqId));
        if (proc == null) {
            throw new RuntimeException("流程不存在，请联系管理员确认");
        }

        req.setPayStatus(3L);
        updateById(req);
        proc.setPaperStatus(1L);
        return payProcMapper.updateById(proc);
    }

    @Override
    @Transactional
    public boolean pay(HqFinPay hqFinPay) {
        HqReq req = getById(hqFinPay.getReqId());
        if (req == null) {
            throw new RuntimeException("请款不存在");
        }
        if (req.getPayStatus() != 3L && req.getPayStatus() != 4L) {
            throw new RuntimeException("请款流程状态错误");
        }
        if (hqFinPay.getPayAmt().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("请款金额必须大于0");
        } else if (hqFinPay.getPayAmt().compareTo(req.getUnpaid()) > 0) {
            throw new RuntimeException("请款金额不能大于未付金额");
        }
        HqFinPay finPay = finPayMapper.selectOne(new LambdaQueryWrapper<HqFinPay>().eq(HqFinPay::getReqId, hqFinPay.getReqId()));

        req.setPayStatus(4L);
        req.setPaid(req.getPaid().add(hqFinPay.getPayAmt()));
        req.setUnpaid(req.getUnpaid().subtract(hqFinPay.getPayAmt()));
        if (finPay != null) {
            if (finPay.getStatus() == 1) {
                throw new RuntimeException("已付款，请勿重复提交");
            }
            BeanUtils.copyBeanProp(hqFinPay, finPay);
            updateById(req);
            return finPayMapper.updateById(hqFinPay) > 0;
        }
        updateById(req);
        return finPayMapper.insert(hqFinPay) > 0;
    }


}
