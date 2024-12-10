package lzpu.logistics.hq.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqSettlementReview;

/**
 * 结算送审Mapper接口
 *
 * @author lgt
 * @date 2024-12-10
 */
public interface HqSettlementReviewMapper extends BaseMapper<HqSettlementReview> {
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
     * @param hqSettlementReview 结算送审
     * @return 结果
     */
    public int insertHqSettlementReview(HqSettlementReview hqSettlementReview);

    /**
     * 修改结算送审
     *
     * @param hqSettlementReview 结算送审
     * @return 结果
     */
    public int updateHqSettlementReview(HqSettlementReview hqSettlementReview);

    /**
     * 删除结算送审
     *
     * @param id 结算送审主键
     * @return 结果
     */
    public int deleteHqSettlementReviewById(Long id);

    /**
     * 批量删除结算送审
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqSettlementReviewByIds(Long[] ids);
}
