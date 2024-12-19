package lzpu.logistics.hq.service;

import java.util.List;

import lzpu.logistics.hq.domain.HqApproval;
import lzpu.logistics.hq.domain.HqFinPay;
import lzpu.logistics.hq.domain.HqPayProc;
import lzpu.logistics.hq.domain.HqReq;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 请款Service接口
 *
 * @author lgt
 * @date 2024-12-19
 */
public interface IHqReqService extends IService<HqReq> {


    boolean submit(HqReq hqReq);

    boolean approve(HqApproval hqApproval);

    boolean upload(HqPayProc hqPayProc);

    boolean pay(HqFinPay hqFinPay);
}
