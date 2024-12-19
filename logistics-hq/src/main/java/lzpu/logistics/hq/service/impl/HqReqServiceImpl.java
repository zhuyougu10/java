package lzpu.logistics.hq.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

import lzpu.logistics.common.utils.DateUtils;
import lzpu.logistics.hq.domain.HqApproval;
import lzpu.logistics.hq.domain.HqFinPay;
import lzpu.logistics.hq.domain.HqPayProc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lzpu.logistics.hq.mapper.HqReqMapper;
import lzpu.logistics.hq.domain.HqReq;
import lzpu.logistics.hq.service.IHqReqService;

/**
 * 请款Service业务层处理
 *
 * @author lgt
 * @date 2024-12-19
 */
@Service
public class HqReqServiceImpl extends ServiceImpl<HqReqMapper, HqReq> implements IHqReqService {
    @Autowired
    private HqReqMapper hqReqMapper;

    @Override
    public boolean submit(HqReq hqReq) {
        // todo 提交请款申请
        return false;
    }

    @Override
    public boolean approve(HqApproval hqApproval) {
        // todo 支付管理员审批
        return false;
    }

    @Override
    public boolean upload(HqPayProc hqPayProc) {
        // todo 支付管理员上传支付流程审批单
        return false;
    }

    @Override
    public boolean pay(HqFinPay hqFinPay) {
        // todo 提交财务支付
        return false;
    }
}
