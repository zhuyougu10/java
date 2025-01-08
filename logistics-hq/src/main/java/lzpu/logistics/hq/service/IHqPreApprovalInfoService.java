package lzpu.logistics.hq.service;

import lzpu.logistics.hq.domain.HqPreApprovalInfo;
import lzpu.logistics.hq.domain.dto.PreApprovalInfoDTO;
import org.apache.ibatis.annotations.Param;

/**
 * 事前审批信息Service接口
 *
 * @author lgt
 * @date 2024-11-26
 */
public interface IHqPreApprovalInfoService {
    HqPreApprovalInfo selectOneByPjtNumber(@Param("pjtNumber") String pjtNumber);

    HqPreApprovalInfo preApproval(PreApprovalInfoDTO dto);
}

