package lzpu.logistics.hq.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import lzpu.logistics.hq.domain.HqFinPay;

/**
 * 财务支付Mapper接口
 *
 * @author lgt
 * @date 2024-12-19
 */
public interface HqFinPayMapper extends BaseMapper<HqFinPay> {
    /**
     * 查询财务支付
     *
     * @param id 财务支付主键
     * @return 财务支付
     */
    public HqFinPay selectHqFinPayById(Long id);

    /**
     * 查询财务支付列表
     *
     * @param hqFinPay 财务支付
     * @return 财务支付集合
     */
    public List<HqFinPay> selectHqFinPayList(HqFinPay hqFinPay);

    /**
     * 新增财务支付
     *
     * @param hqFinPay 财务支付
     * @return 结果
     */
    public int insertHqFinPay(HqFinPay hqFinPay);

    /**
     * 修改财务支付
     *
     * @param hqFinPay 财务支付
     * @return 结果
     */
    public int updateHqFinPay(HqFinPay hqFinPay);

    /**
     * 删除财务支付
     *
     * @param id 财务支付主键
     * @return 结果
     */
    public int deleteHqFinPayById(Long id);

    /**
     * 批量删除财务支付
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteHqFinPayByIds(Long[] ids);
}
