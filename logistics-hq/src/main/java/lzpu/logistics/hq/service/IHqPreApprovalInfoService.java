package lzpu.logistics.hq.service;

import java.util.List;

import lzpu.logistics.hq.domain.HqPreApprovalInfo;
import org.apache.ibatis.annotations.Param;

/**
 * 事前审批信息Service接口
 *
 * @author lgt
 * @date 2024-11-26
 */
public interface IHqPreApprovalInfoService {
    HqPreApprovalInfo selectOneByPjtNumber(@Param("pjtNumber") String pjtNumber);

    int preApproval(HqPreApprovalInfo hqPreApprovalInfo);
}

