package lzpu.logistics.hq.service;

import java.util.List;

import lzpu.logistics.hq.domain.HqSettlementReview;
import com.baomidou.mybatisplus.extension.service.IService;
import lzpu.logistics.hq.domain.dto.AuditAndSettlementDTO;
import lzpu.logistics.hq.domain.dto.InternalAuditDTO;
import lzpu.logistics.hq.domain.dto.SubmitSettlementDTO;

/**
 * 结算送审Service接口
 *
 * @author lgt
 * @date 2024-12-10
 */
public interface IHqSettlementReviewService extends IService<HqSettlementReview> {
    /**
     * 查询结算送审
     *
     * @param id 结算送审主键
     * @return 结算送审
     */
    public HqSettlementReview selectHqSettlementReviewById(Long id);

    /**
     * 查询结算送审列表
     *
     * @param hqSettlementReview 结算送审
     * @return 结算送审集合
     */
    public List<HqSettlementReview> selectHqSettlementReviewList(HqSettlementReview hqSettlementReview);

    /**
     * 新增结算送审
     *
     * @param dto 结算送审
     * @return 结果
     */
    public HqSettlementReview insertHqSettlementReview(SubmitSettlementDTO dto);

    /**
     * 修改结算送审
     *
     * @param dto 结算送审
     * @return 结果
     */
    public HqSettlementReview updateHqSettlementReview(AuditAndSettlementDTO dto);

    /**
     * 批量删除结算送审
     *
     * @param ids 需要删除的结算送审主键集合
     * @return 结果
     */
    public int deleteHqSettlementReviewByIds(Long[] ids);

    /**
     * 删除结算送审信息
     *
     * @param id 结算送审主键
     * @return 结果
     */
    public int deleteHqSettlementReviewById(Long id);

    HqSettlementReview selectHqSettlementReviewByPjtNumber(String pjtNumber);

    HqSettlementReview editStatus(String pjtNumber);

    HqSettlementReview submitInternalAudit(InternalAuditDTO dto);
}
