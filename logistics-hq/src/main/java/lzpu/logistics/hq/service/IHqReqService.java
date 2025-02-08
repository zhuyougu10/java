package lzpu.logistics.hq.service;

import lzpu.logistics.hq.domain.HqApproval;
import lzpu.logistics.hq.domain.HqFinPay;
import lzpu.logistics.hq.domain.HqPayProc;
import lzpu.logistics.hq.domain.HqReq;
import com.baomidou.mybatisplus.extension.service.IService;
import lzpu.logistics.hq.domain.dto.ApplyForDTO;

import java.util.List;

/**
 * 请款Service接口
 *
 * @author lgt
 * @date 2024-12-19
 */
public interface IHqReqService extends IService<HqReq> {


    boolean submit(ApplyForDTO dto);

    int approve(HqApproval hqApproval);

    int upload(HqPayProc hqPayProc);

    int finish(Long reqId);

    boolean pay(HqFinPay hqFinPay);

    List<HqApproval> approvalList(Long reqId);

    HqApproval approvalDetail(Long id);

    HqPayProc payProc(Long reqId);

    HqFinPay finPay(Long reqId);

    List<HqFinPay> finPayList(String pjtNumber);
}
